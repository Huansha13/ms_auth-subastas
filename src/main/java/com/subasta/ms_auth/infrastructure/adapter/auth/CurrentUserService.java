package com.subasta.ms_auth.infrastructure.adapter.auth;

import com.subasta.ms_auth.application.port.out.auth.ICurrentUserPort;
import com.subasta.ms_auth.domain.user.RoleEnum;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class CurrentUserService implements ICurrentUserPort {

    @Override
    public Mono<String> getUserEmail() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .map(auth -> {
                    Jwt jwt = (Jwt) auth.getPrincipal();
                    return jwt.getClaimAsString("preferred_username");
                });
    }

    @Override
    public Mono<Jwt> getJwt() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .map(auth -> (Jwt) auth.getPrincipal());
    }

    @Override
    public Mono<Boolean> hasRole(RoleEnum role) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .map(auth -> auth.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .anyMatch(role.withPrefix()::equals));
    }
}
