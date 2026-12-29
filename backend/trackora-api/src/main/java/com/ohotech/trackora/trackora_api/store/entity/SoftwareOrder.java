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
@Table(name = "software_orders")
public class SoftwareOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "order_number", nullable = false, unique = true, length = 48)
    private String orderNumber;

    @Column(name = "organisation_id", nullable = false)
    private UUID organisationId;

    @Column(name = "buyer_user_id", nullable = false)
    private UUID buyerUserId;

    @Column(name = "invoice_id")
    private UUID invoiceId;

    @Column(name = "gateway_order_id", unique = true, length = 120)
    private String gatewayOrderId;

    @Column(name = "gateway_payment_id", length = 120)
    private String gatewayPaymentId;

    @Column(name = "subtotal_paise", nullable = false)
    private long subtotalPaise;

    @Column(name = "gst_paise", nullable = false)
    private long gstPaise;

    @Column(name = "total_paise", nullable = false)
    private long totalPaise;

    @Column(name = "currency", nullable = false, length = 10)
    private String currency = "INR";

    @Column(name = "status", nullable = false, length = 32)
    private String status = "CREATED";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected SoftwareOrder() {
    }

    public SoftwareOrder(
            String orderNumber,
            UUID organisationId,
            UUID buyerUserId,
            UUID invoiceId,
            String gatewayOrderId,
            long subtotalPaise,
            long gstPaise,
            long totalPaise
    ) {
        this.orderNumber = orderNumber;
        this.organisationId = organisationId;
        this.buyerUserId = buyerUserId;
        this.invoiceId = invoiceId;
        this.gatewayOrderId = gatewayOrderId;
        this.subtotalPaise = subtotalPaise;
        this.gstPaise = gstPaise;
        this.totalPaise = totalPaise;
        this.currency = "INR";
        this.status = "CREATED";
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public void setGatewayPaymentId(String gatewayPaymentId) {
        this.gatewayPaymentId = gatewayPaymentId;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getOrderNumber() { return orderNumber; }
    public UUID getOrganisationId() { return organisationId; }
    public UUID getBuyerUserId() { return buyerUserId; }
    public UUID getInvoiceId() { return invoiceId; }
    public String getGatewayOrderId() { return gatewayOrderId; }
    public String getGatewayPaymentId() { return gatewayPaymentId; }
    public long getSubtotalPaise() { return subtotalPaise; }
    public long getGstPaise() { return gstPaise; }
    public long getTotalPaise() { return totalPaise; }
    public String getCurrency() { return currency; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
