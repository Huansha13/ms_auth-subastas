package com.subasta.ms_auth.application.port.in.user;

import com.subasta.ms_auth.domain.user.User;
import reactor.core.publisher.Mono;

public interface IGetMeUserUseCase {
    Mono<User> execute(String email);
}
