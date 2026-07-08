package com.subasta.ms_auth.presentation.dto;

import com.subasta.ms_auth.application.exception.ErrorCode;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Map;

public record ApiErrorResponse(
        String code,
        String message,
        Map<String, Object> meta,
        OffsetDateTime timestamp
) {
    public static ApiErrorResponse of(ErrorCode code, String message, Map<String, Object> meta) {
        OffsetDateTime now = OffsetDateTime.now(ZoneId.of("America/Lima"));
        return new ApiErrorResponse(
                code.name(),
                message,
                meta,
                now
        );
    }

    public static ApiErrorResponse of(ErrorCode code, String message) {
        return of(code, message, Map.of());
    }
}
