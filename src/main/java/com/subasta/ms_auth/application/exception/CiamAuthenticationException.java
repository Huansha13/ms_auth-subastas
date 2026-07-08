package com.subasta.ms_auth.application.exception;

public class CiamAuthenticationException extends RuntimeException {
    public CiamAuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}
