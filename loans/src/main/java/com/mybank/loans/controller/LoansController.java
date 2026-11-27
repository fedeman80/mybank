package com.mybank.loans.controller;

import com.mybank.loans.config.LoansConfig;
import com.mybank.loans.constants.LoansConstants;
import com.mybank.loans.dto.LoanDTO;
import com.mybank.loans.dto.ResponseDTO;
import com.mybank.loans.service.LoansService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@Validated
public class LoansController implements LoansApi {

  @Value("${build.version}")
  private String buildVersion;

  private final Environment environment;

  private final LoansConfig loansConfig;

  private final LoansService loansService;

  public LoansController(LoansService loansService,Environment environment, LoansConfig loansConfig) {
    this.loansService = loansService;
    this.environment = environment;
    this.loansConfig = loansConfig;
  }

  @Override
  @GetMapping("/loans")
  public ResponseEntity<LoanDTO> getLoans(@RequestParam String mobileNumber) {
    LoanDTO loans = loansService.getLoans(mobileNumber);
    return ResponseEntity.status(HttpStatus.OK).body(loans);
  }

  @Override
  @PostMapping("/loans")
  public ResponseEntity<ResponseDTO> createLoans(@RequestParam String mobileNumber) {
    loansService.createLoans(mobileNumber);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            new ResponseDTO(
                LoansConstants.LOANS_CREATED_STATUS, LoansConstants.LOANS_CREATED_MESSAGE));
  }

  @Override
  @PutMapping("/loans")
  public ResponseEntity<ResponseDTO> updateLoans(@RequestBody LoanDTO loan) {
    loansService.updateLoans(loan);
    return ResponseEntity.status(HttpStatus.OK)
        .body(
            new ResponseDTO(
                LoansConstants.LOANS_UPDATED_STATUS, LoansConstants.LOANS_UPDATED_MESSAGE));
  }

  @Override
  @DeleteMapping("/loans")
  public ResponseEntity<ResponseDTO> deleteLoans(@RequestParam String mobileNumber) {
    loansService.deleteLoans(mobileNumber);
    return ResponseEntity.status(HttpStatus.OK)
        .body(
            new ResponseDTO(
                LoansConstants.LOANS_DELETED_STATUS, LoansConstants.LOANS_DELETED_MESSAGE));
  }


  @GetMapping("/build-version")
  public ResponseEntity<String> getBuildVersion() {
    return ResponseEntity.ok(buildVersion);
  }

  @GetMapping("/java-version")
  public ResponseEntity<String> getJavaVersion() {
    return ResponseEntity.ok(environment.getProperty("java.version"));
  }

  @GetMapping("/service-info")
  public ResponseEntity<LoansConfig> getServiceInfo() {
    return ResponseEntity.ok(loansConfig);
  }
}
