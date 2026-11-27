package com.mybank.cards.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Setter
@Getter
@NoArgsConstructor
public class Cards extends BaseEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long cardId;

  private String mobileNumber;
  private String cardNumber;
  private CardType cardType;
  private Long totalLimit;
  private Long amountUsed;
  private Long availableAmount;
}
