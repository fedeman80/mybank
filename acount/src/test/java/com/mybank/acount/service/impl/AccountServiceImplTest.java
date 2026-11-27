package com.mybank.acount.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mybank.acount.model.Accounts;
import com.mybank.acount.model.Customer;
import com.mybank.acount.repository.AccountsRepository;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {
  @Mock private AccountsRepository accountsRepository;
  @InjectMocks private AccountServiceImpl service;

  @Test
  void createNewAccountReturnsRandomNineDigitNumberAndCustomerId()
      throws ReflectiveOperationException {
    Customer customer = new Customer();
    customer.setCustomerId(42L);

    Method createNewAccount =
        AccountServiceImpl.class.getDeclaredMethod("createNewAccount", Customer.class);
    createNewAccount.setAccessible(true);
    Accounts account = (Accounts) createNewAccount.invoke(service, customer);

    assertTrue(account.getAccountNumber() >= 100_000_000L);
    assertTrue(account.getAccountNumber() < 1_000_000_000L);
    assertEquals(42L, account.getCustomerId());
  }
}
