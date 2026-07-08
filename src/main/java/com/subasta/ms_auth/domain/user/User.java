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
public class User {
    private Long id;
    private String password;
    private String modificadoPor;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaUltimoCambioPassword;
    private String userTenantId;
}
