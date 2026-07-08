package com.subasta.ms_auth.presentation.handler.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginResponse {
    private boolean success;
    private String token;
    private String sessionUuid;
    private boolean requiresPasswordChange;
    private String errorCode;
    private String errorMessage;

    public static LoginResponse success(String token, String sessionUuid) {
        return new LoginResponse(true, token, sessionUuid, false, null, null);
    }

    public static LoginResponse passwordExpired(String message) {
        return new LoginResponse(true, null, null, true, null, message);
    }

    public static LoginResponse error(String errorCode, String message) {
        return new LoginResponse(false, null, null, false, errorCode, message);
    }
}
