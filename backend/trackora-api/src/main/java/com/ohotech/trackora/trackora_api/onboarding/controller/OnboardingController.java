package com.ohotech.trackora.trackora_api.onboarding.controller;

import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.onboarding.entity.OnboardingProgress;
import com.ohotech.trackora.trackora_api.onboarding.repository.OnboardingProgressRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/onboarding")
public class OnboardingController {

    private final OnboardingProgressRepository onboardingRepository;

    public OnboardingController(OnboardingProgressRepository onboardingRepository) {
        this.onboardingRepository = onboardingRepository;
    }

    @GetMapping
    @Transactional
    public OnboardingProgress getProgress(@AuthenticationPrincipal TrackoraPrincipal principal) {
        UUID orgId = requireOrgId(principal);
        return onboardingRepository.findByOrganisationId(orgId)
                .orElseGet(() -> onboardingRepository.save(new OnboardingProgress(orgId)));
    }

    @PatchMapping
    @Transactional
    public OnboardingProgress updateProgress(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @RequestBody UpdateOnboardingRequest request
    ) {
        UUID orgId = requireOrgId(principal);
        OnboardingProgress progress = onboardingRepository.findByOrganisationId(orgId)
                .orElseGet(() -> new OnboardingProgress(orgId));

        if (request.welcomeAcknowledged() != null) {
            progress.setWelcomeAcknowledged(request.welcomeAcknowledged());
        }
        if (request.profileCompleted() != null) {
            progress.setProfileCompleted(request.profileCompleted());
        }
        if (request.staffInvited() != null) {
            progress.setStaffInvited(request.staffInvited());
        }
        if (request.planSelected() != null) {
            progress.setPlanSelected(request.planSelected());
        }
        if (request.modulesReviewed() != null) {
            progress.setModulesReviewed(request.modulesReviewed());
        }
        return onboardingRepository.save(progress);
    }

    private UUID requireOrgId(TrackoraPrincipal principal) {
        if (principal == null || principal.organisationId() == null) {
            throw new UnauthorizedException("Organisation context is required.");
        }
        return principal.organisationId();
    }

    public record UpdateOnboardingRequest(
            Boolean welcomeAcknowledged,
            Boolean profileCompleted,
            Boolean staffInvited,
            Boolean planSelected,
            Boolean modulesReviewed
    ) {
    }
}
