package com.subasta.ms_auth.shared;

public enum RoleEnum {
    ADMINISTRADOR,
    POSTOR,
    AUDITOR,
    SUBASTADOR;

    public String withPrefix() {
        return "ROLE_" + name();
    }
}
