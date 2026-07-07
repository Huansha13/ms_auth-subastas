package com.subasta.ms_auth.application.port.in.auth;

import com.subasta.ms_auth.domain.user.auditoria.TipoCierreSesion;
import reactor.core.publisher.Mono;

public interface ICerrarSesionUseCase {
    Mono<Void> execute(String sesionUuid, TipoCierreSesion tipoCierre);
}
