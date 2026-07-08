package com.subasta.ms_auth.application.port.in.auth.dto;

public enum LoginMessage {

    CREDENCIALES_INVALIDAS("Credenciales inválidas", "CREDENCIALES_INVALIDAS"),
    PASSWORD_FORMATO_INVALIDO("Formato de contraseña inválido", "CREDENCIALES_INVALIDAS"),
    CREDENCIALES_INCORRECTAS("Credenciales incorrectas", "CREDENCIALES_INVALIDAS"),
    CUENTA_BLOQUEADA("Cuenta bloqueada temporalmente por múltiples intentos fallidos", "CUENTA_BLOQUEADA"),
    PASSWORD_EXPIRADA("Su contraseña ha expirado. Debe cambiarla para continuar.", null),
    ERROR_INTERNO("Error interno del servidor", "ERROR_INTERNO");

    private final String text;
    private final String errorCode;

    LoginMessage(String text, String errorCode) {
        this.text = text;
        this.errorCode = errorCode;
    }

    public String text() { return text; }
    public String errorCode() { return errorCode; }
}
