package com.ohotech.trackora.trackora_api.onboarding.repository;

import com.ohotech.trackora.trackora_api.onboarding.entity.OnboardingProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OnboardingProgressRepository extends JpaRepository<OnboardingProgress, UUID> {
    Optional<OnboardingProgress> findByOrganisationId(UUID organisationId);
}
