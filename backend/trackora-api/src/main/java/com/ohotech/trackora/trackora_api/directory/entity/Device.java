package com.ohotech.trackora.trackora_api.directory.entity;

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
@Table(name = "devices")
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "organisation_id", nullable = false, updatable = false)
    private UUID organisationId;

    @Column(name = "employee_id")
    private UUID employeeId;

    @Column(name = "device_name", nullable = false, length = 120)
    private String deviceName;

    @Column(name = "os_name", nullable = false, length = 80)
    private String osName;

    @Column(name = "agent_version", nullable = false, length = 40)
    private String agentVersion;

    @Column(name = "security_status", nullable = false, length = 32)
    private String securityStatus = "HEALTHY";

    @Column(name = "last_seen_at", nullable = false)
    private Instant lastSeenAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Device() {
    }

    public Device(
            UUID organisationId,
            UUID employeeId,
            String deviceName,
            String osName,
            String agentVersion
    ) {
        this.organisationId = organisationId;
        this.employeeId = employeeId;
        this.deviceName = deviceName;
        this.osName = osName;
        this.agentVersion = agentVersion;
        this.securityStatus = "HEALTHY";
        this.lastSeenAt = Instant.now();
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.lastSeenAt == null) {
            this.lastSeenAt = now;
        }
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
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

    public String getDeviceName() {
        return deviceName;
    }

    public String getOsName() {
        return osName;
    }

    public String getAgentVersion() {
        return agentVersion;
    }

    public String getSecurityStatus() {
        return securityStatus;
    }

    public void setSecurityStatus(String securityStatus) {
        this.securityStatus = securityStatus;
    }

    public Instant getLastSeenAt() {
        return lastSeenAt;
    }
}
