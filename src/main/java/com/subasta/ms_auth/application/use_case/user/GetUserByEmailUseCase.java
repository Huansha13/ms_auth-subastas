package com.subasta.ms_auth.application.use_case.user;

import com.subasta.ms_auth.application.port.in.user.IGetUserByEmailUseCase;
import com.subasta.ms_auth.application.port.out.bd.IUserRepository;
import com.subasta.ms_auth.domain.user.User;
import com.subasta.ms_auth.application.annotations.UseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class GetUserByEmailUseCase implements IGetUserByEmailUseCase {
    private final IUserRepository userRepository;

    @Override
    public Mono<User> execute(String email, Long idEmpresa) {
        log.info("==> GetUserByEmailUseCase: email: {} y idEmpresa: {}", email, idEmpresa);
        return userRepository.findByEmail(email);
    }
}
