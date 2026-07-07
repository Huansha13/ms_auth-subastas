package com.subasta.ms_auth.application.port.in.auth;

import com.subasta.ms_auth.application.port.in.auth.dto.LoginCommand;
import com.subasta.ms_auth.application.port.in.auth.dto.LoginResult;
import com.subasta.ms_auth.application.port.in.auth.dto.RequestContext;
import reactor.core.publisher.Mono;

public interface ILoginUseCase {
    Mono<LoginResult> execute(LoginCommand command, RequestContext context);
}
