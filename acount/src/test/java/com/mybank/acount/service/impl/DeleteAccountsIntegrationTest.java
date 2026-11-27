package com.mybank.acount.service.impl;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mybank.acount.exceptions.ResourceNotFound;
import com.mybank.acount.model.AccountType;
import com.mybank.acount.model.Accounts;
import com.mybank.acount.model.Customer;
import com.mybank.acount.repository.AccountsRepository;
import com.mybank.acount.repository.CustomerRepository;
import com.mybank.acount.service.AccountsService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = "spring.jpa.hibernate.ddl-auto=none")
@Transactional
class DeleteAccountsIntegrationTest {

  @Autowired private AccountsService accountsService;
  @Autowired private AccountsRepository accountsRepository;
  @Autowired private CustomerRepository customerRepository;

  @Test
  void deletesCustomerAccountsButPreservesOtherCustomersAccounts() {
    Customer customer = customerRepository.saveAndFlush(createCustomer("1111111111"));
    Customer otherCustomer = customerRepository.saveAndFlush(createCustomer("2222222222"));
    Accounts firstAccount = createAccount(181000001L, customer.getCustomerId());
    Accounts secondAccount = createAccount(181000002L, customer.getCustomerId());
    Accounts otherAccount = createAccount(182000001L, otherCustomer.getCustomerId());
    accountsRepository.saveAllAndFlush(List.of(firstAccount, secondAccount, otherAccount));

    accountsService.deleteAccounts(customer.getMobileNumber());

    assertFalse(customerRepository.existsById(customer.getCustomerId()));
    assertFalse(accountsRepository.existsById(firstAccount.getAccountNumber()));
    assertFalse(accountsRepository.existsById(secondAccount.getAccountNumber()));
    assertTrue(customerRepository.existsById(otherCustomer.getCustomerId()));
    assertTrue(accountsRepository.existsById(otherAccount.getAccountNumber()));
  }

  @Test
  void deletesCustomerWhenThereAreNoAccounts() {
    Customer customer = customerRepository.saveAndFlush(createCustomer("3333333333"));

    accountsService.deleteAccounts(customer.getMobileNumber());

    assertFalse(customerRepository.existsById(customer.getCustomerId()));
  }

  @Test
  void missingCustomerDoesNotDeleteExistingData() {
    Customer customer = customerRepository.saveAndFlush(createCustomer("4444444444"));
    Accounts account =
        accountsRepository.saveAndFlush(createAccount(184000001L, customer.getCustomerId()));

    assertThrows(ResourceNotFound.class, () -> accountsService.deleteAccounts("9999999999"));

    assertTrue(customerRepository.existsById(customer.getCustomerId()));
    assertTrue(accountsRepository.existsById(account.getAccountNumber()));
  }

  private Customer createCustomer(String mobileNumber) {
    Customer customer = new Customer();
    customer.setName("Test Customer");
    customer.setEmail("test@example.com");
    customer.setMobileNumber(mobileNumber);
    return customer;
  }

  private Accounts createAccount(Long accountNumber, Long customerId) {
    Accounts account = new Accounts();
    account.setAccountNumber(accountNumber);
    account.setAccountType(AccountType.CHECKING);
    account.setBranchAddress("123 Main St");
    account.setCustomerId(customerId);
    return account;
  }
}
