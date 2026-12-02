package com.mybank.acount.service.impl;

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
import com.mybank.acount.service.AccountsService;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;

@Service
public class AccountServiceImpl implements AccountsService {

  public static final String CUSTOMER_NOT_FOUND_WITH_MOBILE_NUMBER_S =
      "Customer not found with mobile number: %s";
  private final AccountsRepository accountsRepository;
  private final CustomerRepository customerRepository;
  private final AccountsMapper accountsMapper;
  private final CustomerMapper customerMapper;

  public AccountServiceImpl(
      AccountsRepository accountsRepository,
      CustomerRepository customerRepository,
      AccountsMapper accountsMapper,
      CustomerMapper customerMapper) {
    this.accountsRepository = accountsRepository;
    this.customerRepository = customerRepository;
    this.accountsMapper = accountsMapper;
    this.customerMapper = customerMapper;
  }

  @Override
  public void createAccounts(CustomerDTO customer) {

    if (Boolean.TRUE.equals(
        customerRepository.existsCustomersByMobileNumber(customer.mobileNumber())))
      throw new CustomerAlreadyExists(
          String.format("Customer already exists - mobile number: %s", customer.mobileNumber()));

    Customer newCustomer = customerRepository.save(customerMapper.toCustomer(customer));

    accountsRepository.save(createNewAccount(newCustomer));
  }

  private Accounts createNewAccount(Customer customer) {
    Accounts newAccount = new Accounts();
    newAccount.setCustomerId(customer.getCustomerId());
    newAccount.setAccountNumber(
        ThreadLocalRandom.current().nextLong(100_000_000L, 1_000_000_000L));
    newAccount.setAccountType(AccountType.CHECKING);
    newAccount.setBranchAddress("123 Main St");

    return newAccount;
  }

  @Override
  public CustomerDTO getAccounts(String mobileNumber) {
    Customer customer =
        customerRepository
            .findFirstByMobileNumber(mobileNumber)
            .orElseThrow(
                () ->
                    new ResourceNotFound(
                        String.format(CUSTOMER_NOT_FOUND_WITH_MOBILE_NUMBER_S, mobileNumber)));

    List<AccountsDTO> accounts =
        accountsRepository.findByCustomerId(customer.getCustomerId()).stream()
            .map(accountsMapper::toDto)
            .toList();

    return new CustomerDTO(
        customer.getName(), customer.getMobileNumber(), customer.getEmail(), accounts);
  }

  @Override
  @Transactional
  public void updateAccounts(CustomerDTO detail) {
    Customer customer =
        customerRepository
            .findFirstByMobileNumber(detail.mobileNumber())
            .orElseThrow(
                () ->
                    new ResourceNotFound(
                        String.format(
                            CUSTOMER_NOT_FOUND_WITH_MOBILE_NUMBER_S, detail.mobileNumber())));
    customer.setName(detail.name());
    customer.setEmail(detail.email());

    customerRepository.save(customer);

    detail
        .accounts()
        .forEach(
            account -> {
              Accounts accounts =
                  accountsRepository
                      .findById(account.accountNumber())
                      .orElseThrow(
                          () ->
                              new ResourceNotFound(
                                  String.format(
                                      "Account not found with account number: %s",
                                      account.accountNumber())));

              accounts.setAccountType(account.accountType());
              accounts.setBranchAddress(account.branchAddress());

              accountsRepository.save(accounts);
            });
  }

  @Override
  @Transactional
  public void deleteAccounts(String mobileNumber) {
    Customer customer =
        customerRepository
            .findFirstByMobileNumber(mobileNumber)
            .orElseThrow(
                () ->
                    new ResourceNotFound(
                        String.format(CUSTOMER_NOT_FOUND_WITH_MOBILE_NUMBER_S, mobileNumber)));
    accountsRepository.deleteAllByCustomerId(customer.getCustomerId());
    customerRepository.delete(customer);
  }
}
