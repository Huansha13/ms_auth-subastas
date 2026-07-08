package com.subasta.ms_auth.application.port.in.auth.dto;

public record RequestContext(
        String direccionIp,
        String hostname,
        String sessionUuid
) {
}
