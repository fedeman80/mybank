package com.mybank.loans.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

@ConfigurationProperties(prefix = "loans")
public record LoansConfig(String message, Map<String, String> contact, List<String> onCall) {
}
