package com.subasta.ms_auth.application.port.out.bd;

import com.subasta.ms_auth.domain.user.auditoria.AuditoriaSesion;
import com.subasta.ms_auth.domain.user.auditoria.TipoCierreSesion;
import reactor.core.publisher.Mono;

public interface IAuditoriaSesionRepository {
    Mono<AuditoriaSesion> save(AuditoriaSesion auditoria);
    Mono<Void> cerrarSesion(String sesionUuid, TipoCierreSesion tipoCierre);
}
