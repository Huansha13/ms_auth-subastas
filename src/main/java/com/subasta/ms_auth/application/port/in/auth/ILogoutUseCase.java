package com.subasta.ms_auth.application.port.in.auth;

import com.subasta.ms_auth.domain.user.auditoria.LogoutType;
import reactor.core.publisher.Mono;

public interface ILogoutUseCase {
    Mono<Void> execute(String sessionUuid, LogoutType logoutType);
}
