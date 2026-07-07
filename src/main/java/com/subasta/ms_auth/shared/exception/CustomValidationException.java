package com.subasta.ms_auth.shared.exception;

import lombok.Getter;

import java.util.Map;

@Getter
public class CustomValidationException extends RuntimeException {
    private final ErrorCode code;
    private final transient Map<String, Object> meta;

    public CustomValidationException(ErrorCode code, String message, Map<String, Object> meta) {
        super(message);
        this.code = code;
        this.meta = meta;
    }

    public CustomValidationException(ErrorCode code, String message) {
        this(code, message, Map.of());
    }
}
