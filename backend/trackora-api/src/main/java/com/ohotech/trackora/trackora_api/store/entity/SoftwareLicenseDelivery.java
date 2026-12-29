package com.ohotech.trackora.trackora_api.store.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "software_license_deliveries")
public class SoftwareLicenseDelivery {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "order_id", nullable = false, unique = true)
    private UUID orderId;

    @Column(name = "organisation_id", nullable = false)
    private UUID organisationId;

    @Column(name = "recipient_email", nullable = false, length = 255)
    private String recipientEmail;

    @Column(name = "status", nullable = false, length = 24)
    private String status = "PENDING";

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount = 0;

    @Column(name = "last_error")
    private String lastError;

    @Column(name = "next_retry_at")
    private Instant nextRetryAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected SoftwareLicenseDelivery() {
    }

    public SoftwareLicenseDelivery(UUID orderId, UUID organisationId, String recipientEmail) {
        this.orderId = orderId;
        this.organisationId = organisationId;
        this.recipientEmail = recipientEmail;
        this.status = "PENDING";
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void markSent() {
        this.attemptCount += 1;
        this.status = "SENT";
        this.sentAt = Instant.now();
        this.lastError = null;
        this.nextRetryAt = null;
        this.updatedAt = Instant.now();
    }

    public void markRetryOrFailed(String error, int maxAttempts) {
        this.attemptCount += 1;
        this.lastError = error;
        if (this.attemptCount >= maxAttempts) {
            this.status = "FAILED";
            this.nextRetryAt = null;
        } else {
            this.status = "RETRY_PENDING";
            this.nextRetryAt = Instant.now().plusSeconds(60L * this.attemptCount);
        }
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getOrderId() { return orderId; }
    public UUID getOrganisationId() { return organisationId; }
    public String getRecipientEmail() { return recipientEmail; }
    public String getStatus() { return status; }
    public int getAttemptCount() { return attemptCount; }
    public String getLastError() { return lastError; }
    public Instant getNextRetryAt() { return nextRetryAt; }
    public Instant getSentAt() { return sentAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
