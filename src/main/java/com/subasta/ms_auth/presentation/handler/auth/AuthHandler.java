package com.subasta.ms_auth.presentation.handler.auth;

import com.subasta.ms_auth.application.port.in.auth.ILogoutUseCase;
import com.subasta.ms_auth.application.port.in.auth.ILoginUseCase;
import com.subasta.ms_auth.application.port.in.auth.dto.LoginCommand;
import com.subasta.ms_auth.application.port.in.auth.dto.LoginResult;
import com.subasta.ms_auth.application.port.in.auth.dto.RequestContext;
import com.subasta.ms_auth.presentation.handler.auth.dto.AuthRequest;
import com.subasta.ms_auth.application.port.in.auth.dto.LoginMessage;
import com.subasta.ms_auth.presentation.handler.auth.dto.LogoutRequest;
import com.subasta.ms_auth.presentation.handler.auth.dto.LoginResponse;
import com.subasta.ms_auth.presentation.annotations.Handler;
import com.subasta.ms_auth.presentation.enums.HeaderEnum;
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
    private final ILogoutUseCase logoutUseCase;

    public Mono<ServerResponse> login(ServerRequest request) {
        return request.bodyToMono(AuthRequest.class)
                .flatMap(authReq -> {
                    var sessionUuid = request.headers().firstHeader(HeaderEnum.SESSION_UUID.getName());
                    if (sessionUuid == null || sessionUuid.isBlank()) {
                        sessionUuid = UUID.randomUUID().toString();
                    }

                    var ip = request.remoteAddress()
                            .map(addr -> addr.getAddress().getHostAddress())
                            .orElse(null);

                    var hostname = request.remoteAddress()
                            .map(InetSocketAddress::getHostName)
                            .orElse(null);

                    var ctx = new RequestContext(ip, hostname, sessionUuid);

                    var cmd = new LoginCommand(authReq.getCorreo(), authReq.getPassword());
                    return loginUseCase.execute(cmd, ctx);
                })
                .flatMap(this::toResponse);
    }

    public Mono<ServerResponse> logout(ServerRequest request) {
        return request.bodyToMono(LogoutRequest.class)
                .flatMap(req -> logoutUseCase.execute(req.sessionUuid(), req.logoutType()))
                .then(ServerResponse.ok().build());
    }

    private Mono<ServerResponse> toResponse(LoginResult result) {
        return switch (result.getStatus()) {
            case SUCCESS -> {
                var sessionUuid = result.getSessionUuid();
                yield ServerResponse.ok()
                        .header(HeaderEnum.SESSION_UUID.getName(), sessionUuid)
                        .bodyValue(LoginResponse.success(result.getToken(), sessionUuid));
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
