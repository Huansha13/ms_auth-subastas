package com.subasta.ms_auth.application.port.out.auth;

import reactor.core.publisher.Mono;

public interface IAzureAdCiamClient {
    Mono<String> authenticate(String email, String password);
}
