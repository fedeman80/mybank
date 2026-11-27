package com.mybank.loans.repository;

import com.mybank.loans.model.Loans;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LoansRepository extends JpaRepository<Loans, Long> {
  Optional<Loans> findFirstByMobileNumber(String mobileNumber);
  Optional<Loans> findFirstByLoanNumber(String loanNumber);
}
