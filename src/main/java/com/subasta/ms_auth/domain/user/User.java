package com.subasta.ms_auth.domain.user;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class User {
    private Long id;
    private String nombres;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String tipoDocumento;
    private String numeroDocumento;
    private String cargo;
    private String usuarioPortal;
    private String password;
    private String correoAlternativo;
    private String usuarioErp;
    private String telefono;
    private String anexo;
    private Integer aCorreoPrincipal;
    private Integer aCorreoAlternativo;

    private Long idEmpresa;

    private String creadoPor;
    private LocalDateTime fechaCreacion;
    private String modificadoPor;
    private LocalDateTime fechaModificacion;
    private Integer habilitado;

    private String userTenantId;

    public User() {
    }

    public User(Long id, String nombres, String apellidoPaterno, String apellidoMaterno,
                String tipoDocumento, String numeroDocumento, String cargo, String usuarioPortal,
                String password, String correoAlternativo, String usuarioErp,
                String telefono, String anexo, Integer aCorreoPrincipal, Integer aCorreoAlternativo,
                Long idEmpresa, String creadoPor, LocalDateTime fechaCreacion,
                String modificadoPor, LocalDateTime fechaModificacion, Integer habilitado, String userTenantId) {
        this.id = id;
        this.nombres = nombres;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento;
        this.cargo = cargo;
        this.usuarioPortal = usuarioPortal;
        this.password = password;
        this.correoAlternativo = correoAlternativo;
        this.usuarioErp = usuarioErp;
        this.telefono = telefono;
        this.anexo = anexo;
        this.aCorreoPrincipal = aCorreoPrincipal;
        this.aCorreoAlternativo = aCorreoAlternativo;
        this.idEmpresa = idEmpresa;
        this.creadoPor = creadoPor;
        this.fechaCreacion = fechaCreacion;
        this.modificadoPor = modificadoPor;
        this.fechaModificacion = fechaModificacion;
        this.habilitado = habilitado;
        this.userTenantId = userTenantId;
    }

    public String getFullName() {
        StringBuilder fullName = new StringBuilder();
        if (nombres != null) {
            fullName.append(nombres).append(" ");
        }
        if (apellidoPaterno != null) {
            fullName.append(apellidoPaterno).append(" ");
        }
        if (apellidoMaterno != null) {
            fullName.append(apellidoMaterno);
        }
        return fullName.toString().trim();
    }
}
