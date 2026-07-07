package com.subasta.ms_auth.infrastructure.adapter.bd.user;

import com.subasta.ms_auth.domain.user.User;

public class UserEntityMapper {
    private UserEntityMapper() {
    }

    public static UserEntity toEntity(User user) {
        UserEntity entity = new UserEntity();
        entity.setId(user.getId());
        entity.setNombres(user.getNombres());
        entity.setApellidoPaterno(user.getApellidoPaterno());
        entity.setApellidoMaterno(user.getApellidoMaterno());
        entity.setTipoDocumento(user.getTipoDocumento());
        entity.setNumeroDocumento(user.getNumeroDocumento());
        entity.setCargo(user.getCargo());
        entity.setUsuarioPortal(user.getUsuarioPortal());
        entity.setPassword(user.getPassword());
        entity.setCorreoAlternativo(user.getCorreoAlternativo());
        entity.setTelefono(user.getTelefono());
        entity.setAnexo(user.getAnexo());
        entity.setNotificarEmail(user.getACorreoPrincipal());
        entity.setNotificarEmailAlt(user.getACorreoAlternativo());
        entity.setUsuarioErp(user.getUsuarioErp());
        entity.setIdEmpresa(user.getIdEmpresa());
        entity.setCreadoPor(user.getCreadoPor());
        entity.setFechaCreacion(user.getFechaCreacion());
        entity.setModificadoPor(user.getModificadoPor());
        entity.setFechaModificacion(user.getFechaModificacion());
        entity.setHabilitado(user.getHabilitado());
        entity.setUserTenantId(user.getUserTenantId());
        return entity;
    }

    public static User toDomain(UserEntity entity) {
        return new User(
                entity.getId(),
                entity.getNombres(),
                entity.getApellidoPaterno(),
                entity.getApellidoMaterno(),
                entity.getTipoDocumento(),
                entity.getNumeroDocumento(),
                entity.getCargo(),
                entity.getUsuarioPortal(),
                entity.getPassword(),
                entity.getCorreoAlternativo(),
                entity.getUsuarioErp(),
                entity.getTelefono(),
                entity.getAnexo(),
                entity.getNotificarEmail(),
                entity.getNotificarEmailAlt(),
                entity.getIdEmpresa(),
                entity.getCreadoPor(),
                entity.getFechaCreacion(),
                entity.getModificadoPor(),
                entity.getFechaModificacion(),
                entity.getHabilitado(),
                entity.getUserTenantId()
        );
    }
}
