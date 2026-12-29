package com.ohotech.trackora.trackora_api.modules.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "analytics_snapshots")
public class AnalyticsSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "organisation_id", nullable = false, updatable = false)
    private UUID organisationId;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "period_label", nullable = false, length = 40)
    private String periodLabel;

    @Column(name = "productivity_index", nullable = false, precision = 5, scale = 2)
    private BigDecimal productivityIndex;

    @Column(name = "online_integrity_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal onlineIntegrityPct;

    @Column(name = "unethical_activity_ratio", nullable = false, precision = 5, scale = 2)
    private BigDecimal unethicalActivityRatio;

    @Column(name = "data_leakage_risk", nullable = false, length = 24)
    private String dataLeakageRisk;

    @Column(name = "summary", nullable = false, length = 600)
    private String summary;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected AnalyticsSnapshot() {
    }

    @PrePersist
    void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganisationId() {
        return organisationId;
    }

    public UUID getDepartmentId() {
        return departmentId;
    }

    public String getPeriodLabel() {
        return periodLabel;
    }

    public BigDecimal getProductivityIndex() {
        return productivityIndex;
    }

    public BigDecimal getOnlineIntegrityPct() {
        return onlineIntegrityPct;
    }

    public BigDecimal getUnethicalActivityRatio() {
        return unethicalActivityRatio;
    }

    public String getDataLeakageRisk() {
        return dataLeakageRisk;
    }

    public String getSummary() {
        return summary;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
