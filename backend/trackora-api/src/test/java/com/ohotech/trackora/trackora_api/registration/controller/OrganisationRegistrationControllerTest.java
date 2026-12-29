
package com.ohotech.trackora.trackora_api.registration.controller;

import com.ohotech.trackora.trackora_api.common.exception.DuplicateResourceException;
import com.ohotech.trackora.trackora_api.common.exception.GlobalExceptionHandler;
import com.ohotech.trackora.trackora_api.registration.dto.RegisterOrganisationRequest;
import com.ohotech.trackora.trackora_api.registration.service.OrganisationRegistrationService;
import com.ohotech.trackora.trackora_api.registration.service.RegisteredOrganisationResult;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrganisationRegistrationControllerTest {

    private OrganisationRegistrationService registrationService;
    private MockMvc mockMvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        registrationService = mock(
                OrganisationRegistrationService.class
        );

        OrganisationRegistrationController controller =
                new OrganisationRegistrationController(
                        registrationService
                );

        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @AfterEach
    void tearDown() {
        if (validator != null) {
            validator.destroy();
        }
    }

    @Test
    void shouldReturnCreatedForValidRegistration() throws Exception {
        UUID orgId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(registrationService.register(any(RegisterOrganisationRequest.class)))
                .thenReturn(new RegisteredOrganisationResult(
                        orgId,
                        "Acme Technologies",
                        "acme-technologies",
                        userId,
                        "Himansu Nayak",
                        "admin@acme.com",
                        "ORG_ADMIN",
                        "PENDING_VERIFICATION",
                        UUID.randomUUID(),
                        "123456"
                ));

        String requestJson = """
                {
                    "organisationName": "Acme Technologies",
                    "fullName": "Himansu Nayak",
                    "email": "admin@acme.com",
                    "password": "StrongPassword@123",
                    "acceptedTerms": true
                }
                """;

        mockMvc.perform(post("/api/v1/organisations/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.organisationId").value(orgId.toString()))
                .andExpect(jsonPath("$.organisationName")
                        .value("Acme Technologies"))
                .andExpect(jsonPath("$.organisationSlug")
                        .value("acme-technologies"))
                .andExpect(jsonPath("$.administratorFullName")
                        .value("Himansu Nayak"))
                .andExpect(jsonPath("$.administratorEmail")
                        .value("admin@acme.com"))
                .andExpect(jsonPath("$.role").value("ORG_ADMIN"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        verify(registrationService)
                .register(any(RegisterOrganisationRequest.class));
    }

    @Test
    void shouldRejectMissingOrganisationName() throws Exception {

        String requestJson = """
                {
                    "fullName": "Himansu Nayak",
                    "email": "admin@acme.com",
                    "password": "StrongPassword@123",
                    "acceptedTerms": true
                }
                """;

        mockMvc.perform(post("/api/v1/organisations/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("VALIDATION_ERROR"));

        verifyNoInteractions(registrationService);
    }

    @Test
    void shouldRejectInvalidEmail() throws Exception {

        String requestJson = """
                {
                    "organisationName": "Acme Technologies",
                    "fullName": "Himansu Nayak",
                    "email": "not-an-email",
                    "password": "StrongPassword@123",
                    "acceptedTerms": true
                }
                """;

        mockMvc.perform(post("/api/v1/organisations/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("VALIDATION_ERROR"));

        verifyNoInteractions(registrationService);
    }

    @Test
    void shouldRejectShortPassword() throws Exception {

        String requestJson = """
                {
                    "organisationName": "Acme Technologies",
                    "fullName": "Himansu Nayak",
                    "email": "admin@acme.com",
                    "password": "short",
                    "acceptedTerms": true
                }
                """;

        mockMvc.perform(post("/api/v1/organisations/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("VALIDATION_ERROR"));

        verifyNoInteractions(registrationService);
    }

    @Test
    void shouldRejectUnacceptedTerms() throws Exception {

        String requestJson = """
                {
                    "organisationName": "Acme Technologies",
                    "fullName": "Himansu Nayak",
                    "email": "admin@acme.com",
                    "password": "StrongPassword@123",
                    "acceptedTerms": false
                }
                """;

        mockMvc.perform(post("/api/v1/organisations/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("VALIDATION_ERROR"));

        verifyNoInteractions(registrationService);
    }

    @Test
    void shouldNotExposePasswordOrPasswordHash() {

        RegisterOrganisationRequest request =
                new RegisterOrganisationRequest(
                        "Acme Technologies",
                        "Himansu Nayak",
                        "admin@acme.com",
                        "StrongPassword@123",
                        true
                );

        RegisteredOrganisationResult registered =
                new RegisteredOrganisationResult(
                        UUID.randomUUID(),
                        "Acme Technologies",
                        "acme-technologies",
                        UUID.randomUUID(),
                        "Himansu Nayak",
                        "admin@acme.com",
                        "ORG_ADMIN",
                        "PENDING_VERIFICATION",
                        UUID.randomUUID(),
                        null
                );

        when(registrationService.register(request))
                .thenReturn(registered);

        var response = new OrganisationRegistrationController(
                registrationService
        ).register(request);

        assertNotNull(response.getBody());

        String responseText = response.getBody().toString();

        assertFalse(responseText.contains("StrongPassword@123"));
        assertFalse(responseText.contains("secure-password-hash"));
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {

        String malformedJson = """
                {
                    "organisationName": "Acme Technologies",
                    "email":
                }
                """;

        mockMvc.perform(post("/api/v1/organisations/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("INVALID_REQUEST_BODY"));

        verifyNoInteractions(registrationService);
    }
}
