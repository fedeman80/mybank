package com.mybank.loans.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mybank.loans.audit.AuditAwareImpl;
import com.mybank.loans.model.LoanType;
import com.mybank.loans.model.Loans;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=none")
@Import(AuditAwareImpl.class)
class LoansRepositoryTest {
  @Autowired private LoansRepository loansRepository;

  @Test
  void findsLoanByMobileNumberAndLoanNumber() {
    Loans loan = loan("12345", "12-345-67");
    loansRepository.saveAndFlush(loan);

    assertEquals(
        loan.getLoanNumber(),
        loansRepository.findFirstByMobileNumber("12345").orElseThrow().getLoanNumber());
    assertEquals(
        "12345",
        loansRepository.findFirstByLoanNumber("12-345-67").orElseThrow().getMobileNumber());
    assertTrue(loansRepository.findFirstByMobileNumber("99999").isEmpty());
    assertTrue(loansRepository.findFirstByLoanNumber("99-999-99").isEmpty());
  }

  private Loans loan(String mobileNumber, String loanNumber) {
    Loans loan = new Loans();
    loan.setMobileNumber(mobileNumber);
    loan.setLoanNumber(loanNumber);
    loan.setLoanType(LoanType.CAR_LOAN);
    loan.setTotalLoan(3333L);
    loan.setAmountPaid(1000L);
    loan.setOutstandingAmount(222L);
    return loan;
  }
}