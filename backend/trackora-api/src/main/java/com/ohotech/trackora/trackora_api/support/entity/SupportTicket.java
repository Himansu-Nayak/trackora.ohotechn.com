package com.ohotech.trackora.trackora_api.support.entity;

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
@Table(name = "support_tickets")
public class SupportTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "ticket_code", nullable = false, unique = true, length = 32)
    private String ticketCode;

    @Column(name = "organisation_id", nullable = false, updatable = false)
    private UUID organisationId;

    @Column(name = "created_by_user_id", nullable = false)
    private UUID createdByUserId;

    @Column(name = "assigned_to_user_id")
    private UUID assignedToUserId;

    @Column(name = "subject", nullable = false, length = 200)
    private String subject;

    @Column(name = "description", nullable = false, length = 2000)
    private String description;

    @Column(name = "priority", nullable = false, length = 20)
    private String priority = "MEDIUM";

    @Column(name = "category", nullable = false, length = 40)
    private String category = "GENERAL";

    @Column(name = "status", nullable = false, length = 32)
    private String status = "OPEN";

    @Column(name = "first_response_at")
    private Instant firstResponseAt;

    @Column(name = "response_sla_due_at")
    private Instant responseSlaDueAt;

    @Column(name = "resolution_sla_due_at")
    private Instant resolutionSlaDueAt;

    @Column(name = "reopened_count", nullable = false)
    private int reopenedCount = 0;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "satisfaction_rating")
    private Integer satisfactionRating;

    @Column(name = "satisfaction_feedback", length = 500)
    private String satisfactionFeedback;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected SupportTicket() {
    }

    public SupportTicket(
            UUID organisationId,
            UUID createdByUserId,
            String subject,
            String description,
            String priority,
            String category
    ) {
        this.ticketCode = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.organisationId = organisationId;
        this.createdByUserId = createdByUserId;
        this.subject = subject;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.status = "OPEN";
        Instant now = Instant.now();
        boolean urgent = "HIGH".equalsIgnoreCase(priority) || "CRITICAL".equalsIgnoreCase(priority);
        this.responseSlaDueAt = now.plusSeconds(urgent ? 4 * 3600L : 24 * 3600L);
        this.resolutionSlaDueAt = now.plusSeconds(urgent ? 24 * 3600L : 72 * 3600L);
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

    public String getTicketCode() {
        return ticketCode;
    }

    public UUID getOrganisationId() {
        return organisationId;
    }

    public UUID getCreatedByUserId() {
        return createdByUserId;
    }

    public UUID getAssignedToUserId() {
        return assignedToUserId;
    }

    public void setAssignedToUserId(UUID assignedToUserId) {
        this.assignedToUserId = assignedToUserId;
    }

    public String getSubject() {
        return subject;
    }

    public String getDescription() {
        return description;
    }

    public String getPriority() {
        return priority;
    }

    public String getCategory() {
        return category;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (("RESOLVED".equals(this.status) || "CLOSED".equals(this.status)) && "OPEN".equals(status)) {
            this.reopenedCount += 1;
            this.resolvedAt = null;
        }
        this.status = status;
        if ("RESOLVED".equals(status) && this.resolvedAt == null) {
            this.resolvedAt = Instant.now();
        }
    }

    public Instant getResponseSlaDueAt() {
        return responseSlaDueAt;
    }

    public Instant getResolutionSlaDueAt() {
        return resolutionSlaDueAt;
    }

    public int getReopenedCount() {
        return reopenedCount;
    }

    public Integer getSatisfactionRating() {
        return satisfactionRating;
    }

    public void setSatisfactionRating(Integer satisfactionRating) {
        this.satisfactionRating = satisfactionRating;
    }

    public String getSatisfactionFeedback() {
        return satisfactionFeedback;
    }

    public void setSatisfactionFeedback(String satisfactionFeedback) {
        this.satisfactionFeedback = satisfactionFeedback;
    }

    public Instant getFirstResponseAt() {
        return firstResponseAt;
    }

    public void markFirstResponse() {
        if (this.firstResponseAt == null) {
            this.firstResponseAt = Instant.now();
        }
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
