package com.subasta.ms_auth.application.use_case.user;

import com.subasta.ms_auth.application.port.in.user.IGetUserByIdUseCase;
import com.subasta.ms_auth.application.port.out.bd.IUserRepository;
import com.subasta.ms_auth.domain.user.User;
import com.subasta.ms_auth.application.annotations.UseCase;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@UseCase
@RequiredArgsConstructor
public class GetUserByIdUseCase implements IGetUserByIdUseCase {
    private final IUserRepository userRepository;

    public Mono<User> execute(Long id) {
        return userRepository.findById(id);
    }
}
