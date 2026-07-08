package com.subasta.ms_auth.infrastructure.adapter.bd.auditoria;

import com.subasta.ms_auth.application.port.out.bd.IAuditSessionRepository;
import com.subasta.ms_auth.domain.user.auditoria.LogoutType;
import com.subasta.ms_auth.domain.user.auditoria.SessionAudit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Slf4j
@Repository
@RequiredArgsConstructor
public class AuditSessionRepository implements IAuditSessionRepository {

    private final DatabaseClient databaseClient;

    @Override
    public Mono<SessionAudit> save(SessionAudit auditoria) {
        SessionAuditEntity entity = SessionAuditMapper.toEntity(auditoria);

        // language=TSQL
        String sql = """
            INSERT INTO ESEGURIDAD.SGTM_AUDITORIA_SESIONES
                (USUARIO, SESION_UUID, INICIO_SESION, DIRECCION_IP, HOSTNAME,
                 TIPO_INICIO, LOGIN_EXITOSO, MOTIVO_FALLO, CREADOPOR, FECHACREACION)
            VALUES
                (:usuario, :sesionUuid, :sessionStart, :direccionIp, :hostname,
                 :loginType, :loginExitoso, :motivoFallo, :creadoPor, :fechaCreacion)
        """;
        return databaseClient.sql(sql)
                .bind("usuario", entity.getUsuario())
                .bind("sesionUuid", entity.getSessionUuid())
                .bind("sessionStart", entity.getSessionStart())
                .bind("direccionIp", entity.getDireccionIp())
                .bind("hostname", entity.getHostname())
                .bind("loginType", entity.getLoginType())
                .bind("loginExitoso", entity.getLoginExitoso())
                .bind("motivoFallo", entity.getMotivoFallo())
                .bind("creadoPor", entity.getUsuario())
                .bind("fechaCreacion", LocalDateTime.now())
                .fetch()
                .rowsUpdated()
                .thenReturn(auditoria);
    }

    @Override
    public Mono<Void> closeSession(String sessionUuid, LogoutType logoutType) {
        // language=TSQL
        String sql = """
            UPDATE ESEGURIDAD.SGTM_AUDITORIA_SESIONES
            SET FIN_SESION = :sessionEnd,
                TIPO_CIERRE = :logoutType
            WHERE SESION_UUID = :sesionUuid
              AND FIN_SESION IS NULL
        """;
        return databaseClient.sql(sql)
                .bind("sessionEnd", LocalDateTime.now())
                .bind("logoutType", logoutType.name())
                .bind("sesionUuid", sessionUuid)
                .fetch()
                .rowsUpdated()
                .then();
    }
}
