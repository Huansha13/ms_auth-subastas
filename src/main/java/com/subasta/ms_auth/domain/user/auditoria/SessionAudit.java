package com.subasta.ms_auth.domain.user.auditoria;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class SessionAudit {
    private Long id;
    private String usuario;
    private String sessionUuid;
    private LocalDateTime sessionStart;
    private LocalDateTime sessionEnd;
    private String direccionIp;
    private String hostname;
    private LoginType loginType;
    private LogoutType logoutType;
    private boolean loginExitoso;
    private String motivoFallo;
    private String creadoPor;
    private LocalDateTime fechaCreacion;

    public SessionAudit() {
    }

    public SessionAudit(String usuario, String sessionUuid, String direccionIp,
                        String hostname, LoginType loginType) {
        this.usuario = usuario;
        this.sessionUuid = sessionUuid;
        this.sessionStart = LocalDateTime.now();
        this.direccionIp = direccionIp;
        this.hostname = hostname;
        this.loginType = loginType;
        this.loginExitoso = true;
        this.fechaCreacion = LocalDateTime.now();
    }

    public void marcarFallo(String motivo) {
        this.loginExitoso = false;
        this.motivoFallo = motivo;
    }

    public void close(LogoutType logoutType) {
        this.sessionEnd = LocalDateTime.now();
        this.logoutType = logoutType;
    }

}
