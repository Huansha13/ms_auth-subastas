package com.subasta.ms_auth.application.use_case.user;

import com.subasta.ms_auth.application.port.in.user.IChangePasswordUseCase;
import com.subasta.ms_auth.application.port.out.auth.IPasswordEncoderPort;
import com.subasta.ms_auth.application.port.out.bd.IUserRepository;
import com.subasta.ms_auth.application.port.out.graph.IGraphUserClient;
import com.subasta.ms_auth.application.annotations.UseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class ChangePasswordUseCase implements IChangePasswordUseCase {

    private final IGraphUserClient graphUserClient;
    private final IUserRepository userRepository;
    private final IPasswordEncoderPort passwordEncoderPort;

    @Override
    public Mono<Void> execute(String email, String userId, String newPassword) {
        log.info("EMAIL -> {}", email);
        log.info("USER TENANT ID (from front) -> {}", userId);

        if (newPassword == null || !isValidPassword(newPassword)) {
            return Mono.error(new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña debe contener al menos una mayúscula, una minúscula, un número y un carácter especial."
            ));
        }

        return userRepository.findByEmail(email)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado con correo: " + email)))
                .flatMap(user -> graphUserClient.changeUserPassword(userId, newPassword)
                        .doOnSuccess(v -> log.info("Contraseña cambiada correctamente en Azure Tenant"))
                        .doOnError(err -> log.error("Error cambiando contraseña en Azure: {}", err.getMessage()))

                        .then(Mono.defer(() -> {
                            log.info("Procediendo a actualizar BD Local...");

                            String encodedPassword = passwordEncoderPort.encode(newPassword);

                            user.setPassword(encodedPassword);
                            user.setUserTenantId(userId);

                            return userRepository.update(user)
                                    .doOnSuccess(u -> log.info("Contraseña encriptada actualizada en BD Local para ID: {}", u.getId()));
                        })))
                .then();
    }

    private boolean isValidPassword(String password) {
        String regex = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&.#_\\-])[A-Za-z\\d@$!%*?&.#_\\-]{8,}$";
        return password.matches(regex);
    }
}