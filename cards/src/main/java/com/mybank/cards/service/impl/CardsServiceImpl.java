package com.mybank.cards.service.impl;

import com.mybank.cards.dto.CardsDTO;
import com.mybank.cards.exceptions.CardsAlreadyExistsException;
import com.mybank.cards.exceptions.ResourceNotFoundException;
import com.mybank.cards.mapper.CardsMapper;
import com.mybank.cards.model.CardType;
import com.mybank.cards.model.Cards;
import com.mybank.cards.repository.CardsRepository;
import com.mybank.cards.service.CardsService;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Random;

@Service
public class CardsServiceImpl implements CardsService {
  private static final Random RANDOM = new Random();
  public static final String NO_CARDS_FOUND_FOR_MOBILE_NUMBER =
      "No cards found for mobile number: ";
  private static final String CARDS_ALREADY_EXISTS_FOR_MOBILE_NUMBER =
      "Card already exists for mobile number: ";
    private static final String NO_CARDS_FOUND_FOR_CARD_NUMBER = "NO cards found for card number: ";
    private final CardsRepository cardsRepository;
  private final CardsMapper cardsMapper;

  public CardsServiceImpl(CardsRepository cardsRepository, CardsMapper cardsMapper) {
    this.cardsRepository = cardsRepository;
    this.cardsMapper = cardsMapper;
  }

  @Override
  public CardsDTO getCards(String mobileNumber) {
    return cardsRepository
        .findFirstByMobileNumber(mobileNumber)
        .map(cardsMapper::toDto)
        .orElseThrow(
            () -> new ResourceNotFoundException(NO_CARDS_FOUND_FOR_MOBILE_NUMBER + mobileNumber));
  }

  @Override
  public void createCards(String mobileNumber) {
    cardsRepository
        .findFirstByMobileNumber(mobileNumber)
        .ifPresentOrElse(
            cards -> {
              throw new CardsAlreadyExistsException(
                  CARDS_ALREADY_EXISTS_FOR_MOBILE_NUMBER + mobileNumber);
            },
            () -> {
              Cards cards = fillCards(mobileNumber);
              cardsRepository.save(cards);
            });
  }

  @Override
  public void updateCards(CardsDTO cardsDTO) {
    cardsRepository.findFirstByCardNumber(cardsDTO.cardNumber()).ifPresentOrElse((cards -> {
      cards.setAmountUsed(cardsDTO.amountUsed());
      cards.setTotalLimit(cardsDTO.totalLimit());
      cards.setCardType(cardsDTO.cardType());
      cardsRepository.save(cards);}

    ), () -> {
      throw new ResourceNotFoundException(NO_CARDS_FOUND_FOR_CARD_NUMBER + cardsDTO.cardNumber());
    } );

  }

  @Override
  public void deleteCards(String mobileNumber) {
    cardsRepository.findFirstByMobileNumber(mobileNumber).ifPresentOrElse(
            cardsRepository::delete,
        () -> {
          throw new ResourceNotFoundException(NO_CARDS_FOUND_FOR_MOBILE_NUMBER + mobileNumber);
        }
    );
  }

  private String generateCardsNumber() {
    return String.format(
            Locale.ROOT,
            "%02d-%03d-%02d",
            RANDOM.nextInt(100),
            RANDOM.nextInt(1000),
            RANDOM.nextInt(100));
  }

  private  @NonNull Cards fillCards(String mobileNumber) {
    Cards cards = new Cards();
    cards.setMobileNumber(mobileNumber);
    cards.setAmountUsed(500L);
    cards.setTotalLimit(10000L);
    cards.setAvailableAmount(10000L);
    cards.setCardType(CardType.GOLD);
    cards.setCardNumber(generateCardsNumber());
    return cards;
  }
}
