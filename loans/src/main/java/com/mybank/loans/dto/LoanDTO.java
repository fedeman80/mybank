package com.mybank.loans.dto;

import com.mybank.loans.model.LoanType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Schema(name = "Loan Details", description = "Schema to hold Loan details")
public record LoanDTO(
    @Schema(description = "mobile number", example = "12345") @NotNull @Pattern(regexp = "^\\d{5}$")
        String mobileNumber,
    @Schema(description = "loan number", example = "12-345-56") @NotBlank String loanNumber,
    @Schema(description = "loan type", example = "PERSONAL_LOAN|HOME_LOAN|CAR_LOAN") @NotNull
        LoanType loanType,
    @NotNull Long totalLoan,
    @NotNull Long amountPaid,
    @NotNull Long outstandingAmount) {}
