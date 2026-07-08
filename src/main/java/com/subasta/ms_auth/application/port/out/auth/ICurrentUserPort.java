package com.subasta.ms_auth.application.port.out.auth;

import com.subasta.ms_auth.domain.user.RoleEnum;
import org.springframework.security.oauth2.jwt.Jwt;
import reactor.core.publisher.Mono;

public interface ICurrentUserPort {
    Mono<String> getUserEmail();
    Mono<Jwt> getJwt();
    Mono<Boolean> hasRole(RoleEnum role);
}
