package com.subasta.ms_auth.application.use_case.auth;

import com.subasta.ms_auth.application.port.in.auth.ILogoutUseCase;
import com.subasta.ms_auth.application.port.out.bd.IAuditSessionRepository;
import com.subasta.ms_auth.domain.user.auditoria.LogoutType;
import com.subasta.ms_auth.application.annotations.UseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class LogoutUseCase implements ILogoutUseCase {

    private final IAuditSessionRepository auditoriaRepository;

    @Override
    public Mono<Void> execute(String sessionUuid, LogoutType logoutType) {
        log.info("[SESSION] Cerrando sesión {} tipo={}", sessionUuid, logoutType);
        return auditoriaRepository.closeSession(sessionUuid, logoutType);
    }
}
