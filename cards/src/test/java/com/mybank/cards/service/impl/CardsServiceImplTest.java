package com.mybank.cards.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mybank.cards.dto.CardsDTO;
import com.mybank.cards.exceptions.CardsAlreadyExistsException;
import com.mybank.cards.exceptions.ResourceNotFoundException;
import com.mybank.cards.mapper.CardsMapper;
import com.mybank.cards.model.CardType;
import com.mybank.cards.model.Cards;
import com.mybank.cards.repository.CardsRepository;
import java.util.Optional;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CardsServiceImplTest {
  private static final String MOBILE_NUMBER = "12345";
  private static final String CARD_NUMBER = "12-345-67";

  @Mock private CardsRepository cardsRepository;
  @Mock private CardsMapper cardsMapper;
  @InjectMocks private CardsServiceImpl cardsService;

  @Test
  void createCardsSavesGeneratedCardWithDefaultValues() {
    when(cardsRepository.findFirstByMobileNumber(MOBILE_NUMBER)).thenReturn(Optional.empty());

    cardsService.createCards(MOBILE_NUMBER);

    ArgumentCaptor<Cards> cardsCaptor = ArgumentCaptor.forClass(Cards.class);
    verify(cardsRepository).save(cardsCaptor.capture());
    Cards savedCards = cardsCaptor.getValue();
    assertEquals(MOBILE_NUMBER, savedCards.getMobileNumber());
    assertTrue(Pattern.matches("\\d{2}-\\d{3}-\\d{2}", savedCards.getCardNumber()));
    assertEquals(CardType.GOLD, savedCards.getCardType());
    assertEquals(10000L, savedCards.getTotalLimit());
    assertEquals(500L, savedCards.getAmountUsed());
    assertEquals(10000L, savedCards.getAvailableAmount());
  }

  @Test
  void createCardsRejectsAnExistingCardForMobileNumber() {
    when(cardsRepository.findFirstByMobileNumber(MOBILE_NUMBER))
        .thenReturn(Optional.of(cards(MOBILE_NUMBER, CARD_NUMBER)));

    assertThrows(CardsAlreadyExistsException.class, () -> cardsService.createCards(MOBILE_NUMBER));

    verify(cardsRepository, never()).save(any(Cards.class));
  }

  @Test
  void getCardsMapsExistingCard() {
    Cards cards = cards(MOBILE_NUMBER, CARD_NUMBER);
    CardsDTO expected = cardsDTO(MOBILE_NUMBER, CARD_NUMBER, CardType.GOLD, 10000L, 500L, 9500L);
    when(cardsRepository.findFirstByMobileNumber(MOBILE_NUMBER)).thenReturn(Optional.of(cards));
    when(cardsMapper.toDto(cards)).thenReturn(expected);

    assertEquals(expected, cardsService.getCards(MOBILE_NUMBER));
    verify(cardsMapper).toDto(cards);
  }

  @Test
  void getCardsThrowsWhenCardDoesNotExist() {
    when(cardsRepository.findFirstByMobileNumber(MOBILE_NUMBER)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> cardsService.getCards(MOBILE_NUMBER));
  }

  @Test
  void updateCardsChangesAndSavesExistingCard() {
    Cards cards = cards(MOBILE_NUMBER, CARD_NUMBER);
    CardsDTO update =
        cardsDTO(MOBILE_NUMBER, CARD_NUMBER, CardType.PLATINUM, 20000L, 3000L, 17000L);
    when(cardsRepository.findFirstByCardNumber(CARD_NUMBER)).thenReturn(Optional.of(cards));

    cardsService.updateCards(update);

    assertEquals(CardType.PLATINUM, cards.getCardType());
    assertEquals(20000L, cards.getTotalLimit());
    assertEquals(3000L, cards.getAmountUsed());
    verify(cardsRepository).save(cards);
  }

  @Test
  void updateCardsThrowsWhenCardDoesNotExist() {
    CardsDTO update =
        cardsDTO(MOBILE_NUMBER, CARD_NUMBER, CardType.PLATINUM, 20000L, 3000L, 17000L);
    when(cardsRepository.findFirstByCardNumber(CARD_NUMBER)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> cardsService.updateCards(update));

    verify(cardsRepository, never()).save(any(Cards.class));
  }

  @Test
  void deleteCardsRemovesExistingCard() {
    Cards cards = cards(MOBILE_NUMBER, CARD_NUMBER);
    when(cardsRepository.findFirstByMobileNumber(MOBILE_NUMBER)).thenReturn(Optional.of(cards));

    cardsService.deleteCards(MOBILE_NUMBER);

    verify(cardsRepository).delete(cards);
  }

  @Test
  void deleteCardsThrowsWhenCardDoesNotExist() {
    when(cardsRepository.findFirstByMobileNumber(MOBILE_NUMBER)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> cardsService.deleteCards(MOBILE_NUMBER));

    verify(cardsRepository, never()).delete(any(Cards.class));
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

  private CardsDTO cardsDTO(
      String mobileNumber,
      String cardNumber,
      CardType cardType,
      Long totalLimit,
      Long amountUsed,
      Long availableAmount) {
    return new CardsDTO(
        mobileNumber, cardNumber, cardType, totalLimit, amountUsed, availableAmount);
  }
}