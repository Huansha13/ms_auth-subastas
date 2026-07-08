package com.subasta.ms_auth.application.port.in.auth.dto;

import lombok.Getter;

@Getter
public class LoginResult {
    private final Status status;
    private final String token;
    private final String sessionUuid;
    private final String errorMessage;

    private LoginResult(Status status, String token, String sessionUuid, String errorMessage) {
        this.status = status;
        this.token = token;
        this.sessionUuid = sessionUuid;
        this.errorMessage = errorMessage;
    }

    public static LoginResult success(String token, String sessionUuid) {
        return new LoginResult(Status.SUCCESS, token, sessionUuid, null);
    }

    public static LoginResult passwordExpired(String errorMessage) {
        return new LoginResult(Status.PASSWORD_EXPIRED, null, null, errorMessage);
    }

    public static LoginResult blocked(String errorMessage) {
        return new LoginResult(Status.BLOCKED, null, null, errorMessage);
    }

    public static LoginResult invalidCredentials(String errorMessage) {
        return new LoginResult(Status.INVALID_CREDENTIALS, null, null, errorMessage);
    }

    public static LoginResult error(String errorMessage) {
        return new LoginResult(Status.ERROR, null, null, errorMessage);
    }

    public enum Status {
        SUCCESS,
        PASSWORD_EXPIRED,
        BLOCKED,
        INVALID_CREDENTIALS,
        ERROR
    }
}
