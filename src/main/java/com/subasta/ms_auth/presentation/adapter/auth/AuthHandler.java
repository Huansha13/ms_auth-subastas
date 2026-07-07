package com.subasta.ms_auth.presentation.adapter.auth;

import com.subasta.ms_auth.application.port.in.auth.ICerrarSesionUseCase;
import com.subasta.ms_auth.application.port.in.auth.ILoginUseCase;
import com.subasta.ms_auth.application.port.in.auth.dto.LoginCommand;
import com.subasta.ms_auth.application.port.in.auth.dto.LoginResult;
import com.subasta.ms_auth.application.port.in.auth.dto.RequestContext;
import com.subasta.ms_auth.presentation.adapter.auth.dto.AuthRequest;
import com.subasta.ms_auth.shared.LoginMessage;
import com.subasta.ms_auth.presentation.adapter.auth.dto.CerrarSesionRequest;
import com.subasta.ms_auth.presentation.adapter.auth.dto.LoginResponse;
import com.subasta.ms_auth.presentation.annotations.Handler;
import lombok.RequiredArgsConstructor;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;
import java.util.UUID;

@Handler
@RequiredArgsConstructor
public class AuthHandler {

    private final ILoginUseCase loginUseCase;
    private final ICerrarSesionUseCase cerrarSesionUseCase;

    public Mono<ServerResponse> login(ServerRequest request) {
        return request.bodyToMono(AuthRequest.class)
                .flatMap(authReq -> {
                    var sesionUuid = request.headers().firstHeader("X-Sesion-Uuid");
                    if (sesionUuid == null || sesionUuid.isBlank()) {
                        sesionUuid = UUID.randomUUID().toString();
                    }

                    var ip = request.remoteAddress()
                            .map(addr -> addr.getAddress().getHostAddress())
                            .orElse(null);

                    var hostname = request.remoteAddress()
                            .map(InetSocketAddress::getHostName)
                            .orElse(null);

                    var ctx = new RequestContext(ip, hostname, sesionUuid);

                    var cmd = new LoginCommand(authReq.getCorreo(), authReq.getPassword());
                    return loginUseCase.execute(cmd, ctx);
                })
                .flatMap(this::toResponse);
    }

    public Mono<ServerResponse> cerrarSesion(ServerRequest request) {
        return request.bodyToMono(CerrarSesionRequest.class)
                .flatMap(req -> cerrarSesionUseCase.execute(req.sesionUuid(), req.tipoCierre()))
                .then(ServerResponse.ok().build());
    }

    private Mono<ServerResponse> toResponse(LoginResult result) {
        return switch (result.getStatus()) {
            case SUCCESS -> {
                var sesionUuid = result.getSesionUuid();
                yield ServerResponse.ok()
                        .header("X-Sesion-Uuid", sesionUuid)
                        .bodyValue(LoginResponse.success(result.getToken(), sesionUuid));
            }
            case PASSWORD_EXPIRED ->
                ServerResponse.ok().bodyValue(LoginResponse.passwordExpired(result.getErrorMessage()));
            case BLOCKED ->
                ServerResponse.status(429).bodyValue(
                        LoginResponse.error(LoginMessage.CUENTA_BLOQUEADA.errorCode(), result.getErrorMessage()));
            case INVALID_CREDENTIALS ->
                ServerResponse.status(401).bodyValue(
                        LoginResponse.error(LoginMessage.CREDENCIALES_INVALIDAS.errorCode(), result.getErrorMessage()));
            case ERROR ->
                ServerResponse.status(500).bodyValue(
                        LoginResponse.error(LoginMessage.ERROR_INTERNO.errorCode(), result.getErrorMessage()));
        };
    }
}
