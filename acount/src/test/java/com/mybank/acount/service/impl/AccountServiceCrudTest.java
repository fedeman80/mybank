package com.mybank.acount.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mybank.acount.dto.AccountsDTO;
import com.mybank.acount.dto.CustomerDTO;
import com.mybank.acount.exceptions.CustomerAlreadyExists;
import com.mybank.acount.exceptions.ResourceNotFound;
import com.mybank.acount.mapper.AccountsMapper;
import com.mybank.acount.mapper.CustomerMapper;
import com.mybank.acount.model.AccountType;
import com.mybank.acount.model.Accounts;
import com.mybank.acount.model.Customer;
import com.mybank.acount.repository.AccountsRepository;
import com.mybank.acount.repository.CustomerRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountServiceCrudTest {
  private static final String MOBILE_NUMBER = "12345";

  @Mock private AccountsRepository accountsRepository;
  @Mock private CustomerRepository customerRepository;
  @Mock private AccountsMapper accountsMapper;
  @Mock private CustomerMapper customerMapper;
  @InjectMocks private AccountServiceImpl accountService;

  @Test
  void createAccountsSavesCustomerAndGeneratedCheckingAccount() {
    CustomerDTO customerDTO = customerDTO("Alex", "alex@example.com", List.of());
    Customer customer = customer(42L, "Alex", MOBILE_NUMBER, "alex@example.com");
    when(customerRepository.existsCustomersByMobileNumber(MOBILE_NUMBER)).thenReturn(false);
    when(customerMapper.toCustomer(customerDTO)).thenReturn(customer);
    when(customerRepository.save(customer)).thenReturn(customer);

    accountService.createAccounts(customerDTO);

    verify(accountsRepository)
        .save(
            argThat(
                savedAccount -> {
                  assertTrue(savedAccount.getAccountNumber() >= 100_000_000L);
                  assertTrue(savedAccount.getAccountNumber() < 1_000_000_000L);
                  assertEquals(42L, savedAccount.getCustomerId());
                  assertEquals(AccountType.CHECKING, savedAccount.getAccountType());
                  assertEquals("123 Main St", savedAccount.getBranchAddress());
                  return true;
                }));
    verify(customerRepository).save(customer);
  }

  @Test
  void createAccountsRejectsAnExistingCustomer() {
    CustomerDTO customerDTO = customerDTO("Alex", "alex@example.com", List.of());
    when(customerRepository.existsCustomersByMobileNumber(MOBILE_NUMBER)).thenReturn(true);

    assertThrows(CustomerAlreadyExists.class, () -> accountService.createAccounts(customerDTO));

    verify(customerMapper, never()).toCustomer(any(CustomerDTO.class));
    verify(customerRepository, never()).save(any(Customer.class));
    verify(accountsRepository, never()).save(any(Accounts.class));
  }

  @Test
  void getAccountsMapsMultipleAccountsIntoCustomerDetails() {
    Customer customer = customer(42L, "Alex", MOBILE_NUMBER, "alex@example.com");
    Accounts firstAccount = account(10001L, 42L, AccountType.CHECKING, "First branch");
    Accounts secondAccount = account(10002L, 42L, AccountType.SAVINGS, "Second branch");
    AccountsDTO firstDTO = new AccountsDTO(10001L, AccountType.CHECKING, "First branch", 42L);
    AccountsDTO secondDTO = new AccountsDTO(10002L, AccountType.SAVINGS, "Second branch", 42L);
    when(customerRepository.findFirstByMobileNumber(MOBILE_NUMBER))
        .thenReturn(Optional.of(customer));
    when(accountsRepository.findByCustomerId(42L)).thenReturn(List.of(firstAccount, secondAccount));
    when(accountsMapper.toDto(firstAccount)).thenReturn(firstDTO);
    when(accountsMapper.toDto(secondAccount)).thenReturn(secondDTO);

    CustomerDTO result = accountService.getAccounts(MOBILE_NUMBER);

    assertEquals("Alex", result.name());
    assertEquals(MOBILE_NUMBER, result.mobileNumber());
    assertEquals("alex@example.com", result.email());
    assertEquals(List.of(firstDTO, secondDTO), result.accounts());
  }

  @Test
  void getAccountsThrowsWhenCustomerDoesNotExist() {
    when(customerRepository.findFirstByMobileNumber(MOBILE_NUMBER)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFound.class, () -> accountService.getAccounts(MOBILE_NUMBER));

    verify(accountsRepository, never()).findByCustomerId(any());
  }

  @Test
  void updateAccountsSavesCustomerAndEveryUpdatedAccount() {
    Customer customer = customer(42L, "Old name", MOBILE_NUMBER, "old@example.com");
    Accounts firstAccount = account(10001L, 42L, AccountType.CHECKING, "Old first branch");
    Accounts secondAccount = account(10002L, 42L, AccountType.CHECKING, "Old second branch");
    CustomerDTO update =
        customerDTO(
            "New name",
            "new@example.com",
            List.of(
                new AccountsDTO(10001L, AccountType.SAVINGS, "Updated first branch", 42L),
                new AccountsDTO(10002L, AccountType.CHECKING, "Updated second branch", 42L)));
    when(customerRepository.findFirstByMobileNumber(MOBILE_NUMBER))
        .thenReturn(Optional.of(customer));
    when(accountsRepository.findById(10001L)).thenReturn(Optional.of(firstAccount));
    when(accountsRepository.findById(10002L)).thenReturn(Optional.of(secondAccount));

    accountService.updateAccounts(update);

    assertEquals("New name", customer.getName());
    assertEquals("new@example.com", customer.getEmail());
    assertEquals(AccountType.SAVINGS, firstAccount.getAccountType());
    assertEquals("Updated first branch", firstAccount.getBranchAddress());
    assertEquals(AccountType.CHECKING, secondAccount.getAccountType());
    assertEquals("Updated second branch", secondAccount.getBranchAddress());
    verify(customerRepository).save(customer);
    verify(accountsRepository).save(firstAccount);
    verify(accountsRepository).save(secondAccount);
  }

  @Test
  void updateAccountsThrowsWhenCustomerIsMissing() {
    CustomerDTO update = customerDTO("New name", "new@example.com", List.of());
    when(customerRepository.findFirstByMobileNumber(MOBILE_NUMBER)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFound.class, () -> accountService.updateAccounts(update));

    verify(customerRepository, never()).save(any(Customer.class));
    verify(accountsRepository, never()).save(any(Accounts.class));
  }

  @Test
  void updateAccountsThrowsWhenAnAccountIsMissingAfterSavingCustomerDetails() {
    Customer customer = customer(42L, "Old name", MOBILE_NUMBER, "old@example.com");
    CustomerDTO update =
        customerDTO(
            "New name",
            "new@example.com",
            List.of(new AccountsDTO(10001L, AccountType.SAVINGS, "Updated branch", 42L)));
    when(customerRepository.findFirstByMobileNumber(MOBILE_NUMBER))
        .thenReturn(Optional.of(customer));
    when(accountsRepository.findById(10001L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFound.class, () -> accountService.updateAccounts(update));

    assertEquals("New name", customer.getName());
    verify(customerRepository).save(customer);
    verify(accountsRepository, never()).save(any(Accounts.class));
  }

  @Test
  void deleteAccountsRemovesCustomerAccountsAndCustomer() {
    Customer customer = customer(42L, "Alex", MOBILE_NUMBER, "alex@example.com");
    when(customerRepository.findFirstByMobileNumber(MOBILE_NUMBER))
        .thenReturn(Optional.of(customer));

    accountService.deleteAccounts(MOBILE_NUMBER);

    verify(accountsRepository).deleteAllByCustomerId(42L);
    verify(customerRepository).delete(customer);
  }

  @Test
  void deleteAccountsThrowsWhenCustomerDoesNotExist() {
    when(customerRepository.findFirstByMobileNumber(MOBILE_NUMBER)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFound.class, () -> accountService.deleteAccounts(MOBILE_NUMBER));

    verify(accountsRepository, never()).deleteAllByCustomerId(any());
    verify(customerRepository, never()).delete(any(Customer.class));
  }

  private CustomerDTO customerDTO(String name, String email, List<AccountsDTO> accounts) {
    return new CustomerDTO(name, MOBILE_NUMBER, email, accounts);
  }

  private Customer customer(Long id, String name, String mobileNumber, String email) {
    Customer customer = new Customer();
    customer.setCustomerId(id);
    customer.setName(name);
    customer.setMobileNumber(mobileNumber);
    customer.setEmail(email);
    return customer;
  }

  private Accounts account(Long number, Long customerId, AccountType type, String branchAddress) {
    Accounts account = new Accounts();
    account.setAccountNumber(number);
    account.setCustomerId(customerId);
    account.setAccountType(type);
    account.setBranchAddress(branchAddress);
    return account;
  }
}