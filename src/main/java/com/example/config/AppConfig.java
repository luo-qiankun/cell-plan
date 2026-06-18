package com.example.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "ai.api")
public class AppConfig {
    
    private String cozeApiBase;
    private String jwtOauthClientID;
    private String jwtOauthPrivateKey;
    private String jwtOauthPrivateKeyFilePath;

    private String jwtOauthPublicKeyID;

    private String workflowID;

    private String workflowID1;

    private String workflowID2;

    private String workflowIDcheck;

    private String workflowIDtrend;
} 