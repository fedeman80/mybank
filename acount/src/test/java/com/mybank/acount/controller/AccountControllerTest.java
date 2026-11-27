package com.mybank.acount.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mybank.acount.constants.AccountConstants;
import com.mybank.acount.dto.CustomerDTO;
import com.mybank.acount.exceptions.GlobalExceptionHandler;
import com.mybank.acount.exceptions.ResourceNotFound;
import com.mybank.acount.service.AccountsService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class AccountControllerTest {
  private static final String MOBILE_NUMBER = "12345";

  @Mock private AccountsService accountsService;
  @InjectMocks private AccountController accountController;
  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc =
        MockMvcBuilders.standaloneSetup(accountController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
  }

  @Test
  void createAccountsReturnsCreatedResponse() throws Exception {
    CustomerDTO customer = customer();

    mockMvc
        .perform(
            post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"name\":\"Alex\",\"mobileNumber\":\"12345\","
                        + "\"email\":\"alex@example.com\",\"accounts\":[]}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.statusCode").value(AccountConstants.ACCOUNT_CREATED_STATUS))
        .andExpect(jsonPath("$.message").value(AccountConstants.ACCOUNT_CREATED_MESSAGE));

    verify(accountsService).createAccounts(customer);
  }

  @Test
  void getAccountsReturnsServiceDetails() throws Exception {
    when(accountsService.getAccounts(MOBILE_NUMBER)).thenReturn(customer());

    mockMvc
        .perform(get("/api/accounts").param("mobileNumber", MOBILE_NUMBER))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Alex"))
        .andExpect(jsonPath("$.mobileNumber").value(MOBILE_NUMBER))
        .andExpect(jsonPath("$.email").value("alex@example.com"));

    verify(accountsService).getAccounts(MOBILE_NUMBER);
  }

  @Test
  void updateAccountsReturnsSuccessResponse() throws Exception {
    CustomerDTO customer = customer();

    mockMvc
        .perform(
            put("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"name\":\"Alex\",\"mobileNumber\":\"12345\","
                        + "\"email\":\"alex@example.com\",\"accounts\":[]}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.statusCode").value(AccountConstants.ACCOUNT_UPDATED_STATUS))
        .andExpect(jsonPath("$.message").value(AccountConstants.ACCOUNT_UPDATED_MESSAGE));

    verify(accountsService).updateAccounts(customer);
  }

  @Test
  void deleteAccountsReturnsSuccessResponse() throws Exception {
    mockMvc
        .perform(delete("/api/accounts").param("mobileNumber", MOBILE_NUMBER))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.statusCode").value(AccountConstants.ACCOUNT_DELETED_STATUS))
        .andExpect(jsonPath("$.message").value(AccountConstants.ACCOUNT_DELETED_MESSAGE));

    verify(accountsService).deleteAccounts(MOBILE_NUMBER);
  }

  @Test
  void getAccountsReturnsBadRequestWhenMobileNumberIsMissing() throws Exception {
    mockMvc.perform(get("/api/accounts")).andExpect(status().isBadRequest());
  }

  @Test
  void getAccountsReturnsBadRequestWhenServiceCannotFindResource() throws Exception {
    when(accountsService.getAccounts(MOBILE_NUMBER)).thenThrow(new ResourceNotFound("not found"));

    mockMvc
        .perform(get("/api/accounts").param("mobileNumber", MOBILE_NUMBER))
        .andExpect(status().isBadRequest());
  }

  private CustomerDTO customer() {
    return new CustomerDTO("Alex", MOBILE_NUMBER, "alex@example.com", List.of());
  }
}