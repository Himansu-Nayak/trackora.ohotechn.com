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
@Table(name = "software_installers")
public class SoftwareInstaller {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "variant_id")
    private UUID variantId;

    @Column(name = "version", nullable = false, length = 64)
    private String version;

    @Column(name = "filename", nullable = false, length = 255)
    private String filename;

    @Column(name = "file_size_bytes", nullable = false)
    private long fileSizeBytes;

    @Column(name = "mime_type", nullable = false, length = 120)
    private String mimeType;

    @Column(name = "sha256_checksum", nullable = false, length = 64)
    private String sha256Checksum;

    @Column(name = "signature_status", nullable = false, length = 32)
    private String signatureStatus = "UNVERIFIED";

    @Column(name = "malware_scan_status", nullable = false, length = 32)
    private String malwareScanStatus = "SCAN_PENDING";

    @Column(name = "approval_status", nullable = false, length = 32)
    private String approvalStatus = "UPLOADED";

    @Column(name = "storage_reference", nullable = false, length = 500)
    private String storageReference;

    @Column(name = "publisher_identity", length = 200)
    private String publisherIdentity;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "scan_provider", length = 80)
    private String scanProvider;

    @Column(name = "certificate_info")
    private String certificateInfo;

    @Column(name = "scanned_at")
    private Instant scannedAt;

    @Column(name = "filename_aliases", nullable = false)
    private String filenameAliases = "[]";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected SoftwareInstaller() {
    }

    public SoftwareInstaller(
            UUID productId,
            UUID variantId,
            String version,
            String filename,
            long fileSizeBytes,
            String mimeType,
            String sha256Checksum,
            String storageReference,
            String publisherIdentity
    ) {
        this.productId = productId;
        this.variantId = variantId;
        this.version = version;
        this.filename = filename;
        this.fileSizeBytes = fileSizeBytes;
        this.mimeType = mimeType;
        this.sha256Checksum = sha256Checksum;
        this.storageReference = storageReference;
        this.publisherIdentity = publisherIdentity;
        this.approvalStatus = "UPLOADED";
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void recordScanOutcome(String scanProvider, String malwareScanStatus, String signatureStatus, String certificateInfo) {
        this.scanProvider = scanProvider;
        this.malwareScanStatus = malwareScanStatus;
        this.signatureStatus = signatureStatus;
        this.certificateInfo = certificateInfo;
        this.scannedAt = Instant.now();
        if ("INFECTED".equalsIgnoreCase(malwareScanStatus) || "SCAN_FAILED".equalsIgnoreCase(malwareScanStatus)) {
            this.approvalStatus = "QUARANTINED";
        } else if ("NotSigned".equalsIgnoreCase(signatureStatus) || "UNSIGNED".equalsIgnoreCase(signatureStatus)) {
            this.approvalStatus = "MANUAL_REVIEW";
        }
        this.updatedAt = Instant.now();
    }

    public void addFilenameAlias(String aliasFilename) {
        if (aliasFilename == null || aliasFilename.isBlank()) {
            return;
        }
        String clean = aliasFilename.trim();
        if (this.filenameAliases == null || this.filenameAliases.isBlank() || "[]".equals(this.filenameAliases)) {
            this.filenameAliases = "[\"" + clean.replace("\"", "") + "\"]";
        } else if (!this.filenameAliases.contains("\"" + clean + "\"")) {
            String trimmed = this.filenameAliases.trim();
            if (trimmed.endsWith("]")) {
                this.filenameAliases = trimmed.substring(0, trimmed.length() - 1) + ",\"" + clean.replace("\"", "") + "\"]";
            }
        }
        this.updatedAt = Instant.now();
    }

    public void markApprovedAndPublished(UUID adminId, String signatureStatus, String malwareScanStatus) {
        this.signatureStatus = signatureStatus != null ? signatureStatus : "VERIFIED";
        this.malwareScanStatus = malwareScanStatus != null ? malwareScanStatus : "CLEAN";
        this.approvalStatus = "PUBLISHED";
        this.approvedBy = adminId;
        this.updatedAt = Instant.now();
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getProductId() { return productId; }
    public UUID getVariantId() { return variantId; }
    public String getVersion() { return version; }
    public String getFilename() { return filename; }
    public long getFileSizeBytes() { return fileSizeBytes; }
    public String getMimeType() { return mimeType; }
    public String getSha256Checksum() { return sha256Checksum; }
    public String getSignatureStatus() { return signatureStatus; }
    public String getMalwareScanStatus() { return malwareScanStatus; }
    public String getApprovalStatus() { return approvalStatus; }
    public String getStorageReference() { return storageReference; }
    public String getPublisherIdentity() { return publisherIdentity; }
    public UUID getApprovedBy() { return approvedBy; }
    public String getScanProvider() { return scanProvider; }
    public String getCertificateInfo() { return certificateInfo; }
    public Instant getScannedAt() { return scannedAt; }
    public String getFilenameAliases() { return filenameAliases; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
