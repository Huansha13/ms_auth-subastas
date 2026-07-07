package com.subasta.ms_auth.infrastructure.adapter.bd.user;

import com.subasta.ms_auth.application.port.out.bd.IUserRepository;
import com.subasta.ms_auth.domain.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Slf4j
@Repository
@RequiredArgsConstructor
public class UserRepository implements IUserRepository {
    private final DatabaseClient databaseClient;

    @Override
    public Mono<User> findById(Long id) {
        String sql = """
            SELECT ID, NOMBRES, APPATERNO, APMATERNO,
                   IDDOCUMENTOIDENTIDAD, NRODOCUMENTOIDENTIDAD, CARGO,
                   LOGIN, PASSWORD, EMAILALTERNATIVO, TELEFONO, ANEXO,
                   NOTIFICAREMAIL, NOTIFICAREMAILALT, LOGINERP,
                   CREADOPOR, FECHACREACION, MODIFICADOPOR, FECHAMODIFICACION,
                   HABILITADO, USER_TENANT_ID, IDEMPRESA
            FROM ESEGURIDAD.SGTM_USUARIO
            WHERE ID = :id
        """;
        return databaseClient.sql(sql)
                .bind("id", id)
                .map((row, meta) -> mapRow(row))
                .one()
                .map(UserEntityMapper::toDomain);
    }

    @Override
    public Mono<User> findByEmail(String email) {
        String sql = """
            SELECT ID, NOMBRES, APPATERNO, APMATERNO,
                   IDDOCUMENTOIDENTIDAD, NRODOCUMENTOIDENTIDAD, CARGO,
                   LOGIN, PASSWORD, EMAILALTERNATIVO, TELEFONO, ANEXO,
                   NOTIFICAREMAIL, NOTIFICAREMAILALT, LOGINERP,
                   CREADOPOR, FECHACREACION, MODIFICADOPOR, FECHAMODIFICACION,
                   HABILITADO, USER_TENANT_ID, IDEMPRESA
            FROM ESEGURIDAD.SGTM_USUARIO
            WHERE LOGIN = :email
        """;
        return databaseClient.sql(sql)
                .bind("email", email)
                .map((row, meta) -> mapRow(row))
                .one()
                .map(UserEntityMapper::toDomain);
    }

    @Override
    public Mono<User> findByLogin(String correo) {
        return findByEmail(correo);
    }

    @Override
    public Mono<User> update(User user) {
        String sql = """
            UPDATE ESEGURIDAD.SGTM_USUARIO
            SET PASSWORD = :password,
                MODIFICADOPOR = :modificadoPor,
                FECHAMODIFICACION = :fechaModificacion
            WHERE ID = :id
        """;
        return databaseClient.sql(sql)
                .bind("id", user.getId())
                .bind("password", user.getPassword())
                .bind("modificadoPor", user.getModificadoPor())
                .bind("fechaModificacion", user.getFechaModificacion() != null
                        ? user.getFechaModificacion() : LocalDateTime.now())
                .fetch()
                .rowsUpdated()
                .thenReturn(user);
    }

    private UserEntity mapRow(io.r2dbc.spi.Row row) {
        UserEntity user = new UserEntity();
        user.setId(row.get("ID", Long.class));
        user.setNombres(row.get("NOMBRES", String.class));
        user.setApellidoPaterno(row.get("APPATERNO", String.class));
        user.setApellidoMaterno(row.get("APMATERNO", String.class));
        user.setTipoDocumento(row.get("IDDOCUMENTOIDENTIDAD", String.class));
        user.setNumeroDocumento(row.get("NRODOCUMENTOIDENTIDAD", String.class));
        user.setCargo(row.get("CARGO", String.class));
        user.setUsuarioPortal(row.get("LOGIN", String.class));
        user.setPassword(row.get("PASSWORD", String.class));
        user.setCorreoAlternativo(row.get("EMAILALTERNATIVO", String.class));
        user.setTelefono(row.get("TELEFONO", String.class));
        user.setAnexo(row.get("ANEXO", String.class));
        user.setNotificarEmail(row.get("NOTIFICAREMAIL", Integer.class));
        user.setNotificarEmailAlt(row.get("NOTIFICAREMAILALT", Integer.class));
        user.setUsuarioErp(row.get("LOGINERP", String.class));
        user.setCreadoPor(row.get("CREADOPOR", String.class));
        user.setFechaCreacion(row.get("FECHACREACION", LocalDateTime.class));
        user.setModificadoPor(row.get("MODIFICADOPOR", String.class));
        user.setFechaModificacion(row.get("FECHAMODIFICACION", LocalDateTime.class));
        user.setHabilitado(row.get("HABILITADO", Integer.class));
        user.setUserTenantId(row.get("USER_TENANT_ID", String.class));
        user.setIdEmpresa(row.get("IDEMPRESA", Long.class));
        return user;
    }
}
