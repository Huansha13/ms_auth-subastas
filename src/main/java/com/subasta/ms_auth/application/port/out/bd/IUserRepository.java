package com.subasta.ms_auth.application.port.out.bd;

import com.subasta.ms_auth.domain.user.User;
import reactor.core.publisher.Mono;

public interface IUserRepository {
    Mono<User> findByEmail(String email);
    Mono<User> update(User user);
    Mono<Boolean> isEnabled(String email);
    Mono<Void> disableUser(String email);
    Mono<Boolean> findBloqueadoPorIntentos(String email);
}
