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
@Table(name = "software_product_variants")
public class SoftwareProductVariant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "code", nullable = false, length = 64)
    private String code;

    @Column(name = "name", nullable = false, length = 160)
    private String name;

    @Column(name = "version", length = 64)
    private String version;

    @Column(name = "edition", length = 80)
    private String edition;

    @Column(name = "operating_system", length = 80)
    private String operatingSystem;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected SoftwareProductVariant() {
    }

    public SoftwareProductVariant(
            UUID productId,
            String code,
            String name,
            String version,
            String edition,
            String operatingSystem
    ) {
        this.productId = productId;
        this.code = code;
        this.name = name;
        this.version = version;
        this.edition = edition;
        this.operatingSystem = operatingSystem;
        this.active = true;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getProductId() { return productId; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getVersion() { return version; }
    public String getEdition() { return edition; }
    public String getOperatingSystem() { return operatingSystem; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
}
