package com.ohotech.trackora.trackora_api.security;

import com.ohotech.trackora.trackora_api.identity.entity.UserRole;

import java.util.UUID;

public record TrackoraPrincipal(
        UUID userId,
        UUID organisationId,
        String email,
        String fullName,
        UserRole role,
        UUID sessionId
) {
    public TrackoraPrincipal(
            UUID userId,
            UUID organisationId,
            String email,
            String fullName,
            UserRole role
    ) {
        this(userId, organisationId, email, fullName, role, null);
    }
}
