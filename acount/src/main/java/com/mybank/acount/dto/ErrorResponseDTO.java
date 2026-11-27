package com.mybank.acount.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;

@Schema(name = "Error Details", description = "Schema to hold error details")
public record ErrorResponseDTO(
    String apiPath, String errorMessage, HttpStatus errorCode, LocalDateTime errorTime) {}
