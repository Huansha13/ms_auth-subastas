package com.subasta.ms_auth.presentation.enums;

public enum HeaderEnum {
    SESSION_UUID("X-Session-Uuid");

    private final String headerName;

    HeaderEnum(String headerName) {
        this.headerName = headerName;
    }

    public String getName() {
        return headerName;
    }
}
