package com.subasta.ms_auth.presentation.handler.user.dto;

public record ChangePasswordRequest(
        String email,
        String userId,
        String newPassword
) {}
