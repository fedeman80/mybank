package com.mybank.cards.service;

import com.mybank.cards.dto.CardsDTO;

public interface CardsService {
    CardsDTO getCards(String mobileNumber);
    void createCards(String mobileNumber);
    void updateCards(CardsDTO cardsDTO);
    void deleteCards(String mobileNumber);
}
