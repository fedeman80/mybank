package com.mybank.loans.controller;

import com.mybank.loans.dto.ErrorResponseDTO;
import com.mybank.loans.dto.LoanDTO;
import com.mybank.loans.dto.ResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;

@Tag(name = "My Bank Loans API", description = "API for managing loans")
public interface LoansApi {

  @Operation(summary = "Get Loans", description = "Get a Loan")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Loan retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Loan not found")
      })
  public ResponseEntity<LoanDTO> getLoans(
      @Pattern(regexp = "\\d{5}", message = "Invalid mobile number") String mobileNumber);

  @Operation(summary = "Create Loan", description = "Create a Loan ")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "201", description = "Loan created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request")
      })
  public ResponseEntity<ResponseDTO> createLoans(
      @Pattern(regexp = "\\d{5}", message = "Invalid mobile number") String mobileNumber);

  @Operation(summary = "Update Loan", description = "Update a Loan")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Loan updated successfully"),
        @ApiResponse(
            responseCode = "500",
            description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
      })
  public ResponseEntity<ResponseDTO> updateLoans(@Valid LoanDTO loan);

  @Operation(summary = "Delete Loan", description = "Delete a Loan ")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Loan deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Loan not found")
      })
  public ResponseEntity<ResponseDTO> deleteLoans(
      @Pattern(regexp = "\\d{5}", message = "Invalid mobile number") String mobileNumber);
}
