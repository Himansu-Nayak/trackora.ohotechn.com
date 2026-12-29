package com.ohotech.trackora.trackora_api.onboarding.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "onboarding_progress")
public class OnboardingProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "organisation_id", nullable = false, unique = true)
    private UUID organisationId;

    @Column(name = "welcome_acknowledged", nullable = false)
    private boolean welcomeAcknowledged = false;

    @Column(name = "profile_completed", nullable = false)
    private boolean profileCompleted = false;

    @Column(name = "staff_invited", nullable = false)
    private boolean staffInvited = false;

    @Column(name = "plan_selected", nullable = false)
    private boolean planSelected = false;

    @Column(name = "modules_reviewed", nullable = false)
    private boolean modulesReviewed = false;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected OnboardingProgress() {
    }

    public OnboardingProgress(UUID organisationId) {
        this.organisationId = organisationId;
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
        if (welcomeAcknowledged && profileCompleted && staffInvited && planSelected && modulesReviewed && completedAt == null) {
            this.completedAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganisationId() {
        return organisationId;
    }

    public boolean isWelcomeAcknowledged() {
        return welcomeAcknowledged;
    }

    public void setWelcomeAcknowledged(boolean welcomeAcknowledged) {
        this.welcomeAcknowledged = welcomeAcknowledged;
    }

    public boolean isProfileCompleted() {
        return profileCompleted;
    }

    public void setProfileCompleted(boolean profileCompleted) {
        this.profileCompleted = profileCompleted;
    }

    public boolean isStaffInvited() {
        return staffInvited;
    }

    public void setStaffInvited(boolean staffInvited) {
        this.staffInvited = staffInvited;
    }

    public boolean isPlanSelected() {
        return planSelected;
    }

    public void setPlanSelected(boolean planSelected) {
        this.planSelected = planSelected;
    }

    public boolean isModulesReviewed() {
        return modulesReviewed;
    }

    public void setModulesReviewed(boolean modulesReviewed) {
        this.modulesReviewed = modulesReviewed;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
