package com.subasta.ms_auth.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "graph")
public class GraphProperties {
    private String baseUrl;
    private String tokenUrl;
    private String scope;
    private String tenantId;
    private String clientId;
    private String clientSecret;
    private String issuer;
    private String groupName;
}
