package com.mybank.loans.service.impl;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mybank.loans.exceptions.LoansAlreadyExistException;
import com.mybank.loans.mapper.LoansMapper;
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
class LoansServiceImplTest {
  @Mock private LoansRepository loansRepository;
  @Mock private LoansMapper loansMapper;
  @InjectMocks private LoansServiceImpl loansService;

  @Test
  void createLoansGeneratesLoanNumbersInExpectedFormat() {
    when(loansRepository.findFirstByMobileNumber(anyString())).thenReturn(Optional.empty());

    for (int i = 0; i < 10; i++) {
      loansService.createLoans("555000000" + i);
    }

    ArgumentCaptor<Loans> loanCaptor = ArgumentCaptor.forClass(Loans.class);
    verify(loansRepository, times(10)).save(loanCaptor.capture());
    Pattern loanNumberPattern = Pattern.compile("\\d{2}-\\d{3}-\\d{2}");
    for (Loans loan : loanCaptor.getAllValues()) {
      assertTrue(loanNumberPattern.matcher(loan.getLoanNumber()).matches());
    }
  }

  @Test
  void createLoansDoesNotSaveWhenMobileNumberAlreadyExists() {
    when(loansRepository.findFirstByMobileNumber("5550000000"))
        .thenReturn(Optional.of(new Loans()));

    assertThrows(
        LoansAlreadyExistException.class, () -> loansService.createLoans("5550000000"));

    verify(loansRepository, never()).save(any(Loans.class));
  }
}