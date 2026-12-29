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
@Table(name = "security_incidents")
public class SecurityIncident {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "organisation_id", nullable = false, updatable = false)
    private UUID organisationId;

    @Column(name = "device_id")
    private UUID deviceId;

    @Column(name = "employee_id")
    private UUID employeeId;

    @Column(name = "severity", nullable = false, length = 24)
    private String severity;

    @Column(name = "category", nullable = false, length = 60)
    private String category;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", nullable = false, length = 1000)
    private String description;

    @Column(name = "status", nullable = false, length = 32)
    private String status = "OPEN";

    @Column(name = "detected_at", nullable = false)
    private Instant detectedAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected SecurityIncident() {
    }

    public SecurityIncident(
            UUID organisationId,
            UUID deviceId,
            UUID employeeId,
            String severity,
            String category,
            String title,
            String description
    ) {
        this.organisationId = organisationId;
        this.deviceId = deviceId;
        this.employeeId = employeeId;
        this.severity = severity;
        this.category = category;
        this.title = title;
        this.description = description;
        this.status = "OPEN";
        Instant now = Instant.now();
        this.detectedAt = now;
        this.createdAt = now;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (this.detectedAt == null) {
            this.detectedAt = now;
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

    public UUID getDeviceId() {
        return deviceId;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public String getSeverity() {
        return severity;
    }

    public String getCategory() {
        return category;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        if ("RESOLVED".equals(status) && this.resolvedAt == null) {
            this.resolvedAt = Instant.now();
        }
    }

    public Instant getDetectedAt() {
        return detectedAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }
}
