package com.ohotech.trackora.trackora_api.billing.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "trial_history")
public class TrialHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "organisation_id", nullable = false, unique = true)
    private UUID organisationId;

    @Column(name = "normalized_email", nullable = false, length = 255)
    private String normalizedEmail;

    @Column(name = "normalized_org_name", nullable = false, length = 255)
    private String normalizedOrgName;

    @Column(name = "trial_starts_at", nullable = false)
    private Instant trialStartsAt;

    @Column(name = "trial_ends_at", nullable = false)
    private Instant trialEndsAt;

    @Column(name = "extended_days", nullable = false)
    private int extendedDays = 0;

    @Column(name = "extended_by")
    private UUID extendedBy;

    @Column(name = "extension_reason")
    private String extensionReason;

    @Column(name = "status", nullable = false, length = 24)
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected TrialHistory() {
    }

    public TrialHistory(
            UUID organisationId,
            String normalizedEmail,
            String normalizedOrgName,
            Instant trialStartsAt,
            Instant trialEndsAt
    ) {
        this.organisationId = organisationId;
        this.normalizedEmail = normalizedEmail;
        this.normalizedOrgName = normalizedOrgName;
        this.trialStartsAt = trialStartsAt;
        this.trialEndsAt = trialEndsAt;
        this.status = "ACTIVE";
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganisationId() {
        return organisationId;
    }

    public String getNormalizedEmail() {
        return normalizedEmail;
    }

    public String getNormalizedOrgName() {
        return normalizedOrgName;
    }

    public Instant getTrialStartsAt() {
        return trialStartsAt;
    }

    public Instant getTrialEndsAt() {
        return trialEndsAt;
    }

    public void setTrialEndsAt(Instant trialEndsAt) {
        this.trialEndsAt = trialEndsAt;
    }

    public int getExtendedDays() {
        return extendedDays;
    }

    public void setExtendedDays(int extendedDays) {
        this.extendedDays = extendedDays;
    }

    public UUID getExtendedBy() {
        return extendedBy;
    }

    public void setExtendedBy(UUID extendedBy) {
        this.extendedBy = extendedBy;
    }

    public String getExtensionReason() {
        return extensionReason;
    }

    public void setExtensionReason(String extensionReason) {
        this.extensionReason = extensionReason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
