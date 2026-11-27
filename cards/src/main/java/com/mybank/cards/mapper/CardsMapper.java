package com.mybank.cards.mapper;

import com.mybank.cards.dto.CardsDTO;
import com.mybank.cards.model.Cards;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")

public interface CardsMapper {
    @Mapping(target = "cardId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)

    Cards toEntity(CardsDTO cardsDTO);
    CardsDTO toDto(Cards cards);
}
