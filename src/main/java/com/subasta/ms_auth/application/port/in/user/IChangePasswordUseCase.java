package com.subasta.ms_auth.application.port.in.user;

import reactor.core.publisher.Mono;

public interface IChangePasswordUseCase {
    Mono<Void> execute(String email, String userId, String newPassword);
}