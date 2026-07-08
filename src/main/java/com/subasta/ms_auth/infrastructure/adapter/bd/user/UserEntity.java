package com.subasta.ms_auth.infrastructure.adapter.bd.user;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Setter
@Getter
@Table("ESEGURIDAD.SGTM_USUARIO")
public class UserEntity {

    @Id
    @Column("ID")
    private Long id;

    @Column("NOMBRES")
    private String nombres;

    @Column("APPATERNO")
    private String apellidoPaterno;

    @Column("APMATERNO")
    private String apellidoMaterno;

    @Column("CARGO")
    private String cargo;

    @Column("IDDOCUMENTOIDENTIDAD")
    private String tipoDocumento;

    @Column("NRODOCUMENTOIDENTIDAD")
    private String numeroDocumento;

    @Column("LOGIN")
    private String usuarioPortal;

    @Column("PASSWORD")
    private String password;

    @Column("EMAILALTERNATIVO")
    private String correoAlternativo;

    @Column("TELEFONO")
    private String telefono;

    @Column("ANEXO")
    private String anexo;

    @Column("NOTIFICAREMAIL")
    private Integer notificarEmail;

    @Column("NOTIFICAREMAILALT")
    private Integer notificarEmailAlt;

    @Column("LOGINERP")
    private String usuarioErp;

    @Column("CREADOPOR")
    private String creadoPor;

    @Column("FECHACREACION")
    private LocalDateTime fechaCreacion;

    @Column("MODIFICADOPOR")
    private String modificadoPor;

    @Column("FECHAMODIFICACION")
    private LocalDateTime fechaModificacion;

    @Column("FECHAULTIMOCAMBIOPASSWORD")
    private LocalDateTime fechaUltimoCambioPassword;

    @Column("HABILITADO")
    private Integer habilitado;

    @Column("USER_TENANT_ID")
    private String userTenantId;

    @Column("IDEMPRESA")
    private Long idEmpresa;
}
