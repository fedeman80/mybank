package com.mybank.loans.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "loans")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Loans extends BaseEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long loanId;

  @Column(nullable = false)
  private String mobileNumber;

  @Column(nullable = false)
  private String loanNumber;

  @Column(nullable = false)
  private LoanType loanType;

  @Column(nullable = false)
  private Long totalLoan;

  @Column(nullable = false)
  private Long amountPaid;

  @Column(nullable = false)
  private Long outstandingAmount;
}
