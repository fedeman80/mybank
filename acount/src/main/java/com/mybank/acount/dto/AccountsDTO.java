package com.mybank.acount.dto;

import com.mybank.acount.model.AccountType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

@Schema(name = "Account Details", description = "Schema to hold account details")
public record AccountsDTO(
    @Schema(description = "Account number of the customer", example = "12345")
        @NotEmpty(message = "Account number cannot be blank")
        @Pattern(regexp = "^\\d{5}$", message = "Invalid account number format")
        Long accountNumber,
    @Schema(description = "Type of the account", example = "SAVINGS")
        @NotBlank(message = "Account type cannot be blank")
        AccountType accountType,
    @Schema(description = "Address of the branch", example = "123 Main St") String branchAddress,
    Long customerId) {}
