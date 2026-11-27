package com.mybank.cards.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mybank.cards.audit.AuditAwareImpl;
import com.mybank.cards.model.CardType;
import com.mybank.cards.model.Cards;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=none")
@Import(AuditAwareImpl.class)
class CardsRepositoryTest {
  @Autowired private CardsRepository cardsRepository;

  @Test
  void findsCardByMobileNumberAndCardNumber() {
    Cards cards = cards("12345", "12-345-67");
    cardsRepository.saveAndFlush(cards);

    assertEquals(
        "12-345-67",
        cardsRepository.findFirstByMobileNumber("12345").orElseThrow().getCardNumber());
    assertEquals(
        "12345",
        cardsRepository.findFirstByCardNumber("12-345-67").orElseThrow().getMobileNumber());
    assertTrue(cardsRepository.findFirstByMobileNumber("99999").isEmpty());
    assertTrue(cardsRepository.findFirstByCardNumber("99-999-99").isEmpty());
  }

  private Cards cards(String mobileNumber, String cardNumber) {
    Cards cards = new Cards();
    cards.setMobileNumber(mobileNumber);
    cards.setCardNumber(cardNumber);
    cards.setCardType(CardType.GOLD);
    cards.setTotalLimit(10000L);
    cards.setAmountUsed(500L);
    cards.setAvailableAmount(9500L);
    return cards;
  }
}