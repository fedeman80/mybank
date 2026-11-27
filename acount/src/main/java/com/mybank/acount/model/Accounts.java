package com.mybank.acount.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Accounts extends BaseEntity {

  @Id private Long accountNumber;
  private AccountType accountType;
  private String branchAddress;
  private Long customerId;
}
