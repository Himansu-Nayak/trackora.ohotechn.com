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
@Table(name = "software_license_assignments")
public class SoftwareLicenseAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Column(name = "order_item_id", nullable = false, unique = true)
    private UUID orderItemId;

    @Column(name = "organisation_id", nullable = false)
    private UUID organisationId;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "variant_id")
    private UUID variantId;

    @Column(name = "license_key_id", nullable = false, unique = true)
    private UUID licenseKeyId;

    @Column(name = "assigned_at", nullable = false, updatable = false)
    private Instant assignedAt = Instant.now();

    @Column(name = "revoked_at")
    private Instant revokedAt;

    protected SoftwareLicenseAssignment() {
    }

    public SoftwareLicenseAssignment(
            UUID orderId,
            UUID orderItemId,
            UUID organisationId,
            UUID productId,
            UUID variantId,
            UUID licenseKeyId
    ) {
        this.orderId = orderId;
        this.orderItemId = orderItemId;
        this.organisationId = organisationId;
        this.productId = productId;
        this.variantId = variantId;
        this.licenseKeyId = licenseKeyId;
        this.assignedAt = Instant.now();
    }

    public void markRevoked() {
        this.revokedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getOrderId() { return orderId; }
    public UUID getOrderItemId() { return orderItemId; }
    public UUID getOrganisationId() { return organisationId; }
    public UUID getProductId() { return productId; }
    public UUID getVariantId() { return variantId; }
    public UUID getLicenseKeyId() { return licenseKeyId; }
    public Instant getAssignedAt() { return assignedAt; }
    public Instant getRevokedAt() { return revokedAt; }
}
