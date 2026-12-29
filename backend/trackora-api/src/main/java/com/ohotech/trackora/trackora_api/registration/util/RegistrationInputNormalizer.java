
package com.ohotech.trackora.trackora_api.registration.util;

import com.ohotech.trackora.trackora_api.registration.dto.RegisterOrganisationRequest;

import java.util.Locale;
import java.util.Objects;

public final class RegistrationInputNormalizer {

    private RegistrationInputNormalizer() {
        // Prevent object creation.
    }

    public static RegisterOrganisationRequest normalize(
            RegisterOrganisationRequest request
    ) {
        Objects.requireNonNull(
                request,
                "Registration request must not be null."
        );

        return new RegisterOrganisationRequest(
                stripIfPresent(request.organisationName()),
                stripIfPresent(request.fullName()),
                normalizeEmail(request.email()),
                request.password(),
                request.acceptedTerms()
        );
    }

    private static String stripIfPresent(String value) {
        return value == null ? null : value.strip();
    }

    private static String normalizeEmail(String email) {
        return email == null
                ? null
                : email.strip().toLowerCase(Locale.ROOT);
    }
}