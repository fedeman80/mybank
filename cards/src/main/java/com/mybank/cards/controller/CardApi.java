package com.mybank.cards.controller;

import com.mybank.cards.dto.CardsDTO;
import com.mybank.cards.dto.ResponseDTO;
import com.mybank.cards.exceptions.ErrorResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;

@Tag(name = "My Bank Cards API", description = "CRUD Cards microservice REST API")
public interface CardApi {

  @Operation(summary = "Get Cards", description = "Get a Cards ")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Cards retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Cards not found")
      })
  ResponseEntity<CardsDTO> getCards(
      @Pattern(regexp = "\\d{5}", message = "Invalid mobile number") String mobileNumber);

  @Operation(summary = "Create Cards", description = "Create a Cards ")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "201", description = "Cards created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request")
      })
  ResponseEntity<ResponseDTO> createCards(
      @Pattern(regexp = "\\d{5}", message = "Invalid mobile number") String mobileNumber);

  @Operation(summary = "Update Cards", description = "Update a Card")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Card updated successfully"),
        @ApiResponse(
            responseCode = "500",
            description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
      })
  ResponseEntity<ResponseDTO> updateCards(@Valid CardsDTO cardsDTO);

  @Operation(summary = "Delete Cards", description = "Delete a Card")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Card deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Card not found")
      })
  ResponseEntity<ResponseDTO> deleteCards(
      @Pattern(regexp = "\\d{5}", message = "Invalid mobile number") String mobileNumber);
}
