
package com.ohotech.trackora.trackora_api.registration.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.ohotech.trackora.trackora_api.registration.dto.RegisterOrganisationRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegisterOrganisationRequestTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void acceptsValidRegistrationRequest() {
        var request = new RegisterOrganisationRequest(
                "OHOTECH Enterprise",
                "Himansu Nayak",
                "admin@ohotech.com",
                "StrongPassword123!",
                true
        );

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void rejectsBlankOrganisationName() {
        var request = new RegisterOrganisationRequest(
                " ",
                "Himansu Nayak",
                "admin@ohotech.com",
                "StrongPassword123!",
                true
        );

        assertTrue(hasViolation(request, "organisationName"));
    }

    @Test
    void rejectsInvalidEmail() {
        var request = new RegisterOrganisationRequest(
                "OHOTECH Enterprise",
                "Himansu Nayak",
                "invalid-email",
                "StrongPassword123!",
                true
        );

        assertTrue(hasViolation(request, "email"));
    }

    @Test
    void rejectsPasswordShorterThanTwelveCharacters() {
        var request = new RegisterOrganisationRequest(
                "OHOTECH Enterprise",
                "Himansu Nayak",
                "admin@ohotech.com",
                "short123",
                true
        );

        assertTrue(hasViolation(request, "password"));
    }

    @Test
    void rejectsUnacceptedTerms() {
        var request = new RegisterOrganisationRequest(
                "OHOTECH Enterprise",
                "Himansu Nayak",
                "admin@ohotech.com",
                "StrongPassword123!",
                false
        );

        assertTrue(hasViolation(request, "acceptedTerms"));
    }
@Test
void doesNotExposePasswordInToString() {
    var request = new RegisterOrganisationRequest(
            "OHOTECH Enterprise",
            "Himansu Nayak",
            "admin@ohotech.com",
            "SensitivePassword123!",
            true
    );

    String output = request.toString();

    assertFalse(output.contains("SensitivePassword123!"));
    assertTrue(output.contains("[REDACTED]"));
}
    private boolean hasViolation(
            RegisterOrganisationRequest request,
            String property
    ) {
        return validator.validate(request)
                .stream()
                .anyMatch(violation ->
                        violation.getPropertyPath().toString().equals(property));
    }
}
