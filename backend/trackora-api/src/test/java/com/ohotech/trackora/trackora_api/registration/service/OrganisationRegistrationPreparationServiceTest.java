
package com.ohotech.trackora.trackora_api.registration.service;

import com.ohotech.trackora.trackora_api.config.PasswordEncoderConfig;
import com.ohotech.trackora.trackora_api.registration.dto.RegisterOrganisationRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class OrganisationRegistrationPreparationServiceTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;
    private static PasswordEncoder passwordEncoder;

    private OrganisationRegistrationPreparationService service;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
        passwordEncoder = new PasswordEncoderConfig().passwordEncoder();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @org.junit.jupiter.api.BeforeEach
    void setUpService() {
        service = new OrganisationRegistrationPreparationService(
                validator,
                passwordEncoder
        );
    }

    @Test
    void shouldPrepareValidRegistration() {
        RegisterOrganisationRequest request =
                new RegisterOrganisationRequest(
                        "  Acme Technologies  ",
                        "  Himansu Nayak  ",
                        "  ADMIN@ACME.COM  ",
                        "StrongPassword@123",
                        true
                );

        PreparedOrganisationRegistration result =
                service.prepare(request);

        assertEquals("Acme Technologies", result.organisationName());
        assertEquals("acme-technologies", result.organisationSlug());
        assertEquals("Himansu Nayak", result.administratorFullName());
        assertEquals("admin@acme.com", result.administratorEmail());

        assertNotEquals("StrongPassword@123", result.passwordHash());
        assertTrue(passwordEncoder.matches(
                "StrongPassword@123",
                result.passwordHash()
        ));
    }

    @Test
    void shouldRejectRegistrationWhenTermsAreNotAccepted() {
        RegisterOrganisationRequest request =
                new RegisterOrganisationRequest(
                        "Acme Technologies",
                        "Himansu Nayak",
                        "admin@acme.com",
                        "StrongPassword@123",
                        false
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.prepare(request)
        );
    }

    @Test
    void shouldRejectPasswordShorterThanTwelveCharacters() {
        RegisterOrganisationRequest request =
                new RegisterOrganisationRequest(
                        "Acme Technologies",
                        "Himansu Nayak",
                        "admin@acme.com",
                        "Short123",
                        true
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.prepare(request)
        );
    }

    @Test
    void shouldRejectNullOrganisationNameThroughValidation() {
        RegisterOrganisationRequest request =
                new RegisterOrganisationRequest(
                        null,
                        "Himansu Nayak",
                        "admin@acme.com",
                        "StrongPassword@123",
                        true
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.prepare(request)
        );
    }

    @Test
    void shouldRejectNullRegistrationRequest() {
        assertThrows(
                NullPointerException.class,
                () -> service.prepare(null)
        );
    }

    @Test
    void shouldRedactPasswordHashFromPreparedResultToString() {
        RegisterOrganisationRequest request =
                new RegisterOrganisationRequest(
                        "Acme Technologies",
                        "Himansu Nayak",
                        "admin@acme.com",
                        "StrongPassword@123",
                        true
                );

        PreparedOrganisationRegistration result =
                service.prepare(request);

        assertTrue(result.toString().contains("[REDACTED]"));
        assertFalse(result.toString().contains(result.passwordHash()));
    }
}
