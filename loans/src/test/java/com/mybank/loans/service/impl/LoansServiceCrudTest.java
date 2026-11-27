package com.mybank.loans.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mybank.loans.dto.LoanDTO;
import com.mybank.loans.exceptions.LoansAlreadyExistException;
import com.mybank.loans.exceptions.ResourceNotFoundException;
import com.mybank.loans.mapper.LoansMapper;
import com.mybank.loans.model.LoanType;
import com.mybank.loans.model.Loans;
import com.mybank.loans.repository.LoansRepository;
import java.util.Optional;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LoansServiceCrudTest {
  private static final String MOBILE_NUMBER = "12345";
  private static final String LOAN_NUMBER = "12-345-67";

  @Mock private LoansRepository loansRepository;
  @Mock private LoansMapper loansMapper;
  @InjectMocks private LoansServiceImpl loansService;

  @Test
  void createLoansSavesGeneratedLoanWithDefaultAmounts() {
    when(loansRepository.findFirstByMobileNumber(MOBILE_NUMBER)).thenReturn(Optional.empty());

    loansService.createLoans(MOBILE_NUMBER);

    ArgumentCaptor<Loans> loanCaptor = ArgumentCaptor.forClass(Loans.class);
    verify(loansRepository).save(loanCaptor.capture());
    Loans savedLoan = loanCaptor.getValue();
    assertEquals(MOBILE_NUMBER, savedLoan.getMobileNumber());
    assertTrue(Pattern.matches("\\d{2}-\\d{3}-\\d{2}", savedLoan.getLoanNumber()));
    assertEquals(LoanType.CAR_LOAN, savedLoan.getLoanType());
    assertEquals(3333L, savedLoan.getTotalLoan());
    assertEquals(1000L, savedLoan.getAmountPaid());
    assertEquals(222L, savedLoan.getOutstandingAmount());
  }

  @Test
  void createLoansRejectsAnExistingLoan() {
    when(loansRepository.findFirstByMobileNumber(MOBILE_NUMBER))
        .thenReturn(Optional.of(loan(MOBILE_NUMBER, LOAN_NUMBER)));

    assertThrows(LoansAlreadyExistException.class, () -> loansService.createLoans(MOBILE_NUMBER));

    verify(loansRepository, never()).save(any(Loans.class));
  }

  @Test
  void getLoansMapsExistingLoan() {
    Loans loan = loan(MOBILE_NUMBER, LOAN_NUMBER);
    LoanDTO expected = loanDTO(MOBILE_NUMBER, LOAN_NUMBER, LoanType.CAR_LOAN, 3333L, 1000L, 222L);
    when(loansRepository.findFirstByMobileNumber(MOBILE_NUMBER)).thenReturn(Optional.of(loan));
    when(loansMapper.toDTO(loan)).thenReturn(expected);

    assertEquals(expected, loansService.getLoans(MOBILE_NUMBER));
    verify(loansMapper).toDTO(loan);
  }

  @Test
  void getLoansThrowsWhenLoanDoesNotExist() {
    when(loansRepository.findFirstByMobileNumber(MOBILE_NUMBER)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> loansService.getLoans(MOBILE_NUMBER));
  }

  @Test
  void updateLoansChangesAndSavesExistingLoan() {
    Loans loan = loan(MOBILE_NUMBER, LOAN_NUMBER);
    LoanDTO update = loanDTO(MOBILE_NUMBER, LOAN_NUMBER, LoanType.HOME_LOAN, 9000L, 2500L, 6500L);
    when(loansRepository.findFirstByLoanNumber(LOAN_NUMBER)).thenReturn(Optional.of(loan));

    loansService.updateLoans(update);

    assertEquals(LoanType.HOME_LOAN, loan.getLoanType());
    assertEquals(9000L, loan.getTotalLoan());
    assertEquals(2500L, loan.getAmountPaid());
    assertEquals(6500L, loan.getOutstandingAmount());
    verify(loansRepository).save(loan);
  }

  @Test
  void updateLoansThrowsWhenLoanDoesNotExist() {
    LoanDTO update = loanDTO(MOBILE_NUMBER, LOAN_NUMBER, LoanType.HOME_LOAN, 9000L, 2500L, 6500L);
    when(loansRepository.findFirstByLoanNumber(LOAN_NUMBER)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> loansService.updateLoans(update));

    verify(loansRepository, never()).save(any(Loans.class));
  }

  @Test
  void deleteLoansRemovesExistingLoan() {
    Loans loan = loan(MOBILE_NUMBER, LOAN_NUMBER);
    when(loansRepository.findFirstByMobileNumber(MOBILE_NUMBER)).thenReturn(Optional.of(loan));

    loansService.deleteLoans(MOBILE_NUMBER);

    verify(loansRepository).delete(loan);
  }

  @Test
  void deleteLoansThrowsWhenLoanDoesNotExist() {
    when(loansRepository.findFirstByMobileNumber(MOBILE_NUMBER)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> loansService.deleteLoans(MOBILE_NUMBER));

    verify(loansRepository, never()).delete(any(Loans.class));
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

  private LoanDTO loanDTO(
      String mobileNumber,
      String loanNumber,
      LoanType loanType,
      Long totalLoan,
      Long amountPaid,
      Long outstandingAmount) {
    return new LoanDTO(
        mobileNumber, loanNumber, loanType, totalLoan, amountPaid, outstandingAmount);
  }
}