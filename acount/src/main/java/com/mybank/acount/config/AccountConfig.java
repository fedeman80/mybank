package com.mybank.acount.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

@Data
@ConfigurationProperties(prefix = "account")
public class AccountConfig {
    private String message;
    private Map<String, String> contact;
    private List<String> onCall;
}
