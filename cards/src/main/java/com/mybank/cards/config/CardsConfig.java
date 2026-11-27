package com.mybank.cards.config;

import java.util.List;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cards")
public record CardsConfig(String message, Map<String, String> contact, List<String> onCall) {}
