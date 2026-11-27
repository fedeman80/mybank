package com.mybank.acount.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

@ConfigurationProperties(prefix = "account")
public record AccountConfig(String message, Map<String,String>contact, List<String> onCall) {
}
