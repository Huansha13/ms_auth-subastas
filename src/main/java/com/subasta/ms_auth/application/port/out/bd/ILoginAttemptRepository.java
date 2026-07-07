package com.subasta.ms_auth.application.port.out.bd;

import reactor.core.publisher.Mono;

public interface ILoginAttemptRepository {
    Mono<Void> upsertIncrement(String email);
    Mono<Integer> findAttemptsByEmail(String email);
    Mono<Void> deleteByEmail(String email);
}
