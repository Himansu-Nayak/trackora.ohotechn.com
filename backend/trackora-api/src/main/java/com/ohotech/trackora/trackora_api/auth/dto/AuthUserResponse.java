package com.ohotech.trackora.trackora_api.auth.dto;

import java.util.UUID;

public record AuthUserResponse(
        UUID id,
        UUID organisationId,
        String organisationName,
        String organisationSlug,
        String email,
        String fullName,
        String role
) {
}
