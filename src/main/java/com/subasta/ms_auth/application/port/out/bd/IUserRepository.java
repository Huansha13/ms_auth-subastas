package com.subasta.ms_auth.application.port.out.bd;

import com.subasta.ms_auth.domain.user.User;
import reactor.core.publisher.Mono;

public interface IUserRepository {
    Mono<User> findById(Long id);
    Mono<User> findByEmail(String email);
    Mono<User> findByLogin(String correo);
    Mono<User> update(User user);
}
