package com.ohotech.trackora.trackora_api.leads.entity;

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
@Table(name = "leads")
public class Lead {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "lead_code", length = 32)
    private String leadCode;

    @Column(name = "source", nullable = false, length = 40)
    private String source;

    @Column(name = "organisation_name", nullable = false, length = 150)
    private String organisationName;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "phone", length = 40)
    private String phone;

    @Column(name = "plan_interest", length = 80)
    private String planInterest;

    @Column(name = "message", length = 1000)
    private String message;

    @Column(name = "status", nullable = false, length = 40)
    private String status = "NEW";

    @Column(name = "priority", nullable = false, length = 20)
    private String priority = "MEDIUM";

    @Column(name = "lead_score", nullable = false)
    private int leadScore = 0;

    @Column(name = "campaign_id")
    private UUID campaignId;

    @Column(name = "merged_into_lead_id")
    private UUID mergedIntoLeadId;

    @Column(name = "assigned_to_user_id")
    private UUID assignedToUserId;

    @Column(name = "next_follow_up_at")
    private Instant nextFollowUpAt;

    @Column(name = "lost_reason", length = 500)
    private String lostReason;

    @Column(name = "converted_at")
    private Instant convertedAt;

    @Column(name = "organisation_id")
    private UUID organisationId;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Lead() {
    }

    public Lead(
            String source,
            String organisationName,
            String fullName,
            String email,
            String phone,
            String planInterest,
            String message,
            String status
    ) {
        this.source = source;
        this.organisationName = organisationName;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.planInterest = planInterest;
        this.message = message;
        this.status = status;
        this.priority = "MEDIUM";
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.leadCode == null || this.leadCode.isBlank()) {
            this.leadCode = "LD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getLeadCode() {
        return leadCode;
    }

    public String getSource() {
        return source;
    }

    public String getOrganisationName() {
        return organisationName;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getPlanInterest() {
        return planInterest;
    }

    public String getMessage() {
        return message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public UUID getAssignedToUserId() {
        return assignedToUserId;
    }

    public void setAssignedToUserId(UUID assignedToUserId) {
        this.assignedToUserId = assignedToUserId;
    }

    public Instant getNextFollowUpAt() {
        return nextFollowUpAt;
    }

    public void setNextFollowUpAt(Instant nextFollowUpAt) {
        this.nextFollowUpAt = nextFollowUpAt;
    }

    public String getLostReason() {
        return lostReason;
    }

    public void setLostReason(String lostReason) {
        this.lostReason = lostReason;
    }

    public Instant getConvertedAt() {
        return convertedAt;
    }

    public void setConvertedAt(Instant convertedAt) {
        this.convertedAt = convertedAt;
    }

    public UUID getOrganisationId() {
        return organisationId;
    }

    public void setOrganisationId(UUID organisationId) {
        this.organisationId = organisationId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public int getLeadScore() {
        return leadScore;
    }

    public void setLeadScore(int leadScore) {
        this.leadScore = leadScore;
    }

    public UUID getCampaignId() {
        return campaignId;
    }

    public void setCampaignId(UUID campaignId) {
        this.campaignId = campaignId;
    }

    public UUID getMergedIntoLeadId() {
        return mergedIntoLeadId;
    }

    public void setMergedIntoLeadId(UUID mergedIntoLeadId) {
        this.mergedIntoLeadId = mergedIntoLeadId;
    }
}
