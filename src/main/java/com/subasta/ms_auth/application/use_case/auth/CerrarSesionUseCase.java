package com.subasta.ms_auth.application.use_case.auth;

import com.subasta.ms_auth.application.port.in.auth.ICerrarSesionUseCase;
import com.subasta.ms_auth.application.port.out.bd.IAuditoriaSesionRepository;
import com.subasta.ms_auth.domain.user.auditoria.TipoCierreSesion;
import com.subasta.ms_auth.shared.annotations.UseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class CerrarSesionUseCase implements ICerrarSesionUseCase {

    private final IAuditoriaSesionRepository auditoriaRepository;

    @Override
    public Mono<Void> execute(String sesionUuid, TipoCierreSesion tipoCierre) {
        log.info("[SESION] Cerrando sesión {} tipo={}", sesionUuid, tipoCierre);
        return auditoriaRepository.cerrarSesion(sesionUuid, tipoCierre);
    }
}
