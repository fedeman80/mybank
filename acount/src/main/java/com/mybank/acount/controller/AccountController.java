package com.mybank.acount.controller;

import com.mybank.acount.config.AccountConfig;
import com.mybank.acount.constants.AccountConstants;
import com.mybank.acount.dto.CustomerDTO;
import com.mybank.acount.dto.ResponseDTO;
import com.mybank.acount.service.AccountsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api", produces = "application/json")
@Validated
public class AccountController implements AccountApi {

  @Value("${build.version:local}")
  private String buildVersion;

  private final Environment environment;

  private final AccountsService accountsService;

  private final AccountConfig accountConfig;

  public AccountController(AccountsService accountsService, Environment environment,AccountConfig accountConfig){
    this.accountsService = accountsService;
    this.environment = environment;
    this.accountConfig = accountConfig;
  }

  @PostMapping(value = "/accounts", consumes = "application/json")
  @Override
  public ResponseEntity<ResponseDTO> createAccounts(@RequestBody CustomerDTO customer) {
    accountsService.createAccounts(customer);

    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            new ResponseDTO(
                AccountConstants.ACCOUNT_CREATED_STATUS, AccountConstants.ACCOUNT_CREATED_MESSAGE));
  }

  @GetMapping("/accounts")
  @Override
  public ResponseEntity<CustomerDTO> getAccounts(@RequestParam String mobileNumber) {
    CustomerDTO details = accountsService.getAccounts(mobileNumber);
    return ResponseEntity.status(HttpStatus.OK).body(details);
  }

  @PutMapping("/accounts")
  @Override
  public ResponseEntity<ResponseDTO> updateAccounts(@RequestBody CustomerDTO customer) {
    accountsService.updateAccounts(customer);
    return ResponseEntity.status(HttpStatus.OK)
        .body(
            new ResponseDTO(
                AccountConstants.ACCOUNT_UPDATED_STATUS, AccountConstants.ACCOUNT_UPDATED_MESSAGE));
  }

  @DeleteMapping("/accounts")
  @Override
  public ResponseEntity<ResponseDTO> deleteAccounts(@RequestParam String mobileNumber) {
    accountsService.deleteAccounts(mobileNumber);
    return ResponseEntity.status(HttpStatus.OK)
        .body(
            new ResponseDTO(
                AccountConstants.ACCOUNT_DELETED_STATUS, AccountConstants.ACCOUNT_DELETED_MESSAGE));
  }


  @GetMapping("/build-version")
  public ResponseEntity<String> getBuildVersion() {
    return ResponseEntity.ok(buildVersion);
  }

  @GetMapping("/java-version")
  public ResponseEntity<String> getJavaVersion() {
    return ResponseEntity.ok(environment.getProperty("myjava.version"));
  }

  @GetMapping("/service-info")
  public ResponseEntity<AccountConfig> getAccountInfo() {
   return ResponseEntity.ok(accountConfig);

  }

}
