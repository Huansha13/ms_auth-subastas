package com.subasta.ms_auth.infrastructure.adapter.bd.user;

import com.subasta.ms_auth.application.port.out.bd.IUserRepository;
import com.subasta.ms_auth.domain.user.LoginUserInfo;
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
    public Mono<User> findByEmail(String email) {
        // language=TSQL
        String sql = """
            SELECT ID,
                   MODIFICADOPOR,
                   FECHACREACION,
                   FECHAMODIFICACION,
                   FECHAULTIMOCAMBIOPASSWORD,
                   USER_TENANT_ID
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
    public Mono<User> update(User user) {
        // language=TSQL
        String sql = """
            UPDATE ESEGURIDAD.SGTM_USUARIO
            SET PASSWORD = :password,
                MODIFICADOPOR = :modificadoPor,
                FECHAMODIFICACION = :fechaModificacion,
                FECHAULTIMOCAMBIOPASSWORD = :fechaUltimoCambioPassword
            WHERE ID = :id
        """;
        return databaseClient.sql(sql)
                .bind("id", user.getId())
                .bind("password", user.getPassword())
                .bind("modificadoPor", user.getModificadoPor())
                .bind("fechaModificacion",  LocalDateTime.now())
                .bind("fechaUltimoCambioPassword", LocalDateTime.now())
                .fetch()
                .rowsUpdated()
                .thenReturn(user);
    }

    @Override
    public Mono<LoginUserInfo> findLoginInfoByEmail(String email) {
        // language=TSQL
        String sql = """
            SELECT ID,
                   HABILITADO,
                   BLOQUEADO_POR_INTENTOS,
                   FECHAULTIMOCAMBIOPASSWORD,
                   FECHACREACION
            FROM ESEGURIDAD.SGTM_USUARIO
            WHERE LOGIN = :email
        """;
        return databaseClient.sql(sql)
                .bind("email", email)
                .map((row, meta) -> {
                    LoginUserInfo info = new LoginUserInfo();
                    Integer h = row.get("HABILITADO", Integer.class);
                    Integer b = row.get("BLOQUEADO_POR_INTENTOS", Integer.class);

                    info.setId(row.get("ID", Long.class));
                    info.setHabilitado(h != null && h == 1);
                    info.setBloqueadoPorIntentos(b != null && b == 1);
                    info.setFechaUltimoCambioPassword(row.get("FECHAULTIMOCAMBIOPASSWORD", LocalDateTime.class));
                    info.setFechaCreacion(row.get("FECHACREACION", LocalDateTime.class));
                    return info;
                })
                .one();
    }

    @Override
    public Mono<Void> disableUser(String email) {
        // language=TSQL
        String sql = """
            UPDATE ESEGURIDAD.SGTM_USUARIO
            SET HABILITADO = 0,
                BLOQUEADO_POR_INTENTOS = 1,
                MODIFICADOPOR = 'SYSTEMA',
                FECHAMODIFICACION = :fechaModificacion
            WHERE LOGIN = :email
        """;
        return databaseClient.sql(sql)
                .bind("email", email)
                .bind("fechaModificacion", LocalDateTime.now())
                .fetch()
                .rowsUpdated()
                .doOnNext(rows -> log.warn("[USER-DISABLE] Filas afectadas: {} para email: {}", rows, email))
                .then();
    }

    /*@Override
    public Mono<Void> enableUser(String email) {
        // language=TSQL
        String sql = """
            UPDATE ESEGURIDAD.SGTM_USUARIO
            SET HABILITADO = 1,
                MODIFICADOPOR = 'SISTEMA',
                FECHAMODIFICACION = :fechaModificacion
            WHERE LOGIN = :email
        """;
        return databaseClient.sql(sql)
                .bind("email", email)
                .bind("fechaModificacion", LocalDateTime.now())
                .fetch()
                .rowsUpdated()
                .then();
    }*/

    private UserEntity mapRow(io.r2dbc.spi.Row row) {
        UserEntity user = new UserEntity();
        user.setId(row.get("ID", Long.class));
        user.setModificadoPor(row.get("MODIFICADOPOR", String.class));
        user.setFechaCreacion(row.get("FECHACREACION", LocalDateTime.class));
        user.setFechaModificacion(row.get("FECHAMODIFICACION", LocalDateTime.class));
        user.setFechaUltimoCambioPassword(row.get("FECHAULTIMOCAMBIOPASSWORD", LocalDateTime.class));
        user.setUserTenantId(row.get("USER_TENANT_ID", String.class));
        return user;
    }
}
