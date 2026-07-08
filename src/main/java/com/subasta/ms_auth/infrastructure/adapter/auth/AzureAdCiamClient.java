package com.subasta.ms_auth.infrastructure.adapter.auth;

import com.subasta.ms_auth.application.port.out.auth.IAzureAdCiamClient;
import com.subasta.ms_auth.infrastructure.config.CiamProperties;
import com.subasta.ms_auth.application.exception.CiamAuthenticationException;
import com.subasta.ms_auth.application.port.in.auth.dto.LoginMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class AzureAdCiamClient implements IAzureAdCiamClient {

    private final CiamProperties ciamProperties;
    private final WebClient.Builder webClientBuilder;

    @Override
    public Mono<String> authenticate(String email, String password) {
        return webClientBuilder.build()
                .post()
                .uri(ciamProperties.getTokenUrl())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("grant_type", "password")
                        .with("client_id", ciamProperties.getClientId())
                        .with("client_secret", ciamProperties.getClientSecret())
                        .with("scope", ciamProperties.getScope())
                        .with("username", email)
                        .with("password", password))
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    String accessToken = (String) response.get("access_token");
                    log.info("[CIAM] Autenticación exitosa para email: {}", email);
                    return accessToken;
                })
                .onErrorResume(WebClientResponseException.class, ex -> {
                    log.warn("[CIAM] Error autenticando email: {} - status: {} - body: {}",
                            email, ex.getStatusCode(), ex.getResponseBodyAsString());
                    return Mono.error(new CiamAuthenticationException(
                            LoginMessage.CREDENCIALES_INVALIDAS.text(), ex));
                });
    }
}
