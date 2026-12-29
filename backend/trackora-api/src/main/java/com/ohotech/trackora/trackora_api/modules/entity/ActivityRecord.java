package com.ohotech.trackora.trackora_api.modules.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "activity_records")
public class ActivityRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "organisation_id", nullable = false, updatable = false)
    private UUID organisationId;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "device_id")
    private UUID deviceId;

    @Column(name = "activity_type", nullable = false, length = 40)
    private String activityType;

    @Column(name = "category", nullable = false, length = 80)
    private String category;

    @Column(name = "summary", nullable = false, length = 500)
    private String summary;

    @Column(name = "active_minutes", nullable = false)
    private int activeMinutes;

    @Column(name = "ethical_score", nullable = false)
    private int ethicalScore;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ActivityRecord() {
    }

    public ActivityRecord(
            UUID organisationId,
            UUID employeeId,
            UUID deviceId,
            String activityType,
            String category,
            String summary,
            int activeMinutes,
            int ethicalScore
    ) {
        this.organisationId = organisationId;
        this.employeeId = employeeId;
        this.deviceId = deviceId;
        this.activityType = activityType;
        this.category = category;
        this.summary = summary;
        this.activeMinutes = activeMinutes;
        this.ethicalScore = ethicalScore;
        Instant now = Instant.now();
        this.recordedAt = now;
        this.createdAt = now;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (this.recordedAt == null) {
            this.recordedAt = now;
        }
        if (this.createdAt == null) {
            this.createdAt = now;
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganisationId() {
        return organisationId;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public UUID getDeviceId() {
        return deviceId;
    }

    public String getActivityType() {
        return activityType;
    }

    public String getCategory() {
        return category;
    }

    public String getSummary() {
        return summary;
    }

    public int getActiveMinutes() {
        return activeMinutes;
    }

    public int getEthicalScore() {
        return ethicalScore;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }
}
