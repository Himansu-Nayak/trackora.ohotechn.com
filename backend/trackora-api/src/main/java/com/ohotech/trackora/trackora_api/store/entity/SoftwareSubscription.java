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
@Table(name = "software_subscriptions")
public class SoftwareSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "organisation_id", nullable = false)
    private UUID organisationId;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "variant_id")
    private UUID variantId;

    @Column(name = "plan_id", nullable = false)
    private UUID planId;

    @Column(name = "assignment_id")
    private UUID assignmentId;

    @Column(name = "order_id")
    private UUID orderId;

    @Column(name = "status", nullable = false, length = 24)
    private String status = "PENDING";

    @Column(name = "starts_at")
    private Instant startsAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected SoftwareSubscription() {
    }

    public SoftwareSubscription(
            UUID organisationId,
            UUID productId,
            UUID variantId,
            UUID planId,
            UUID assignmentId,
            UUID orderId,
            String status,
            Instant startsAt,
            Instant expiresAt
    ) {
        this.organisationId = organisationId;
        this.productId = productId;
        this.variantId = variantId;
        this.planId = planId;
        this.assignmentId = assignmentId;
        this.orderId = orderId;
        this.status = status;
        this.startsAt = startsAt;
        this.expiresAt = expiresAt;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public void extendExpiry(Instant newExpiresAt) {
        this.expiresAt = newExpiresAt;
        this.status = "ACTIVE";
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getOrganisationId() { return organisationId; }
    public UUID getProductId() { return productId; }
    public UUID getVariantId() { return variantId; }
    public UUID getPlanId() { return planId; }
    public UUID getAssignmentId() { return assignmentId; }
    public UUID getOrderId() { return orderId; }
    public String getStatus() { return status; }
    public Instant getStartsAt() { return startsAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
