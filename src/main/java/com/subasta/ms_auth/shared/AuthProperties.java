package com.subasta.ms_auth.shared;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Data
@Configuration
@ConfigurationProperties(prefix = "auth")
public class AuthProperties {
    private int passwordMaxDays = 45;
    private int maxAttempts = 3;
    private Duration blockDuration = Duration.ofMinutes(15);
}
