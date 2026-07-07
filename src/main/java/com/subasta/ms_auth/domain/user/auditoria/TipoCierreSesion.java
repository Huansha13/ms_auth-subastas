package com.subasta.ms_auth.domain.user.auditoria;

public enum TipoCierreSesion {
    MANUAL,
    TOKEN_EXPIRADO,
    ADMIN_TERMINATED,
    PASSWORD_CHANGED,
    REFRESH_FAILED,
    INACTIVIDAD
}
