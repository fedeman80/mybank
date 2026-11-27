package com.mybank.acount.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mybank.acount.model.Customer;
import com.mybank.acount.repository.CustomerRepository;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@Transactional
class AccountApiIntegrationTest {

  @Autowired private WebApplicationContext webApplicationContext;
  @Autowired private CustomerRepository customerRepository;
  @Autowired private ObjectMapper objectMapper;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
  }

  @Test
  void exposesOpenApiDocumentationForAllAccountOperations() throws Exception {
    String response =
        mockMvc
            .perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
    JsonNode openApi = objectMapper.readTree(response);
    JsonNode accountOperations = openApi.path("paths").path("/api/accounts");

    assertTrue(accountOperations.has("post"));
    assertTrue(accountOperations.has("get"));
    assertTrue(accountOperations.has("put"));
    assertTrue(accountOperations.has("delete"));
    assertEquals("Create Accounts", accountOperations.path("post").path("summary").asText());
    assertEquals("Get Accounts", accountOperations.path("get").path("summary").asText());
    assertEquals("Update Accounts", accountOperations.path("put").path("summary").asText());
    assertEquals("Delete Accounts", accountOperations.path("delete").path("summary").asText());

    assertEquals(
        "CRUD Accounts microservice REST API",
        findTag(openApi.path("tags"), "My Bank Accounts API").path("description").asText());
    assertEquals(
        "Customer created successfully",
        accountOperations.path("post").path("responses").path("201").path("description").asText());
    assertEquals(
        "Invalid request",
        accountOperations.path("post").path("responses").path("400").path("description").asText());
    assertEquals(
        "Customer retrieved successfully",
        accountOperations.path("get").path("responses").path("200").path("description").asText());
    assertEquals(
        "Customer not found",
        accountOperations.path("get").path("responses").path("404").path("description").asText());
    assertEquals(
        "Customer updated successfully",
        accountOperations.path("put").path("responses").path("200").path("description").asText());
    assertEquals(
        "Internal server error",
        accountOperations.path("put").path("responses").path("500").path("description").asText());
    assertEquals(
        "Customer deleted successfully",
        accountOperations
            .path("delete")
            .path("responses")
            .path("200")
            .path("description")
            .asText());
    assertEquals(
        "Customer not found",
        accountOperations
            .path("delete")
            .path("responses")
            .path("404")
            .path("description")
            .asText());

    JsonNode mobileNumberParameter = findParameter(accountOperations.path("get"), "mobileNumber");
    assertEquals("query", mobileNumberParameter.path("in").asText());
    assertTrue(mobileNumberParameter.path("required").asBoolean());

    JsonNode errorSchema =
        accountOperations
            .path("put")
            .path("responses")
            .path("500")
            .path("content")
            .path("application/json")
            .path("schema");
    String schemaReference = errorSchema.path("$ref").asText();
    assertFalse(schemaReference.isBlank());
    String schemaName =
        URLDecoder.decode(
            schemaReference.substring(schemaReference.lastIndexOf('/') + 1),
            StandardCharsets.UTF_8);
    assertFalse(openApi.path("components").path("schemas").path(schemaName).isMissingNode());
  }

  @Test
  void getAccountsRouteInvokesControllerAndReturnsCustomer() throws Exception {
    Customer customer = new Customer();
    customer.setName("Jane Doe");
    customer.setMobileNumber("12345");
    customer.setEmail("jane.doe@example.com");
    customerRepository.saveAndFlush(customer);

    MvcResult result =
        mockMvc.perform(get("/api/accounts").param("mobileNumber", "12345")).andReturn();
    assertEquals(200, result.getResponse().getStatus(), result.getResponse().getContentAsString());
    assertTrue(result.getResponse().getContentType().startsWith(MediaType.APPLICATION_JSON_VALUE));
    String response = result.getResponse().getContentAsString();
    JsonNode customerResponse = objectMapper.readTree(response);

    assertEquals("Jane Doe", customerResponse.path("name").asText());
    assertEquals("12345", customerResponse.path("mobileNumber").asText());
  }

  private JsonNode findParameter(JsonNode operation, String name) {
    for (JsonNode parameter : operation.path("parameters")) {
      if (name.equals(parameter.path("name").asText())) {
        return parameter;
      }
    }
    throw new AssertionError("Parameter not found: " + name);
  }

  private JsonNode findTag(JsonNode tags, String name) {
    for (JsonNode tag : tags) {
      if (name.equals(tag.path("name").asText())) {
        return tag;
      }
    }
    throw new AssertionError("Tag not found: " + name);
  }
}
