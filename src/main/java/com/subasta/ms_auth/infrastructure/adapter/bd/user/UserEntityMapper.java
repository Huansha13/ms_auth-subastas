package com.subasta.ms_auth.infrastructure.adapter.bd.user;

import com.subasta.ms_auth.domain.user.User;

public class UserEntityMapper {
    private UserEntityMapper() {
    }

    public static User toDomain(UserEntity entity) {
        return new User(
                entity.getId(),
                entity.getPassword(),
                entity.getModificadoPor(),
                entity.getFechaCreacion(),
                entity.getFechaUltimoCambioPassword(),
                entity.getUserTenantId()
        );
    }
}
