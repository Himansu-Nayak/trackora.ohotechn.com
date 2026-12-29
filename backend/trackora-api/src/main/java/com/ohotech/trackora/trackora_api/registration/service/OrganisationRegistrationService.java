package com.ohotech.trackora.trackora_api.registration.service;

import com.ohotech.trackora.trackora_api.auth.service.OtpService;
import com.ohotech.trackora.trackora_api.common.exception.DuplicateResourceException;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
public class OrganisationRegistrationService {

    private final OrganisationRegistrationPreparationService preparationService;
    private final OrganisationRepository organisationRepository;
    private final UserRepository userRepository;
    private final LeadRepository leadRepository;
    private final OtpService otpService;

    public OrganisationRegistrationService(
            OrganisationRegistrationPreparationService preparationService,
            OrganisationRepository organisationRepository,
            UserRepository userRepository,
            LeadRepository leadRepository,
            OtpService otpService
    ) {
        this.preparationService = preparationService;
        this.organisationRepository = organisationRepository;
        this.userRepository = userRepository;
        this.leadRepository = leadRepository;
        this.otpService = otpService;
    }

    @Transactional
    public RegisteredOrganisationResult register(RegisterOrganisationRequest request) {
        PreparedOrganisationRegistration prepared = preparationService.prepare(request);

        if (userRepository.existsByEmailIgnoreCase(prepared.administratorEmail())) {
            throw new DuplicateResourceException("An account with this work email already exists.");
        }

        // Capture lead immediately so zero registration leads are ever lost.
        Lead lead = leadRepository.save(
                new Lead(
                        "REGISTRATION",
                        prepared.organisationName(),
                        prepared.administratorFullName(),
                        prepared.administratorEmail(),
                        null,
                        null,
                        "Organisation self-registration initiated.",
                        "OTP_SENT"
                )
        );

        String uniqueSlug = resolveUniqueSlug(prepared.organisationSlug());
        Organisation orgEntity = new Organisation(prepared.organisationName(), uniqueSlug);
        orgEntity.setStatus(OrganisationStatus.PENDING_VERIFICATION);
        Organisation organisation = organisationRepository.save(orgEntity);

        User userEntity = new User(
                organisation,
                prepared.administratorEmail(),
                prepared.passwordHash(),
                prepared.administratorFullName(),
                UserRole.ORG_ADMIN
        );
        userEntity.setStatus(UserStatus.PENDING_VERIFICATION);
        User adminUser = userRepository.save(userEntity);

        lead.setOrganisationId(organisation.getId());
        lead.setUserId(adminUser.getId());
        leadRepository.save(lead);

        String devOtpPreview = otpService.issueOtp(
                adminUser.getId(),
                adminUser.getEmail(),
                OtpService.PURPOSE_REGISTRATION_VERIFY,
                "TRACKORA — Verify Your Work Email",
                "organisation workspace registration"
        );

        return new RegisteredOrganisationResult(
                organisation.getId(),
                organisation.getName(),
                organisation.getSlug(),
                adminUser.getId(),
                adminUser.getFullName(),
                adminUser.getEmail(),
                adminUser.getRole().name(),
                organisation.getStatus().name(),
                lead.getId(),
                devOtpPreview
        );
    }

    @Transactional
    public VerificationStatusResult verifyEmailOtp(String email, String otp) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        otpService.verifyAndConsume(normalizedEmail, OtpService.PURPOSE_REGISTRATION_VERIFY, otp);

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Registered user not found."));

        user.setStatus(UserStatus.PENDING_APPROVAL);
        userRepository.save(user);

        Organisation org = user.getOrganisation();
        if (org != null) {
            org.setStatus(OrganisationStatus.PENDING_APPROVAL);
            organisationRepository.save(org);
            leadRepository.findFirstByOrganisationIdOrderByCreatedAtDesc(org.getId())
                    .ifPresent(lead -> {
                        lead.setStatus("PENDING_APPROVAL");
                        leadRepository.save(lead);
                    });
        }

        return new VerificationStatusResult(
                UserStatus.PENDING_APPROVAL.name(),
                org != null ? org.getSlug() : null,
                "Email verified successfully. Your workspace is now pending Admin approval."
        );
    }

    @Transactional
    public String resendVerificationOtp(String email) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("No registration found for this email."));

        if (user.getStatus() != UserStatus.PENDING_VERIFICATION) {
            throw new IllegalArgumentException("This email is already verified.");
        }

        return otpService.issueOtp(
                user.getId(),
                user.getEmail(),
                OtpService.PURPOSE_REGISTRATION_VERIFY,
                "TRACKORA — Verify Your Work Email",
                "organisation workspace registration"
        );
    }

    private String resolveUniqueSlug(String baseSlug) {
        if (!organisationRepository.existsBySlug(baseSlug)) {
            return baseSlug;
        }
        String suffix = UUID.randomUUID().toString().substring(0, 6);
        String candidate = baseSlug.length() > 93 ? baseSlug.substring(0, 93) : baseSlug;
        return candidate + "-" + suffix;
    }

    public record VerificationStatusResult(
            String status,
            String organisationSlug,
            String message
    ) {
    }
}
