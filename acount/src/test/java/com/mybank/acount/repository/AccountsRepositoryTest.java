package com.mybank.acount.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mybank.acount.audit.AuditAwareImpl;
import com.mybank.acount.model.AccountType;
import com.mybank.acount.model.Accounts;
import jakarta.persistence.EntityManager;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=none")
@Import(AuditAwareImpl.class)
class AccountsRepositoryTest {
  @Autowired private AccountsRepository accountsRepository;
  @Autowired private EntityManager entityManager;

  @Test
  void findsAccountsByCustomerId() {
    accountsRepository.saveAndFlush(account(10001L, 42L));
    accountsRepository.saveAndFlush(account(10002L, 42L));
    accountsRepository.saveAndFlush(account(10003L, 43L));

    Set<Long> accountNumbers =
        accountsRepository.findByCustomerId(42L).stream()
            .map(Accounts::getAccountNumber)
            .collect(Collectors.toSet());

    assertEquals(Set.of(10001L, 10002L), accountNumbers);
    assertTrue(accountsRepository.findByCustomerId(99L).isEmpty());
  }

  @Test
  void deletesOnlyAccountsForSpecifiedCustomer() {
    accountsRepository.saveAndFlush(account(20001L, 42L));
    accountsRepository.saveAndFlush(account(20002L, 42L));
    accountsRepository.saveAndFlush(account(20003L, 43L));

    assertEquals(2, accountsRepository.deleteAllByCustomerId(42L));
    entityManager.clear();

    assertTrue(accountsRepository.findByCustomerId(42L).isEmpty());
    assertEquals(1, accountsRepository.findByCustomerId(43L).size());
  }

  private Accounts account(Long accountNumber, Long customerId) {
    Accounts account = new Accounts();
    account.setAccountNumber(accountNumber);
    account.setAccountType(AccountType.CHECKING);
    account.setBranchAddress("123 Main St");
    account.setCustomerId(customerId);
    return account;
  }
}