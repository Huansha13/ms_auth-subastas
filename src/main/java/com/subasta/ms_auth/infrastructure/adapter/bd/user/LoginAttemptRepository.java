package com.subasta.ms_auth.infrastructure.adapter.bd.user;

import com.subasta.ms_auth.application.port.out.bd.ILoginAttemptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Slf4j
@Repository
@RequiredArgsConstructor
public class LoginAttemptRepository implements ILoginAttemptRepository {

    private final DatabaseClient databaseClient;

    @Override
    public Mono<Void> upsertIncrement(String email) {
        // language=TSQL
        String sql = """
                MERGE ESEGURIDAD.SGTM_INTENTOS_LOGIN AS target
                USING (VALUES (:email)) AS source (EMAIL)
                ON target.EMAIL = source.EMAIL
                WHEN MATCHED THEN
                    UPDATE SET
                        INTENTOS_FALLIDOS = INTENTOS_FALLIDOS + 1,
                        FECHA_ULTIMO_INTENTO = GETDATE(),
                        FECHAMODIFICACION = GETDATE()
                WHEN NOT MATCHED THEN
                    INSERT (EMAIL, INTENTOS_FALLIDOS, FECHA_ULTIMO_INTENTO, FECHACREACION)
                    VALUES (:email, 1, GETDATE(), GETDATE());
                """;
        return databaseClient.sql(sql)
                .bind("email", email)
                .fetch()
                .rowsUpdated()
                .then();
    }

    @Override
    public Mono<Integer> findAttemptsByEmail(String email) {
        // language=TSQL
        String sql = """
                SELECT INTENTOS_FALLIDOS
                FROM ESEGURIDAD.SGTM_INTENTOS_LOGIN
                WHERE EMAIL = :email
                """;
        return databaseClient.sql(sql)
                .bind("email", email)
                .map((row, meta) -> row.get("INTENTOS_FALLIDOS", Integer.class))
                .one()
                .defaultIfEmpty(0);
    }

    @Override
    public Mono<Void> deleteByEmail(String email) {
        // language=TSQL
        String sql = """
                DELETE FROM ESEGURIDAD.SGTM_INTENTOS_LOGIN
                WHERE EMAIL = :email
                """;
        return databaseClient.sql(sql)
                .bind("email", email)
                .fetch()
                .rowsUpdated()
                .then();
    }
}
