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
@Table(name = "billing_notifications_sent")
public class BillingNotificationSent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "organisation_id", nullable = false)
    private UUID organisationId;

    @Column(name = "subscription_id")
    private UUID subscriptionId;

    @Column(name = "notification_key", nullable = false, unique = true, length = 160)
    private String notificationKey;

    @Column(name = "notification_type", nullable = false, length = 64)
    private String notificationType;

    @Column(name = "sent_at", nullable = false, updatable = false)
    private Instant sentAt;

    protected BillingNotificationSent() {
    }

    public BillingNotificationSent(
            UUID organisationId,
            UUID subscriptionId,
            String notificationKey,
            String notificationType
    ) {
        this.organisationId = organisationId;
        this.subscriptionId = subscriptionId;
        this.notificationKey = notificationKey;
        this.notificationType = notificationType;
        this.sentAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganisationId() {
        return organisationId;
    }

    public UUID getSubscriptionId() {
        return subscriptionId;
    }

    public String getNotificationKey() {
        return notificationKey;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public Instant getSentAt() {
        return sentAt;
    }
}
