package com.ohotech.trackora.trackora_api.notifications.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notification_preferences")
public class NotificationPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(name = "email_enabled", nullable = false)
    private boolean emailEnabled = true;

    @Column(name = "in_app_enabled", nullable = false)
    private boolean inAppEnabled = true;

    @Column(name = "lead_alerts", nullable = false)
    private boolean leadAlerts = true;

    @Column(name = "billing_alerts", nullable = false)
    private boolean billingAlerts = true;

    @Column(name = "support_alerts", nullable = false)
    private boolean supportAlerts = true;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected NotificationPreference() {
    }

    public NotificationPreference(UUID userId) {
        this.userId = userId;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public boolean isEmailEnabled() { return emailEnabled; }
    public void setEmailEnabled(boolean emailEnabled) { this.emailEnabled = emailEnabled; this.updatedAt = Instant.now(); }
    public boolean isInAppEnabled() { return inAppEnabled; }
    public void setInAppEnabled(boolean inAppEnabled) { this.inAppEnabled = inAppEnabled; this.updatedAt = Instant.now(); }
    public boolean isLeadAlerts() { return leadAlerts; }
    public void setLeadAlerts(boolean leadAlerts) { this.leadAlerts = leadAlerts; this.updatedAt = Instant.now(); }
    public boolean isBillingAlerts() { return billingAlerts; }
    public void setBillingAlerts(boolean billingAlerts) { this.billingAlerts = billingAlerts; this.updatedAt = Instant.now(); }
    public boolean isSupportAlerts() { return supportAlerts; }
    public void setSupportAlerts(boolean supportAlerts) { this.supportAlerts = supportAlerts; this.updatedAt = Instant.now(); }
}
