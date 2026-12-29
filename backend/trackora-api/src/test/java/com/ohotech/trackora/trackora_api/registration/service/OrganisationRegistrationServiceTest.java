package com.ohotech.trackora.trackora_api.registration.service;

import com.ohotech.trackora.trackora_api.auth.service.OtpService;
import com.ohotech.trackora.trackora_api.common.exception.DuplicateResourceException;
import com.ohotech.trackora.trackora_api.identity.entity.User;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.identity.entity.UserStatus;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.leads.entity.Lead;
import com.ohotech.trackora.trackora_api.leads.repository.LeadRepository;
import com.ohotech.trackora.trackora_api.organisation.entity.Organisation;
import com.ohotech.trackora.trackora_api.organisation.entity.OrganisationStatus;
import com.ohotech.trackora.trackora_api.organisation.repository.OrganisationRepository;
import com.ohotech.trackora.trackora_api.registration.dto.RegisterOrganisationRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrganisationRegistrationServiceTest {

    private OrganisationRegistrationPreparationService preparationService;
    private OrganisationRepository organisationRepository;
    private UserRepository userRepository;
    private LeadRepository leadRepository;
    private OtpService otpService;
    private OrganisationRegistrationService service;

    @BeforeEach
    void setUp() {
        preparationService = mock(OrganisationRegistrationPreparationService.class);
        organisationRepository = mock(OrganisationRepository.class);
        userRepository = mock(UserRepository.class);
        leadRepository = mock(LeadRepository.class);
        otpService = mock(OtpService.class);
        service = new OrganisationRegistrationService(
                preparationService,
                organisationRepository,
                userRepository,
                leadRepository,
                otpService
        );
    }

    @Test
    void shouldPersistLeadAndPendingVerificationOrganisationAndSendOtp() {
        RegisterOrganisationRequest request = new RegisterOrganisationRequest(
                "Acme Technologies",
                "Himansu Nayak",
                "admin@acme.com",
                "StrongPassword@123",
                true
        );

        when(preparationService.prepare(request)).thenReturn(
                new PreparedOrganisationRegistration(
                        "Acme Technologies",
                        "acme-technologies",
                        "Himansu Nayak",
                        "admin@acme.com",
                        "$2a$12$hashedpassword"
                )
        );
        when(userRepository.existsByEmailIgnoreCase("admin@acme.com")).thenReturn(false);
        when(organisationRepository.existsBySlug("acme-technologies")).thenReturn(false);
        when(leadRepository.save(any(Lead.class))).thenAnswer(inv -> inv.getArgument(0));
        when(organisationRepository.save(any(Organisation.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(otpService.issueOtp(any(), eq("admin@acme.com"), eq(OtpService.PURPOSE_REGISTRATION_VERIFY), any(), any()))
                .thenReturn("123456");

        RegisteredOrganisationResult result = service.register(request);

        assertEquals("Acme Technologies", result.organisationName());
        assertEquals("acme-technologies", result.organisationSlug());
        assertEquals("Himansu Nayak", result.administratorFullName());
        assertEquals("admin@acme.com", result.administratorEmail());
        assertEquals(UserRole.ORG_ADMIN.name(), result.role());
        assertEquals(OrganisationStatus.PENDING_VERIFICATION.name(), result.status());
        assertEquals("123456", result.devOtpPreview());
        verify(leadRepository, times(2)).save(any(Lead.class));
        verify(organisationRepository).save(any(Organisation.class));
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldTransitionToPendingApprovalAfterOtpVerification() {
        Organisation org = new Organisation("Acme Technologies", "acme-technologies");
        org.setStatus(OrganisationStatus.PENDING_VERIFICATION);
        User user = new User(org, "admin@acme.com", "hash", "Himansu Nayak", UserRole.ORG_ADMIN);
        user.setStatus(UserStatus.PENDING_VERIFICATION);

        when(userRepository.findByEmailIgnoreCase("admin@acme.com")).thenReturn(Optional.of(user));

        var result = service.verifyEmailOtp("admin@acme.com", "123456");

        assertEquals(UserStatus.PENDING_APPROVAL.name(), result.status());
        assertEquals(UserStatus.PENDING_APPROVAL, user.getStatus());
        assertEquals(OrganisationStatus.PENDING_APPROVAL, org.getStatus());
        verify(otpService).verifyAndConsume("admin@acme.com", OtpService.PURPOSE_REGISTRATION_VERIFY, "123456");
    }

    @Test
    void shouldThrowConflictWhenEmailAlreadyExists() {
        RegisterOrganisationRequest request = new RegisterOrganisationRequest(
                "Acme Technologies",
                "Himansu Nayak",
                "admin@acme.com",
                "StrongPassword@123",
                true
        );

        when(preparationService.prepare(request)).thenReturn(
                new PreparedOrganisationRegistration(
                        "Acme Technologies",
                        "acme-technologies",
                        "Himansu Nayak",
                        "admin@acme.com",
                        "$2a$12$hashedpassword"
                )
        );
        when(userRepository.existsByEmailIgnoreCase("admin@acme.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> service.register(request));
        verify(organisationRepository, never()).save(any());
        verify(userRepository, never()).save(any());
    }
}
