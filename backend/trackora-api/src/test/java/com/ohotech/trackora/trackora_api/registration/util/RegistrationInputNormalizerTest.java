package com.ohotech.trackora.trackora_api.registration.util;

import com.ohotech.trackora.trackora_api.registration.dto.RegisterOrganisationRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RegistrationInputNormalizerTest {

    @Test
    void trimsNamesAndNormalizesEmail() {

        var request = new RegisterOrganisationRequest(
                "  OHOTECH Enterprise  ",
                "  Himansu Nayak  ",
                "  ADMIN@OHOTECH.COM  ",
                "StrongPassword123!",
                true
        );

        var normalized = RegistrationInputNormalizer.normalize(request);

        assertEquals("OHOTECH Enterprise", normalized.organisationName());
        assertEquals("Himansu Nayak", normalized.fullName());
        assertEquals("admin@ohotech.com", normalized.email());
    }

    @Test
    void preservesPasswordExactlyAsEntered() {

        String password = "  StrongPassword123!  ";

        var request = new RegisterOrganisationRequest(
                "OHOTECH Enterprise",
                "Himansu Nayak",
                "admin@ohotech.com",
                password,
                true
        );

        var normalized = RegistrationInputNormalizer.normalize(request);

        assertEquals(password, normalized.password());
    }

    @Test
    void preservesTermsAcceptance() {

        var request = new RegisterOrganisationRequest(
                "OHOTECH Enterprise",
                "Himansu Nayak",
                "admin@ohotech.com",
                "StrongPassword123!",
                true
        );

        var normalized = RegistrationInputNormalizer.normalize(request);

        assertEquals(true, normalized.acceptedTerms());
    }

    @Test
    void rejectsNullRegistrationRequest() {

        assertThrows(
                NullPointerException.class,
                () -> RegistrationInputNormalizer.normalize(null)
        );
    }
}