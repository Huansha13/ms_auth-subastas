package com.subasta.ms_auth.application.port.out.auth;

public interface IPasswordEncoderPort {
    String encode(String rawPassword);
}
