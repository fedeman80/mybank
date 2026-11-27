package com.mybank.loans.service.impl;

import com.mybank.loans.dto.LoanDTO;
import com.mybank.loans.exceptions.LoansAlreadyExistException;
import com.mybank.loans.exceptions.ResourceNotFoundException;
import com.mybank.loans.mapper.LoansMapper;
import com.mybank.loans.model.LoanType;
import com.mybank.loans.model.Loans;
import com.mybank.loans.repository.LoansRepository;
import com.mybank.loans.service.LoansService;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Random;

@Service
public class LoansServiceImpl implements LoansService {
  private static final Random RANDOM = new Random();

  private final LoansRepository loansRepository;
  private final LoansMapper loansMapper;

  public LoansServiceImpl(LoansRepository loansRepository, LoansMapper loansMapper) {
    this.loansRepository = loansRepository;
    this.loansMapper = loansMapper;
  }

  @Override
  public LoanDTO getLoans(String mobileNumber) {
    return loansRepository
        .findFirstByMobileNumber(mobileNumber)
        .map(loansMapper::toDTO)
        .orElseThrow(() -> new ResourceNotFoundException("Loan not found with mobile number: " + mobileNumber));
  }

  @Override
  public void createLoans(String mobileNumber) {
    loansRepository.findFirstByMobileNumber(mobileNumber).ifPresent(existingLoan -> {
      throw new LoansAlreadyExistException("Loan already exists with mobile number: " + mobileNumber);
    });
    Loans loan = createLoan(mobileNumber);
    loansRepository.save(loan);
  }

  private @NonNull Loans createLoan(String mobileNumber) {
    Loans loan= new Loans();
    loan.setLoanNumber(generateLoanNumber());
    loan.setAmountPaid(1000L);
    loan.setMobileNumber(mobileNumber);
    loan.setLoanType(LoanType.CAR_LOAN);
    loan.setOutstandingAmount(222L);
    loan.setTotalLoan(3333L);
    return loan;
  }

  private String generateLoanNumber() {
    return String.format(
        Locale.ROOT,
        "%02d-%03d-%02d",
        RANDOM.nextInt(100),
        RANDOM.nextInt(1000),
        RANDOM.nextInt(100));
  }

  @Override
  public void updateLoans(LoanDTO loan) {
    loansRepository.findFirstByLoanNumber(loan.loanNumber()).ifPresentOrElse(existingLoan -> {
      existingLoan.setAmountPaid(loan.amountPaid());
      existingLoan.setLoanType(loan.loanType());
      existingLoan.setOutstandingAmount(loan.outstandingAmount());
      existingLoan.setTotalLoan(loan.totalLoan());
      loansRepository.save(existingLoan);
    }, () -> {
      throw new ResourceNotFoundException("Loan not found with loan number: " + loan.loanNumber());
    });

  }

  @Override
  public void deleteLoans(String mobileNumber) {
    loansRepository.findFirstByMobileNumber(mobileNumber).ifPresentOrElse(loansRepository::delete, () -> {
      throw new ResourceNotFoundException("Loan not found with mobile number: " + mobileNumber);
    });
  }

}
