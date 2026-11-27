package com.mybank.loans.service;

import com.mybank.loans.dto.LoanDTO;


public interface LoansService {
  LoanDTO getLoans(String mobileNumber);
  void createLoans(String loan);
  void updateLoans(LoanDTO loan);
  void deleteLoans(String mobileNumber);
}
