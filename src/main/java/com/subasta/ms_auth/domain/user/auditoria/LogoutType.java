package com.subasta.ms_auth.domain.user.auditoria;

public enum LogoutType {
    MANUAL,
    TOKEN_EXPIRADO,
    ADMIN_TERMINATED,
    PASSWORD_CHANGED,
    REFRESH_FAILED,
    INACTIVIDAD
}
