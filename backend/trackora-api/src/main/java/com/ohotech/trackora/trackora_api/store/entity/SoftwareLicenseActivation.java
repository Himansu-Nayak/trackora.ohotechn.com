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
@Table(name = "software_license_activations")
public class SoftwareLicenseActivation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "assignment_id", nullable = false)
    private UUID assignmentId;

    @Column(name = "provider_name", nullable = false, length = 80)
    private String providerName;

    @Column(name = "activation_status", nullable = false, length = 32)
    private String activationStatus = "UNSUPPORTED";

    @Column(name = "vendor_reference", length = 200)
    private String vendorReference;

    @Column(name = "last_checked_at", nullable = false)
    private Instant lastCheckedAt = Instant.now();

    @Column(name = "message")
    private String message;

    protected SoftwareLicenseActivation() {
    }

    public SoftwareLicenseActivation(
            UUID assignmentId,
            String providerName,
            String activationStatus,
            String vendorReference,
            String message
    ) {
        this.assignmentId = assignmentId;
        this.providerName = providerName;
        this.activationStatus = activationStatus;
        this.vendorReference = vendorReference;
        this.message = message;
        this.lastCheckedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getAssignmentId() { return assignmentId; }
    public String getProviderName() { return providerName; }
    public String getActivationStatus() { return activationStatus; }
    public String getVendorReference() { return vendorReference; }
    public Instant getLastCheckedAt() { return lastCheckedAt; }
    public String getMessage() { return message; }
}
