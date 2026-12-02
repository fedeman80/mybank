package com.mybank.cards.config;

import java.util.List;
import java.util.Map;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "cards")
public class CardsConfig {
  private String message;
  private Map<String, String> contact;
  private List<String> onCall;
}
