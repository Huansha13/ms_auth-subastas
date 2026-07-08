package com.subasta.ms_auth.application.port.out.cache;

import reactor.core.publisher.Mono;

public interface ILoginAttemptCache {
    Mono<Integer> getAttempts(String email);
    Mono<Integer> incrementAttempts(String email);
    Mono<Void> resetAttempts(String email);
    Mono<Boolean> isBlocked(String email);
}
