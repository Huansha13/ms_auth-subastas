package com.subasta.ms_auth.presentation.handler.auth.dto;

import com.subasta.ms_auth.domain.user.auditoria.LogoutType;

public record LogoutRequest(String sessionUuid, LogoutType logoutType) {}
