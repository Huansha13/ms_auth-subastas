package com.subasta.ms_auth.infrastructure.adapter.bd.auditoria;

import com.subasta.ms_auth.domain.user.auditoria.LoginType;
import com.subasta.ms_auth.domain.user.auditoria.LogoutType;
import com.subasta.ms_auth.domain.user.auditoria.SessionAudit;

public class SessionAuditMapper {
    private SessionAuditMapper() {
    }

    public static SessionAuditEntity toEntity(SessionAudit audit) {
        SessionAuditEntity entity = new SessionAuditEntity();
        entity.setId(audit.getId());
        entity.setUsuario(audit.getUsuario());
        entity.setSessionUuid(audit.getSessionUuid());
        entity.setSessionStart(audit.getSessionStart());
        entity.setSessionEnd(audit.getSessionEnd());
        entity.setDireccionIp(audit.getDireccionIp());
        entity.setHostname(audit.getHostname());
        entity.setLoginType(audit.getLoginType() != null ? audit.getLoginType().name() : null);
        entity.setLogoutType(audit.getLogoutType() != null ? audit.getLogoutType().name() : null);
        entity.setLoginExitoso(audit.isLoginExitoso());
        entity.setMotivoFallo(audit.getMotivoFallo());
        entity.setCreadoPor(audit.getCreadoPor());
        entity.setFechaCreacion(audit.getFechaCreacion());
        return entity;
    }

    public static SessionAudit toDomain(SessionAuditEntity entity) {
        SessionAudit audit = new SessionAudit();
        audit.setId(entity.getId());
        audit.setUsuario(entity.getUsuario());
        audit.setSessionUuid(entity.getSessionUuid());
        audit.setSessionStart(entity.getSessionStart());
        audit.setSessionEnd(entity.getSessionEnd());
        audit.setDireccionIp(entity.getDireccionIp());
        audit.setHostname(entity.getHostname());
        audit.setLoginType(entity.getLoginType() != null ? LoginType.valueOf(entity.getLoginType()) : null);
        audit.setLogoutType(entity.getLogoutType() != null ? LogoutType.valueOf(entity.getLogoutType()) : null);
        audit.setLoginExitoso(entity.getLoginExitoso() != null ? entity.getLoginExitoso() : false);
        audit.setMotivoFallo(entity.getMotivoFallo());
        audit.setCreadoPor(entity.getCreadoPor());
        audit.setFechaCreacion(entity.getFechaCreacion());
        return audit;
    }
}
