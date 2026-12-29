package com.ohotech.trackora.trackora_api.billing.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment_records")
public class PaymentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "invoice_id", nullable = false)
    private UUID invoiceId;

    @Column(name = "organisation_id", nullable = false)
    private UUID organisationId;

    @Column(name = "amount_inr", nullable = false, precision = 12, scale = 2)
    private BigDecimal amountInr;

    @Column(name = "amount_paise")
    private Long amountPaise;

    @Column(name = "currency", nullable = false, length = 10)
    private String currency = "INR";

    @Column(name = "gateway_name", length = 40)
    private String gatewayName;

    @Column(name = "gateway_order_id", length = 120)
    private String gatewayOrderId;

    @Column(name = "gateway_payment_id", length = 120)
    private String gatewayPaymentId;

    @Column(name = "idempotency_key", length = 120, unique = true)
    private String idempotencyKey;

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "refunded_paise", nullable = false)
    private long refundedPaise = 0L;

    @Column(name = "payment_mode", nullable = false, length = 32)
    private String paymentMode;

    @Column(name = "payment_state", nullable = false, length = 24)
    private String paymentState;

    @Column(name = "transaction_reference", length = 120)
    private String transactionReference;

    @Column(name = "recorded_by")
    private UUID recordedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected PaymentRecord() {
    }

    public PaymentRecord(
            UUID invoiceId,
            UUID organisationId,
            BigDecimal amountInr,
            String paymentMode,
            String paymentState,
            String transactionReference,
            UUID recordedBy
    ) {
        this.invoiceId = invoiceId;
        this.organisationId = organisationId;
        this.amountInr = amountInr;
        this.paymentMode = paymentMode;
        this.paymentState = paymentState;
        this.transactionReference = transactionReference;
        this.recordedBy = recordedBy;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getInvoiceId() {
        return invoiceId;
    }

    public UUID getOrganisationId() {
        return organisationId;
    }

    public BigDecimal getAmountInr() {
        return amountInr;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public String getPaymentState() {
        return paymentState;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Long getAmountPaise() {
        return amountPaise;
    }

    public void setAmountPaise(Long amountPaise) {
        this.amountPaise = amountPaise;
    }

    public String getCurrency() {
        return currency;
    }

    public String getGatewayName() {
        return gatewayName;
    }

    public void setGatewayName(String gatewayName) {
        this.gatewayName = gatewayName;
    }

    public String getGatewayOrderId() {
        return gatewayOrderId;
    }

    public void setGatewayOrderId(String gatewayOrderId) {
        this.gatewayOrderId = gatewayOrderId;
    }

    public String getGatewayPaymentId() {
        return gatewayPaymentId;
    }

    public void setGatewayPaymentId(String gatewayPaymentId) {
        this.gatewayPaymentId = gatewayPaymentId;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public long getRefundedPaise() {
        return refundedPaise;
    }

    public void markRefunded(long refundedPaise, boolean partial) {
        this.refundedPaise = refundedPaise;
        this.paymentState = partial ? "PARTIALLY_REFUNDED" : "REFUNDED";
    }

    public void setPaymentState(String paymentState) {
        this.paymentState = paymentState;
    }
}
