package com.ohotech.trackora.trackora_api.registration.service;

import java.util.UUID;

public record RegisteredOrganisationResult(
        UUID organisationId,
        String organisationName,
        String organisationSlug,
        UUID userId,
        String administratorFullName,
        String administratorEmail,
        String role,
        String status,
        UUID leadId,
        String devOtpPreview
) {
}
