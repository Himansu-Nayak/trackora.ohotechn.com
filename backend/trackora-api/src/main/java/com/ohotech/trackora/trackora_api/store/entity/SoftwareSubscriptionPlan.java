package com.ohotech.trackora.trackora_api.store.entity;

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
@Table(name = "software_subscription_plans")
public class SoftwareSubscriptionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "variant_id")
    private UUID variantId;

    @Column(name = "code", nullable = false, unique = true, length = 64)
    private String code;

    @Column(name = "name", nullable = false, length = 160)
    private String name;

    @Column(name = "billing_model", nullable = false, length = 32)
    private String billingModel = "PREPAID_TERM";

    @Column(name = "duration_days", nullable = false)
    private int durationDays;

    @Column(name = "start_policy", nullable = false, length = 32)
    private String startPolicy = "FROM_PURCHASE";

    @Column(name = "base_price_paise", nullable = false)
    private long basePricePaise;

    @Column(name = "gst_rate_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal gstRatePct = new BigDecimal("18.00");

    @Column(name = "currency", nullable = false, length = 10)
    private String currency = "INR";

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected SoftwareSubscriptionPlan() {
    }

    public SoftwareSubscriptionPlan(
            UUID productId,
            UUID variantId,
            String code,
            String name,
            String billingModel,
            int durationDays,
            String startPolicy,
            long basePricePaise,
            BigDecimal gstRatePct
    ) {
        this.productId = productId;
        this.variantId = variantId;
        this.code = code;
        this.name = name;
        this.billingModel = billingModel != null ? billingModel : "PREPAID_TERM";
        this.durationDays = durationDays;
        this.startPolicy = startPolicy != null ? startPolicy : "FROM_PURCHASE";
        this.basePricePaise = basePricePaise;
        this.gstRatePct = gstRatePct != null ? gstRatePct : new BigDecimal("18.00");
        this.currency = "INR";
        this.active = true;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getProductId() { return productId; }
    public UUID getVariantId() { return variantId; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getBillingModel() { return billingModel; }
    public int getDurationDays() { return durationDays; }
    public String getStartPolicy() { return startPolicy; }
    public long getBasePricePaise() { return basePricePaise; }
    public BigDecimal getGstRatePct() { return gstRatePct; }
    public String getCurrency() { return currency; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
}
