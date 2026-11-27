package com.mybank.acount;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mybank.acount.model.AccountType;
import com.mybank.acount.model.Accounts;
import com.mybank.acount.model.BaseEntity;
import com.mybank.acount.model.Customer;
import com.mybank.acount.repository.AccountsRepository;
import com.mybank.acount.repository.CustomerRepository;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = "spring.jpa.hibernate.ddl-auto=none")
@Transactional
class AuditingIntegrationTest {

  @Autowired private CustomerRepository customerRepository;
  @Autowired private AccountsRepository accountsRepository;
  @Autowired private EntityManager entityManager;

  @Test
  void auditsCustomerOnInsertAndUpdate() {
    Customer customer = new Customer();
    customer.setName("Ana");
    customer.setEmail("ana@example.com");
    customer.setMobileNumber("1234567890");
    LocalDateTime beforeInsert = LocalDateTime.now().minusSeconds(1);
    Long id = customerRepository.saveAndFlush(customer).getCustomerId();

    entityManager.clear();
    Customer persisted = customerRepository.findById(id).orElseThrow();
    assertAuditOnInsert(persisted, beforeInsert);
    assertAuditOnUpdate(
        persisted,
        () -> persisted.setName("Updated Ana"),
        () -> customerRepository.findById(id).orElseThrow());
  }

  @Test
  void auditsAccountOnInsertAndUpdate() {
    Accounts account = new Accounts();
    account.setAccountNumber(123456789L);
    account.setCustomerId(42L);
    account.setAccountType(AccountType.CHECKING);
    account.setBranchAddress("123 Main St");
    LocalDateTime beforeInsert = LocalDateTime.now().minusSeconds(1);
    accountsRepository.saveAndFlush(account);

    entityManager.clear();
    Accounts persisted = accountsRepository.findById(123456789L).orElseThrow();
    assertAuditOnInsert(persisted, beforeInsert);
    assertAuditOnUpdate(
        persisted,
        () -> persisted.setBranchAddress("456 Main St"),
        () -> accountsRepository.findById(123456789L).orElseThrow());
  }

  private void assertAuditOnInsert(BaseEntity entity, LocalDateTime beforeInsert) {
    assertNotNull(entity.getCreatedAt());
    assertTrue(entity.getCreatedAt().isAfter(beforeInsert));
    assertEquals("System", entity.getCreatedBy());
    assertNotNull(entity.getUpdatedAt());
    assertTrue(entity.getUpdatedAt().isAfter(beforeInsert));
    assertEquals("System", entity.getUpdatedBy());
  }

  private <T extends BaseEntity> void assertAuditOnUpdate(
      T entity, Runnable change, Supplier<T> reload) {
    LocalDateTime createdAt = entity.getCreatedAt();
    LocalDateTime oldUpdatedAt = LocalDateTime.of(2000, 1, 1, 0, 0);
    entity.setCreatedAt(oldUpdatedAt);
    entity.setCreatedBy("someone else");
    entity.setUpdatedAt(oldUpdatedAt);
    entity.setUpdatedBy("someone else");
    change.run();
    entityManager.flush();
    entityManager.clear();

    T updated = reload.get();
    assertEquals(createdAt, updated.getCreatedAt());
    assertEquals("System", updated.getCreatedBy());
    assertNotNull(updated.getUpdatedAt());
    assertTrue(updated.getUpdatedAt().isAfter(oldUpdatedAt));
    assertEquals("System", updated.getUpdatedBy());
  }
}
