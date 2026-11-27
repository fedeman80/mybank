package com.mybank.acount.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.List;

@Schema(name = "Customer Details", description = "Schema to hold customer details")
public record CustomerDTO(
    @Schema(description = "Name of the customer", example = "John Doe")
        @NotBlank(message = "Name cannot be blank")
        String name,
    @Schema(description = "Mobile number of the customer", example = "12345")
        @NotBlank(message = "Mobile number cannot be blank")
        @Pattern(regexp = "^\\d{5}$", message = "Invalid mobile number format")
        String mobileNumber,
    @Schema(description = "Email of the customer", example = "john.doe@example.com")
        @NotBlank(message = "Email cannot be blank")
        @Email(message = "Invalid email format")
        String email,
    List<AccountsDTO> accounts) {}
