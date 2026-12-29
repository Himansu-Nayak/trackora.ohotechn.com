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
@Table(name = "software_license_keys")
public class SoftwareLicenseKey {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "variant_id")
    private UUID variantId;

    @Column(name = "plan_id")
    private UUID planId;

    @Column(name = "import_batch_id")
    private UUID importBatchId;

    @Column(name = "encrypted_key", nullable = false)
    private String encryptedKey;

    @Column(name = "key_version", nullable = false)
    private int keyVersion = 1;

    @Column(name = "hmac_fingerprint", nullable = false, unique = true, length = 128)
    private String hmacFingerprint;

    @Column(name = "masked_key", nullable = false, length = 64)
    private String maskedKey;

    @Column(name = "last4", length = 8)
    private String last4;

    @Column(name = "status", nullable = false, length = 24)
    private String status = "AVAILABLE";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected SoftwareLicenseKey() {
    }

    public SoftwareLicenseKey(
            UUID productId,
            UUID variantId,
            UUID planId,
            UUID importBatchId,
            String encryptedKey,
            int keyVersion,
            String hmacFingerprint,
            String maskedKey,
            String last4,
            String status
    ) {
        this.productId = productId;
        this.variantId = variantId;
        this.planId = planId;
        this.importBatchId = importBatchId;
        this.encryptedKey = encryptedKey;
        this.keyVersion = keyVersion;
        this.hmacFingerprint = hmacFingerprint;
        this.maskedKey = maskedKey;
        this.last4 = last4;
        this.status = status != null ? status : "AVAILABLE";
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getProductId() { return productId; }
    public UUID getVariantId() { return variantId; }
    public UUID getPlanId() { return planId; }
    public UUID getImportBatchId() { return importBatchId; }
    public String getEncryptedKey() { return encryptedKey; }
    public int getKeyVersion() { return keyVersion; }
    public String getHmacFingerprint() { return hmacFingerprint; }
    public String getMaskedKey() { return maskedKey; }
    public String getLast4() { return last4; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
