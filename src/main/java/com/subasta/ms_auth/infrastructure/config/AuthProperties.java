package com.subasta.ms_auth.infrastructure.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Data
@Configuration
@ConfigurationProperties(prefix = "auth")
public class AuthProperties {
    private int passwordMaxDays;
    private int maxAttempts;
    private Duration blockDuration;
}
