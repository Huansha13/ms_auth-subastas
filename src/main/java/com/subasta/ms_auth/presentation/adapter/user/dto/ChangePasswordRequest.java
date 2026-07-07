package com.subasta.ms_auth.presentation.adapter.user.dto;

public record ChangePasswordRequest(
        String email,
        String userId,
        String newPassword
) {}