package com.subasta.ms_auth.application.port.in.auth.dto;

public record LoginCommand(
        String email,
        String password
) {
}
