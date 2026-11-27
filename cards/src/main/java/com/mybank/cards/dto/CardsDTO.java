package com.mybank.cards.dto;

import com.mybank.cards.model.CardType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Schema(name = "Card Details", description = "Schema to hold card details")
public record CardsDTO(
    @NotBlank(message = "Mobile number cannot be blank")
        @Pattern(regexp = "\\d{5}", message = "Mobile number must be5 digits")
        String mobileNumber,
    @NotBlank(message = "Card number cannot be blank") String cardNumber,
    @NotNull(message = "Card type cannot be null") CardType cardType,
    @NotNull(message = "Total limit cannot be null") Long totalLimit,
    @NotNull(message = "Amount used cannot be null") Long amountUsed,
    @NotNull(message = "Available amount cannot be null") Long availableAmount) {}
