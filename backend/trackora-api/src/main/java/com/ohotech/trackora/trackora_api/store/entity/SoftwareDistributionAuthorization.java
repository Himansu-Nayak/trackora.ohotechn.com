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
@Table(name = "software_distribution_authorizations")
public class SoftwareDistributionAuthorization {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "vendor_name", nullable = false, length = 200)
    private String vendorName;

    @Column(name = "distributor_name", nullable = false, length = 200)
    private String distributorName;

    @Column(name = "document_reference", length = 200)
    private String documentReference;

    @Column(name = "permitted_products")
    private String permittedProducts;

    @Column(name = "permitted_channels", length = 200)
    private String permittedChannels;

    @Column(name = "territory", length = 120)
    private String territory;

    @Column(name = "status", nullable = false, length = 32)
    private String status = "PENDING_REVIEW";

    @Column(name = "valid_from")
    private Instant validFrom;

    @Column(name = "valid_until")
    private Instant validUntil;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(name = "notes")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected SoftwareDistributionAuthorization() {
    }

    public SoftwareDistributionAuthorization(
            String vendorName,
            String distributorName,
            String documentReference,
            String permittedProducts,
            String territory
    ) {
        this.vendorName = vendorName;
        this.distributorName = distributorName;
        this.documentReference = documentReference;
        this.permittedProducts = permittedProducts;
        this.territory = territory;
        this.status = "PENDING_REVIEW";
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public boolean isCurrentlyApproved(Instant now) {
        if (!"APPROVED".equals(status)) return false;
        if (validFrom != null && now.isBefore(validFrom)) return false;
        return validUntil == null || !now.isAfter(validUntil);
    }

    public void approve(UUID adminUserId, Instant validFrom, Instant validUntil, String notes) {
        this.status = "APPROVED";
        this.approvedBy = adminUserId;
        this.approvedAt = Instant.now();
        this.validFrom = validFrom;
        this.validUntil = validUntil;
        this.notes = notes;
        this.updatedAt = Instant.now();
    }

    public void reject(String notes) {
        this.status = "REJECTED";
        this.notes = notes;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getVendorName() { return vendorName; }
    public String getDistributorName() { return distributorName; }
    public String getDocumentReference() { return documentReference; }
    public String getPermittedProducts() { return permittedProducts; }
    public String getPermittedChannels() { return permittedChannels; }
    public String getTerritory() { return territory; }
    public String getStatus() { return status; }
    public Instant getValidFrom() { return validFrom; }
    public Instant getValidUntil() { return validUntil; }
    public UUID getApprovedBy() { return approvedBy; }
    public Instant getApprovedAt() { return approvedAt; }
    public String getNotes() { return notes; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
