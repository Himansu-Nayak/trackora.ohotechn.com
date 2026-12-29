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
@Table(name = "subscription_plans")
public class SubscriptionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 40)
    private String code;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "base_price_inr", nullable = false, precision = 12, scale = 2)
    private BigDecimal basePriceInr;

    @Column(name = "base_price_paise")
    private Long basePricePaise;

    @Column(name = "gst_rate_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal gstRatePct;

    @Column(name = "paid_years", nullable = false)
    private int paidYears;

    @Column(name = "bonus_years", nullable = false)
    private int bonusYears;

    @Column(name = "total_validity_years", nullable = false)
    private int totalValidityYears;

    @Column(name = "duration_days")
    private Integer durationDays;

    @Column(name = "trial_days", nullable = false)
    private int trialDays = 10;

    @Column(name = "description")
    private String description;

    @Column(name = "antivirus_included", nullable = false)
    private boolean antivirusIncluded;

    @Column(name = "max_users", nullable = false)
    private int maxUsers;

    @Column(name = "max_devices", nullable = false)
    private int maxDevices;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected SubscriptionPlan() {
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getBasePriceInr() {
        return basePriceInr;
    }

    public BigDecimal getGstRatePct() {
        return gstRatePct;
    }

    public int getPaidYears() {
        return paidYears;
    }

    public int getBonusYears() {
        return bonusYears;
    }

    public int getTotalValidityYears() {
        return totalValidityYears;
    }

    public boolean isAntivirusIncluded() {
        return antivirusIncluded;
    }

    public int getMaxUsers() {
        return maxUsers;
    }

    public long getEffectiveBasePricePaise() {
        if (basePricePaise != null) {
            return basePricePaise;
        }
        return basePriceInr != null ? basePriceInr.movePointRight(2).longValue() : 0L;
    }

    public int getEffectiveDurationDays() {
        if (durationDays != null && durationDays > 0) {
            return durationDays;
        }
        return totalValidityYears * 365;
    }

    public int getTrialDays() {
        return trialDays;
    }

    public String getDescription() {
        return description;
    }

    public int getMaxDevices() {
        return maxDevices;
    }

    public boolean isActive() {
        return active;
    }

    public void setMaxUsers(int maxUsers) {
        this.maxUsers = maxUsers;
    }

    public void setMaxDevices(int maxDevices) {
        this.maxDevices = maxDevices;
    }

    public void setGstRatePct(BigDecimal gstRatePct) {
        this.gstRatePct = gstRatePct;
    }

    public void setTrialDays(int trialDays) {
        this.trialDays = trialDays;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
