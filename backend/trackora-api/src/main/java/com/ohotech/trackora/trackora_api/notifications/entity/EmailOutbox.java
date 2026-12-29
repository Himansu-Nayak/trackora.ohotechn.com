package com.ohotech.trackora.trackora_api.notifications.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "email_outbox")
public class EmailOutbox {

    private static final int MAX_RETRIES = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "recipient_email", nullable = false, length = 255)
    private String recipientEmail;

    @Column(name = "subject", nullable = false, length = 255)
    private String subject;

    @Column(name = "body", nullable = false, columnDefinition = "TEXT")
    private String body;

    @Column(name = "template_code", nullable = false, length = 60)
    private String templateCode;

    @Column(name = "status", nullable = false, length = 24)
    private String status = "QUEUED";

    @Column(name = "retry_count", nullable = false)
    private int retryCount = 0;

    @Column(name = "next_retry_at")
    private Instant nextRetryAt;

    @Column(name = "idempotency_key", length = 120)
    private String idempotencyKey;

    @Column(name = "last_error", length = 500)
    private String lastError;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected EmailOutbox() {
    }

    public EmailOutbox(
            String recipientEmail,
            String subject,
            String body,
            String templateCode
    ) {
        this.recipientEmail = recipientEmail;
        this.subject = subject;
        this.body = body;
        this.templateCode = templateCode;
        this.status = "QUEUED";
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

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }

    public String getTemplateCode() {
        return templateCode;
    }

    public String getStatus() {
        return status;
    }

    public void markProcessing() {
        this.status = "PROCESSING";
    }

    public void markSent() {
        this.status = "SENT";
        this.sentAt = Instant.now();
        this.nextRetryAt = null;
        this.lastError = null;
    }

    public void markFailedOrRetry(String error) {
        this.retryCount += 1;
        this.lastError = error != null && error.length() > 490 ? error.substring(0, 490) : error;
        if (this.retryCount >= MAX_RETRIES) {
            this.status = "DEAD_LETTER";
            this.nextRetryAt = null;
        } else {
            this.status = "RETRYING";
            long backoffMinutes = (long) Math.pow(3, this.retryCount); // 3m, 9m
            this.nextRetryAt = Instant.now().plus(backoffMinutes, ChronoUnit.MINUTES);
        }
    }

    public void markFailed(String error) {
        markFailedOrRetry(error);
    }

    public int getRetryCount() {
        return retryCount;
    }

    public Instant getNextRetryAt() {
        return nextRetryAt;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public String getLastError() {
        return lastError;
    }

    public Instant getSentAt() {
        return sentAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
