package com.mybank.loans.controller;

import com.mybank.loans.constants.LoansConstants;
import com.mybank.loans.dto.LoanDTO;
import com.mybank.loans.exceptions.GlobalExceptionHandler;
import com.mybank.loans.exceptions.ResourceNotFoundException;
import com.mybank.loans.model.LoanType;
import com.mybank.loans.service.LoansService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class LoansControllerTest {


  private static final String MOBILE_NUMBER = "12345";
  private static final String LOAN_NUMBER = "12-345-67";

  @Mock private LoansService loansService;
  @InjectMocks private LoansController loansController;
  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc =
        MockMvcBuilders.standaloneSetup(loansController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
  }

  @Test
  void createLoansReturnsCreatedResponse() throws Exception {
    mockMvc
        .perform(post("/api/loans").param("mobileNumber", MOBILE_NUMBER))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.statusCode").value(LoansConstants.LOANS_CREATED_STATUS))
        .andExpect(jsonPath("$.message").value(LoansConstants.LOANS_CREATED_MESSAGE));

    verify(loansService).createLoans(MOBILE_NUMBER);
  }

  @Test
  void getLoansReturnsServiceDetails() throws Exception {
    when(loansService.getLoans(MOBILE_NUMBER)).thenReturn(loan());

    mockMvc
        .perform(get("/api/loans").param("mobileNumber", MOBILE_NUMBER))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.mobileNumber").value(MOBILE_NUMBER))
        .andExpect(jsonPath("$.loanNumber").value(LOAN_NUMBER))
        .andExpect(jsonPath("$.loanType").value("CAR_LOAN"));

    verify(loansService).getLoans(MOBILE_NUMBER);
  }

  @Test
  void updateLoansReturnsSuccessResponse() throws Exception {
    LoanDTO update = loan();

    mockMvc
        .perform(
            put("/api/loans")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"mobileNumber\":\"12345\",\"loanNumber\":\"12-345-67\","
                        + "\"loanType\":\"CAR_LOAN\",\"totalLoan\":3333,"
                        + "\"amountPaid\":1000,\"outstandingAmount\":222}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.statusCode").value(LoansConstants.LOANS_UPDATED_STATUS))
        .andExpect(jsonPath("$.message").value(LoansConstants.LOANS_UPDATED_MESSAGE));

    verify(loansService).updateLoans(update);
  }

  @Test
  void deleteLoansReturnsSuccessResponse() throws Exception {
    mockMvc
        .perform(delete("/api/loans").param("mobileNumber", MOBILE_NUMBER))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.statusCode").value(LoansConstants.LOANS_DELETED_STATUS))
        .andExpect(jsonPath("$.message").value(LoansConstants.LOANS_DELETED_MESSAGE));

    verify(loansService).deleteLoans(MOBILE_NUMBER);
  }

  @Test
  void createLoansReturnsBadRequestWhenMobileNumberIsMissing() throws Exception {
    mockMvc.perform(post("/api/loans")).andExpect(status().isBadRequest());
  }

  @Test
  void getLoansReturnsNotFoundWhenServiceCannotFindResource() throws Exception {
    when(loansService.getLoans(MOBILE_NUMBER))
        .thenThrow(new ResourceNotFoundException("not found"));

    mockMvc
        .perform(get("/api/loans").param("mobileNumber", MOBILE_NUMBER))
        .andExpect(status().isNotFound());
  }

  private LoanDTO loan() {
    return new LoanDTO(MOBILE_NUMBER, LOAN_NUMBER, LoanType.CAR_LOAN, 3333L, 1000L, 222L);
  }
}