package com.subasta.ms_auth.domain.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginUserInfo {
    private Long id;
    private boolean habilitado;
    private boolean bloqueadoPorIntentos;
    private LocalDateTime fechaUltimoCambioPassword;
    private LocalDateTime fechaCreacion;
}
