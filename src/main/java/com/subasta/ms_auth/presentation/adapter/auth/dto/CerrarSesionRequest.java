package com.subasta.ms_auth.presentation.adapter.auth.dto;

import com.subasta.ms_auth.domain.user.auditoria.TipoCierreSesion;

public record CerrarSesionRequest(String sesionUuid, TipoCierreSesion tipoCierre) {}
