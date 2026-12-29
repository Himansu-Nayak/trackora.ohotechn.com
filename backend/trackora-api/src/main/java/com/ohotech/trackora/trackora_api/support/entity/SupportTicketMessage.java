package com.ohotech.trackora.trackora_api.support.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "support_ticket_messages")
public class SupportTicketMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "ticket_id", nullable = false)
    private UUID ticketId;

    @Column(name = "author_user_id", nullable = false)
    private UUID authorUserId;

    @Column(name = "author_email", nullable = false, length = 255)
    private String authorEmail;

    @Column(name = "is_internal", nullable = false)
    private boolean internal = false;

    @Column(name = "message", nullable = false, length = 2000)
    private String message;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected SupportTicketMessage() {
    }

    public SupportTicketMessage(
            UUID ticketId,
            UUID authorUserId,
            String authorEmail,
            boolean internal,
            String message
    ) {
        this.ticketId = ticketId;
        this.authorUserId = authorUserId;
        this.authorEmail = authorEmail;
        this.internal = internal;
        this.message = message;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getTicketId() {
        return ticketId;
    }

    public UUID getAuthorUserId() {
        return authorUserId;
    }

    public String getAuthorEmail() {
        return authorEmail;
    }

    public boolean isInternal() {
        return internal;
    }

    public String getMessage() {
        return message;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
