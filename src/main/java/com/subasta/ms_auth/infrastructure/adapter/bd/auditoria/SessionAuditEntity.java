package com.subasta.ms_auth.infrastructure.adapter.bd.auditoria;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Setter
@Getter
@Table("ESEGURIDAD.SGTM_AUDITORIA_SESIONES")
public class SessionAuditEntity {

    @Id
    @Column("ID")
    private Long id;

    @Column("USUARIO")
    private String usuario;

    @Column("SESION_UUID")
    private String sessionUuid;

    @Column("INICIO_SESION")
    private LocalDateTime sessionStart;

    @Column("FIN_SESION")
    private LocalDateTime sessionEnd;

    @Column("DIRECCION_IP")
    private String direccionIp;

    @Column("HOSTNAME")
    private String hostname;

    @Column("TIPO_INICIO")
    private String loginType;

    @Column("TIPO_CIERRE")
    private String logoutType;

    @Column("LOGIN_EXITOSO")
    private Boolean loginExitoso;

    @Column("MOTIVO_FALLO")
    private String motivoFallo;

    @Column("CREADOPOR")
    private String creadoPor;

    @Column("FECHACREACION")
    private LocalDateTime fechaCreacion;

}
