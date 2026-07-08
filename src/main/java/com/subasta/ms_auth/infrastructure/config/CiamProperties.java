package com.subasta.ms_auth.infrastructure.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "ciam")
public class CiamProperties {
    private String tokenUrl;
    private String clientId;
    private String clientSecret;
    private String scope;
}
