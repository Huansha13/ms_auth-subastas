package com.subasta.ms_auth.domain.user.auditoria;

public enum LoginType {
    AZURE_AD_REDIRECT, // Login vía web de Microsoft (SSO)
    ROPC, // Login directo pidiendo usuario y contraseña en la app
    REFRESH_TOKEN, // Renovación automática de sesión sin pedir clave de nuevo
}
