package com.subasta.ms_auth.domain.user.auditoria;

import java.time.LocalDateTime;

public class AuditoriaSesion {
    private Long id;
    private String usuario;
    private String sesionUuid;
    private LocalDateTime inicioSesion;
    private LocalDateTime finSesion;
    private String direccionIp;
    private String hostname;
    private TipoInicioSesion tipoInicio;
    private TipoCierreSesion tipoCierre;
    private boolean loginExitoso;
    private String motivoFallo;
    private String creadoPor;
    private LocalDateTime fechaCreacion;

    public AuditoriaSesion(String usuario, String sesionUuid, String direccionIp,
                           String hostname, TipoInicioSesion tipoInicio) {
        this.usuario = usuario;
        this.sesionUuid = sesionUuid;
        this.inicioSesion = LocalDateTime.now();
        this.direccionIp = direccionIp;
        this.hostname = hostname;
        this.tipoInicio = tipoInicio;
        this.loginExitoso = true;
        this.fechaCreacion = LocalDateTime.now();
    }

    public void marcarFallo(String motivo) {
        this.loginExitoso = false;
        this.motivoFallo = motivo;
    }

    public void cerrar(TipoCierreSesion tipoCierre) {
        this.finSesion = LocalDateTime.now();
        this.tipoCierre = tipoCierre;
    }

    public Long getId() { return id; }
    public String getUsuario() { return usuario; }
    public String getSesionUuid() { return sesionUuid; }
    public LocalDateTime getInicioSesion() { return inicioSesion; }
    public LocalDateTime getFinSesion() { return finSesion; }
    public String getDireccionIp() { return direccionIp; }
    public String getHostname() { return hostname; }
    public TipoInicioSesion getTipoInicio() { return tipoInicio; }
    public TipoCierreSesion getTipoCierre() { return tipoCierre; }
    public boolean isLoginExitoso() { return loginExitoso; }
    public String getMotivoFallo() { return motivoFallo; }
    public String getCreadoPor() { return creadoPor; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
}
