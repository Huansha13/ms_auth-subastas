package com.subasta.ms_auth.presentation.config.logging;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;

@Component
@Slf4j
public class AuditableWebFilter implements WebFilter {

    @Override
    public @NonNull Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String operation = exchange.getRequest().getPath().value();
        Instant start = Instant.now();

        log.info("----------> [INIT] OPERATION={} | TYPE=REQUEST | METHOD={}",
                operation,
                exchange.getRequest().getMethod()
        );

        return chain.filter(exchange)
                .doOnSuccess(v -> logSuccess(operation, start))
                .doOnError(error -> logError(operation, error, start));
    }

    private void logSuccess(String operation, Instant start) {
        long duration = Duration.between(start, Instant.now()).toMillis();
        log.info("----------> [FIN] OPERATION={} | TYPE=RESPONSE | TIME_MS={}", operation, duration);
    }

    private void logError(String operation, Throwable error, Instant start) {
        long duration = Duration.between(start, Instant.now()).toMillis();
        log.error("OPERATION={} | TYPE=ERROR | ERROR={} | TIME_MS={}", operation, error.getMessage(), duration);
    }
}