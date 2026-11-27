package com.mybank.cards.controller;

import com.mybank.cards.config.CardsConfig;
import com.mybank.cards.constants.CardsConstants;
import com.mybank.cards.dto.CardsDTO;
import com.mybank.cards.dto.ResponseDTO;
import com.mybank.cards.service.CardsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api", produces = "application/json")
@Validated
public class CardsController implements CardApi {

  @Value("${build.version}")
  private String buildVersion;

  private final Environment environment;

  private final CardsConfig cardsConfig;

  private final CardsService cardsService;

  public CardsController(CardsService cardsService,Environment environment, CardsConfig cardsConfig) {
    this.cardsService = cardsService;
    this.environment = environment;
    this.cardsConfig = cardsConfig;
  }

  @GetMapping("/cards")
  @Override
  public ResponseEntity<CardsDTO> getCards(@RequestParam String mobileNumber) {
    return ResponseEntity.status(HttpStatus.OK).body(cardsService.getCards(mobileNumber));
  }

  @PostMapping("/cards")
  public ResponseEntity<ResponseDTO> createCards(@RequestParam String mobileNumber) {
    cardsService.createCards(mobileNumber);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            new ResponseDTO(
                CardsConstants.CARDS_CREATED_STATUS, CardsConstants.CARDS_CREATED_MESSAGE));
  }

  @PutMapping("/cards")
  public ResponseEntity<ResponseDTO> updateCards(@RequestBody CardsDTO cardsDTO) {
    cardsService.updateCards(cardsDTO);
    return ResponseEntity.status(HttpStatus.OK)
        .body(
            new ResponseDTO(
                CardsConstants.CARDS_UPDATED_STATUS, CardsConstants.CARDS_UPDATED_MESSAGE));
  }

  @DeleteMapping("/cards")
  public ResponseEntity<ResponseDTO> deleteCards(@RequestParam String mobileNumber) {
    cardsService.deleteCards(mobileNumber);
    return ResponseEntity.status(HttpStatus.OK)
        .body(
            new ResponseDTO(
                CardsConstants.CARDS_DELETED_STATUS, CardsConstants.CARDS_DELETED_MESSAGE));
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
  public ResponseEntity<CardsConfig> getServiceInfo() {
    return ResponseEntity.ok(cardsConfig);
  }
}
