package com.subasta.ms_auth.application.port.out.bd;

import com.subasta.ms_auth.domain.user.auditoria.SessionAudit;
import com.subasta.ms_auth.domain.user.auditoria.LogoutType;
import reactor.core.publisher.Mono;

public interface IAuditSessionRepository {
    Mono<SessionAudit> save(SessionAudit auditoria);
    Mono<Void> closeSession(String sessionUuid, LogoutType logoutType);
}
