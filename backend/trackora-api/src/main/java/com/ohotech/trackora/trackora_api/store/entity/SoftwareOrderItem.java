package com.ohotech.trackora.trackora_api.store.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "software_order_items")
public class SoftwareOrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "variant_id")
    private UUID variantId;

    @Column(name = "plan_id", nullable = false)
    private UUID planId;

    @Column(name = "quantity", nullable = false)
    private int quantity = 1;

    @Column(name = "unit_price_paise", nullable = false)
    private long unitPricePaise;

    @Column(name = "gst_rate_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal gstRatePct;

    @Column(name = "total_paise", nullable = false)
    private long totalPaise;

    protected SoftwareOrderItem() {
    }

    public SoftwareOrderItem(
            UUID orderId,
            UUID productId,
            UUID variantId,
            UUID planId,
            int quantity,
            long unitPricePaise,
            BigDecimal gstRatePct,
            long totalPaise
    ) {
        this.orderId = orderId;
        this.productId = productId;
        this.variantId = variantId;
        this.planId = planId;
        this.quantity = quantity;
        this.unitPricePaise = unitPricePaise;
        this.gstRatePct = gstRatePct;
        this.totalPaise = totalPaise;
    }

    public UUID getId() { return id; }
    public UUID getOrderId() { return orderId; }
    public UUID getProductId() { return productId; }
    public UUID getVariantId() { return variantId; }
    public UUID getPlanId() { return planId; }
    public int getQuantity() { return quantity; }
    public long getUnitPricePaise() { return unitPricePaise; }
    public BigDecimal getGstRatePct() { return gstRatePct; }
    public long getTotalPaise() { return totalPaise; }
}
