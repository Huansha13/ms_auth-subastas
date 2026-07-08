package com.subasta.ms_auth.application.use_case;

import com.subasta.ms_auth.application.port.in.user.IGetMeUserUseCase;
import com.subasta.ms_auth.application.port.out.bd.IUserRepository;
import com.subasta.ms_auth.domain.user.User;
import com.subasta.ms_auth.application.annotations.UseCase;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@UseCase
@RequiredArgsConstructor
public class GetMeUserUseCase implements IGetMeUserUseCase {
    private final IUserRepository userRepository;

    @Override
    public Mono<User> execute(String email) {
        return userRepository
                .findByEmail(email)
                .switchIfEmpty(Mono.error(new RuntimeException("Usuario no encontrado")));
    }
}
