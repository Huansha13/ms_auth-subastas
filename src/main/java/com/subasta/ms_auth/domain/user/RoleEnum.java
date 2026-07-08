package com.subasta.ms_auth.domain.user;

public enum RoleEnum {
    ADMINISTRADOR,
    POSTOR,
    AUDITOR,
    SUBASTADOR;

    public String withPrefix() {
        return "ROLE_" + name();
    }
}
