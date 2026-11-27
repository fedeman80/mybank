package com.mybank.acount.controller;

import com.mybank.acount.dto.CustomerDTO;
import com.mybank.acount.dto.ErrorResponseDTO;
import com.mybank.acount.dto.ResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;

@Tag(name = "My Bank Accounts API", description = "CRUD Accounts microservice REST API")
public interface AccountApi {

  @Operation(
      summary = "Create Accounts",
      description = "Create a Customer with his associated account")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "201", description = "Customer created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request")
      })
  ResponseEntity<ResponseDTO> createAccounts(@Valid CustomerDTO customer);

  @Operation(summary = "Get Accounts", description = "Get a Customer with his associated account")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Customer retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Customer not found")
      })
  ResponseEntity<CustomerDTO> getAccounts(
      @Pattern(regexp = "\\d{5}", message = "Invalid mobile number") String mobileNumber);

  @Operation(
      summary = "Update Accounts",
      description = "Update a Customer with his associated account")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Customer updated successfully"),
        @ApiResponse(
            responseCode = "500",
            description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
      })
  ResponseEntity<ResponseDTO> updateAccounts(@Valid CustomerDTO customer);

  @Operation(
      summary = "Delete Accounts",
      description = "Delete a Customer with his associated account")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Customer deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Customer not found")
      })
  ResponseEntity<ResponseDTO> deleteAccounts(
      @Pattern(regexp = "\\d{5}", message = "Invalid mobile number") String mobileNumber);
}
