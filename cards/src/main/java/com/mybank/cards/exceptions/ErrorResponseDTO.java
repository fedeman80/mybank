package com.mybank.cards.exceptions;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Schema(name = "Error Details", description = "Schema to hold error details")
public record ErrorResponseDTO(
        String apiPath, String errorMessage, HttpStatus errorCode, LocalDateTime errorTime) {}
