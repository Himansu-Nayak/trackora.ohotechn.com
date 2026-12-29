package com.ohotech.trackora.trackora_api.billing.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment_webhook_events")
public class PaymentWebhookEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "gateway_name", nullable = false, length = 40)
    private String gatewayName;

    @Column(name = "event_id", nullable = false, unique = true, length = 120)
    private String eventId;

    @Column(name = "invoice_number", length = 40)
    private String invoiceNumber;

    @Column(name = "event_status", nullable = false, length = 32)
    private String eventStatus;

    @Column(name = "signature_verified", nullable = false)
    private boolean signatureVerified;

    @Column(name = "received_at", nullable = false, updatable = false)
    private Instant receivedAt = Instant.now();

    protected PaymentWebhookEvent() {
    }

    public PaymentWebhookEvent(
            String gatewayName,
            String eventId,
            String invoiceNumber,
            String eventStatus,
            boolean signatureVerified
    ) {
        this.gatewayName = gatewayName;
        this.eventId = eventId;
        this.invoiceNumber = invoiceNumber;
        this.eventStatus = eventStatus;
        this.signatureVerified = signatureVerified;
        this.receivedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getEventId() {
        return eventId;
    }

    public boolean isSignatureVerified() {
        return signatureVerified;
    }
}
