package com.mybank.loans.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

@Data
@ConfigurationProperties(prefix = "loans")
public class LoansConfig {
    private String message;
    private Map<String, String> contact;
    private List<String> onCall;
}
