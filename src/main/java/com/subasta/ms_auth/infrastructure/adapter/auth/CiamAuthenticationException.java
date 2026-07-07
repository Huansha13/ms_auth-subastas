package com.subasta.ms_auth.infrastructure.adapter.auth;

public class CiamAuthenticationException extends RuntimeException {
    public CiamAuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}
