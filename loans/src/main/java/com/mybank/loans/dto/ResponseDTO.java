package com.mybank.loans.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "Response Details", description = "Schema to hold response details")
public record ResponseDTO(
        String statusCode,
        String message) {
}
