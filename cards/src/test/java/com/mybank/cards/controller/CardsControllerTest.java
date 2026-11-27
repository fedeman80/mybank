package com.mybank.cards.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mybank.cards.constants.CardsConstants;
import com.mybank.cards.dto.CardsDTO;
import com.mybank.cards.exceptions.GlobalExceptionHandler;
import com.mybank.cards.exceptions.ResourceNotFoundException;
import com.mybank.cards.model.CardType;
import com.mybank.cards.service.CardsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class CardsControllerTest {
  private static final String MOBILE_NUMBER = "12345";
  private static final String CARD_NUMBER = "12-345-67";

  @Mock private CardsService cardsService;
  @InjectMocks private CardsController cardsController;
  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc =
        MockMvcBuilders.standaloneSetup(cardsController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
  }

  @Test
  void createCardsReturnsCreatedResponse() throws Exception {
    mockMvc
        .perform(post("/api/cards").param("mobileNumber", MOBILE_NUMBER))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.statusCode").value(CardsConstants.CARDS_CREATED_STATUS))
        .andExpect(jsonPath("$.message").value(CardsConstants.CARDS_CREATED_MESSAGE));

    verify(cardsService).createCards(MOBILE_NUMBER);
  }

  @Test
  void getCardsReturnsServiceDetails() throws Exception {
    when(cardsService.getCards(MOBILE_NUMBER)).thenReturn(cards());

    mockMvc
        .perform(get("/api/cards").param("mobileNumber", MOBILE_NUMBER))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.mobileNumber").value(MOBILE_NUMBER))
        .andExpect(jsonPath("$.cardNumber").value(CARD_NUMBER))
        .andExpect(jsonPath("$.cardType").value("GOLD"));

    verify(cardsService).getCards(MOBILE_NUMBER);
  }

  @Test
  void updateCardsReturnsSuccessResponse() throws Exception {
    CardsDTO update = cards();

    mockMvc
        .perform(
            put("/api/cards")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"mobileNumber\":\"12345\",\"cardNumber\":\"12-345-67\","
                        + "\"cardType\":\"GOLD\",\"totalLimit\":10000,"
                        + "\"amountUsed\":500,\"availableAmount\":9500}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.statusCode").value(CardsConstants.CARDS_UPDATED_STATUS))
        .andExpect(jsonPath("$.message").value(CardsConstants.CARDS_UPDATED_MESSAGE));

    verify(cardsService).updateCards(update);
  }

  @Test
  void deleteCardsReturnsSuccessResponse() throws Exception {
    mockMvc
        .perform(delete("/api/cards").param("mobileNumber", MOBILE_NUMBER))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.statusCode").value(CardsConstants.CARDS_DELETED_STATUS))
        .andExpect(jsonPath("$.message").value(CardsConstants.CARDS_DELETED_MESSAGE));

    verify(cardsService).deleteCards(MOBILE_NUMBER);
  }

  @Test
  void createCardsReturnsBadRequestWhenMobileNumberIsMissing() throws Exception {
    mockMvc.perform(post("/api/cards")).andExpect(status().isBadRequest());
  }

  @Test
  void updateCardsReturnsBadRequestWhenCardTypeIsMissing() throws Exception {
    mockMvc
        .perform(
            put("/api/cards")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"mobileNumber\":\"12345\",\"cardNumber\":\"12-345-67\","
                        + "\"cardType\":null,\"totalLimit\":10000,"
                        + "\"amountUsed\":500,\"availableAmount\":9500}"))
        .andExpect(status().isBadRequest());

    verify(cardsService, never()).updateCards(any(CardsDTO.class));
  }

  @Test
  void getCardsReturnsNotFoundWhenServiceCannotFindResource() throws Exception {
    when(cardsService.getCards(MOBILE_NUMBER))
        .thenThrow(new ResourceNotFoundException("not found"));

    mockMvc
        .perform(get("/api/cards").param("mobileNumber", MOBILE_NUMBER))
        .andExpect(status().isNotFound());
  }

  private CardsDTO cards() {
    return new CardsDTO(MOBILE_NUMBER, CARD_NUMBER, CardType.GOLD, 10000L, 500L, 9500L);
  }
}