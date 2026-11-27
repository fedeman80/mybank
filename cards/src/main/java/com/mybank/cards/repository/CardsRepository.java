package com.mybank.cards.repository;

import com.mybank.cards.model.Cards;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CardsRepository extends JpaRepository<Cards, Long> {
    Optional<Cards> findFirstByMobileNumber(String mobileNumber);
    Optional<Cards> findFirstByCardNumber(String cardNumber);
}
