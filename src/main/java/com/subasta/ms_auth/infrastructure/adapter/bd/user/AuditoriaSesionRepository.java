package com.subasta.ms_auth.infrastructure.adapter.bd.user;

import com.subasta.ms_auth.application.port.out.bd.IAuditoriaSesionRepository;
import com.subasta.ms_auth.domain.user.auditoria.AuditoriaSesion;
import com.subasta.ms_auth.domain.user.auditoria.TipoCierreSesion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Slf4j
@Repository
@RequiredArgsConstructor
public class AuditoriaSesionRepository implements IAuditoriaSesionRepository {

    private final DatabaseClient databaseClient;

    @Override
    public Mono<AuditoriaSesion> save(AuditoriaSesion auditoria) {
        // language=TSQL
        String sql = """
            INSERT INTO ESEGURIDAD.SGTM_AUDITORIA_SESIONES
                (USUARIO, SESION_UUID, INICIO_SESION, DIRECCION_IP, HOSTNAME,
                 TIPO_INICIO, LOGIN_EXITOSO, MOTIVO_FALLO, CREADOPOR, FECHACREACION)
            VALUES
                (:usuario, :sesionUuid, :inicioSesion, :direccionIp, :hostname,
                 :tipoInicio, :loginExitoso, :motivoFallo, :creadoPor, :fechaCreacion)
        """;
        return databaseClient.sql(sql)
                .bind("usuario", auditoria.getUsuario())
                .bind("sesionUuid", auditoria.getSesionUuid())
                .bind("inicioSesion", auditoria.getInicioSesion())
                .bind("direccionIp", auditoria.getDireccionIp())
                .bind("hostname", auditoria.getHostname())
                .bind("tipoInicio", auditoria.getTipoInicio().name())
                .bind("loginExitoso", auditoria.isLoginExitoso())
                .bind("motivoFallo", auditoria.getMotivoFallo())
                .bind("creadoPor", auditoria.getUsuario())
                .bind("fechaCreacion", LocalDateTime.now())
                .fetch()
                .rowsUpdated()
                .thenReturn(auditoria);
    }

    @Override
    public Mono<Void> cerrarSesion(String sesionUuid, TipoCierreSesion tipoCierre) {
        String sql = """
            UPDATE ESEGURIDAD.SGTM_AUDITORIA_SESIONES
            SET FIN_SESION = :finSesion,
                TIPO_CIERRE = :tipoCierre
            WHERE SESION_UUID = :sesionUuid
              AND FIN_SESION IS NULL
        """;
        return databaseClient.sql(sql)
                .bind("finSesion", LocalDateTime.now())
                .bind("tipoCierre", tipoCierre.name())
                .bind("sesionUuid", sesionUuid)
                .fetch()
                .rowsUpdated()
                .then();
    }
}
