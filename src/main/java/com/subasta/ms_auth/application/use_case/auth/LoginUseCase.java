package com.subasta.ms_auth.application.use_case.auth;

import com.subasta.ms_auth.application.util.EmailUtil;
import com.subasta.ms_auth.application.port.in.auth.ILoginUseCase;
import com.subasta.ms_auth.application.port.in.auth.dto.LoginCommand;
import com.subasta.ms_auth.application.port.in.auth.dto.LoginResult;
import com.subasta.ms_auth.application.port.in.auth.dto.RequestContext;
import com.subasta.ms_auth.application.port.out.auth.IAzureAdCiamClient;
import com.subasta.ms_auth.application.port.out.bd.IAuditSessionRepository;
import com.subasta.ms_auth.application.port.out.bd.IUserRepository;
import com.subasta.ms_auth.application.port.out.cache.ILoginAttemptCache;
import com.subasta.ms_auth.domain.user.User;
import com.subasta.ms_auth.domain.user.auditoria.SessionAudit;
import com.subasta.ms_auth.domain.user.auditoria.LoginType;
import com.subasta.ms_auth.application.exception.CiamAuthenticationException;
import com.subasta.ms_auth.application.annotations.UseCase;
import com.subasta.ms_auth.infrastructure.config.AuthProperties;
import com.subasta.ms_auth.application.port.in.auth.dto.LoginMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class LoginUseCase implements ILoginUseCase {

    private final IUserRepository userRepository;
    private final ILoginAttemptCache attemptCache;
    private final IAzureAdCiamClient ciamClient;
    private final IAuditSessionRepository auditoriaRepository;
    private final AuthProperties authProperties;

    @Override
    public Mono<LoginResult> execute(LoginCommand command, RequestContext context) {
        if (command.email() == null || command.email().isBlank()) {
            return Mono.just(LoginResult.invalidCredentials(LoginMessage.CREDENCIALES_INVALIDAS.text()));
        }

        String email = EmailUtil.normalize(command.email());
        LoginCommand login = new LoginCommand(email, command.password());

        if (!EmailUtil.isValid(login.email())) {
            log.warn("[LOGIN] Formato de email inválido: {}", login.email());
            return Mono.just(LoginResult.invalidCredentials(LoginMessage.CREDENCIALES_INVALIDAS.text()));
        }

        return userRepository.findLoginInfoByEmail(login.email())
                .flatMap(info -> {
                    if (info.isBloqueadoPorIntentos() || !info.isHabilitado()) {
                        log.warn("[LOGIN] Usuario {}, [habilitado: {}, bloqueado: {}]",
                                login.email(), info.isHabilitado(), info.isBloqueadoPorIntentos()
                        );

                        String msg = info.isBloqueadoPorIntentos()
                                ? LoginMessage.BLOQUEADO_POR_INTENTOS.text()
                                : LoginMessage.USUARIO_INHABILITADO.text();

                        return Mono.just(LoginResult.blocked(msg));
                    }

                    return checkAttemptCacheAndProceed(login, context);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("[LOGIN] Usuario no encontrado: {}", email);
                    return Mono.just(LoginResult.invalidCredentials(LoginMessage.USUARIO_NO_ENCONTRADO.text()));
                }));
    }

    private Mono<LoginResult> checkAttemptCacheAndProceed(LoginCommand login, RequestContext context) {
        return attemptCache.isBlocked(login.email())
                .flatMap(blocked -> {
                    if (blocked.equals(Boolean.TRUE)) {
                        log.warn("[LOGIN] Cuenta bloqueada por intentos fallidos: {}", login.email());
                        return userRepository.disableUser(login.email())
                                .then(Mono.just(LoginResult.blocked(LoginMessage.CUENTA_BLOQUEADA.text())));
                    }
                    return authenticateWithCiam(login, context);
                });
    }

    private Mono<LoginResult> authenticateWithCiam(LoginCommand login, RequestContext context) {
        return ciamClient.authenticate(login.email(), login.password())
                .flatMap(token -> onAuthenticationSuccess(login.email(), context, token))
                .onErrorResume(CiamAuthenticationException.class,
                        ex -> onAuthenticationFailed(login.email(), context)
                );
    }

    private Mono<LoginResult> onAuthenticationSuccess(String email, RequestContext context, String token) {
        String sessionUuid = context.sessionUuid();
        return attemptCache.resetAttempts(email)
                .then(userRepository.findByEmail(email))
                .flatMap(user -> saveSession(email, sessionUuid, context).thenReturn(user))
                .flatMap(user -> {
                    if (isPasswordExpired(user)) {
                        log.info("[LOGIN] Contraseña vencida para email: {}", email);
                        return Mono.just(LoginResult.passwordExpired(LoginMessage.PASSWORD_EXPIRADA.text()));
                    }

                    log.info("[LOGIN] Login exitoso para email: {}", email);
                    return Mono.just(LoginResult.success(token, sessionUuid));
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("[LOGIN] Usuario no encontrado en BD: {}", email);
                    return saveSession(email, sessionUuid, context)
                            .thenReturn(LoginResult.success(token, sessionUuid));
                }));
    }

    private Mono<LoginResult> onAuthenticationFailed(String email, RequestContext context) {
        String sessionUuid = context.sessionUuid();
        return attemptCache.incrementAttempts(email)
                .flatMap(attempts -> {
                    log.warn("[LOGIN] Fallo autenticación para email: {} (intento {})", email, attempts);
                    log.warn("[LOGIN] maxAttempts={}, condition={}",
                            authProperties.getMaxAttempts(), attempts > authProperties.getMaxAttempts()
                    );

                    return registrarFallo(email, sessionUuid, context, LoginMessage.CREDENCIALES_INCORRECTAS.text())
                            .then(Mono.defer(() -> {
                                if (attempts > authProperties.getMaxAttempts()) {
                                    log.warn("[LOGIN] BLOQUEANDO usuario en BD: {}", email);
                                    return userRepository.disableUser(email)
                                            .then(Mono.just(LoginResult.blocked(LoginMessage.CUENTA_BLOQUEADA.text())));
                                }
                                return Mono.just(LoginResult.invalidCredentials(LoginMessage.CREDENCIALES_INVALIDAS.text()));
                            }));
                });
    }

    private Mono<Void> registrarFallo(String email, String sessionUuid, RequestContext context, String motivo) {
        String direccionIp = context != null ? context.direccionIp() : null;
        String hostname = context != null ? context.hostname() : null;

        var audit = new SessionAudit(email, sessionUuid, direccionIp, hostname, LoginType.ROPC);
        audit.marcarFallo(motivo);
        return auditoriaRepository.save(audit).then();
    }

    private Mono<Void> saveSession(String email, String sessionUuid, RequestContext context) {
        String direccionIp = context != null ? context.direccionIp() : null;
        String hostname = context != null ? context.hostname() : null;

        var audit = new SessionAudit(email, sessionUuid, direccionIp, hostname, LoginType.ROPC);
        return auditoriaRepository.save(audit).then();
    }

    private boolean isPasswordExpired(User user) {
        LocalDateTime lastChange = user.getFechaUltimoCambioPassword();

        if (lastChange == null) {
            lastChange = user.getFechaCreacion();
        }

        if (lastChange == null) {
            return false;
        }

        long daysSinceChange = ChronoUnit.DAYS.between(lastChange, LocalDateTime.now());
        return daysSinceChange > authProperties.getPasswordMaxDays();
    }
}
