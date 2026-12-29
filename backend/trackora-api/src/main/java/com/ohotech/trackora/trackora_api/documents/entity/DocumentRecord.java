package com.ohotech.trackora.trackora_api.documents.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "documents")
public class DocumentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "organisation_id", nullable = false, updatable = false)
    private UUID organisationId;

    @Column(name = "uploaded_by", nullable = false)
    private UUID uploadedBy;

    @Column(name = "category", nullable = false, length = 40)
    private String category = "GENERAL";

    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @Column(name = "storage_key", nullable = false, unique = true, length = 120)
    private String storageKey;

    @Column(name = "content_type", nullable = false, length = 120)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Column(name = "version_number", nullable = false)
    private int versionNumber = 1;

    @Column(name = "scan_status", nullable = false, length = 24)
    private String scanStatus = "PENDING_SCAN";

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected DocumentRecord() {
    }

    public DocumentRecord(
            UUID organisationId,
            UUID uploadedBy,
            String category,
            String originalFilename,
            String storageKey,
            String contentType,
            long sizeBytes
    ) {
        this.organisationId = organisationId;
        this.uploadedBy = uploadedBy;
        this.category = category;
        this.originalFilename = originalFilename;
        this.storageKey = storageKey;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.scanStatus = "PENDING_SCAN";
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getOrganisationId() { return organisationId; }
    public String getCategory() { return category; }
    public String getOriginalFilename() { return originalFilename; }
    public String getStorageKey() { return storageKey; }
    public String getContentType() { return contentType; }
    public long getSizeBytes() { return sizeBytes; }
    public int getVersionNumber() { return versionNumber; }
    public String getScanStatus() { return scanStatus; }
    public Instant getCreatedAt() { return createdAt; }
}
