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
@Table(name = "software_products")
public class SoftwareProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 64)
    private String code;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "product_family", length = 120)
    private String productFamily;

    @Column(name = "vendor_name", nullable = false, length = 200)
    private String vendorName;

    @Column(name = "operating_system", length = 80)
    private String operatingSystem;

    @Column(name = "license_type", length = 64)
    private String licenseType;

    @Column(name = "description")
    private String description;

    @Column(name = "install_guide")
    private String installGuide;

    @Column(name = "support_policy")
    private String supportPolicy;

    @Column(name = "authorization_id")
    private UUID authorizationId;

    @Column(name = "sales_status", nullable = false, length = 32)
    private String salesStatus = "DRAFT";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected SoftwareProduct() {
    }

    public SoftwareProduct(
            String code,
            String name,
            String productFamily,
            String vendorName,
            String operatingSystem,
            String licenseType,
            String description,
            String installGuide,
            String supportPolicy,
            UUID authorizationId
    ) {
        this.code = code;
        this.name = name;
        this.productFamily = productFamily;
        this.vendorName = vendorName;
        this.operatingSystem = operatingSystem;
        this.licenseType = licenseType;
        this.description = description;
        this.installGuide = installGuide;
        this.supportPolicy = supportPolicy;
        this.authorizationId = authorizationId;
        this.salesStatus = "DRAFT";
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void setSalesStatus(String salesStatus) {
        this.salesStatus = salesStatus;
        this.updatedAt = Instant.now();
    }

    public void setAuthorizationId(UUID authorizationId) {
        this.authorizationId = authorizationId;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getProductFamily() { return productFamily; }
    public String getVendorName() { return vendorName; }
    public String getOperatingSystem() { return operatingSystem; }
    public String getLicenseType() { return licenseType; }
    public String getDescription() { return description; }
    public String getInstallGuide() { return installGuide; }
    public String getSupportPolicy() { return supportPolicy; }
    public UUID getAuthorizationId() { return authorizationId; }
    public String getSalesStatus() { return salesStatus; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
