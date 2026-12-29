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
@Table(name = "software_license_import_batches")
public class SoftwareLicenseImportBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "filename", nullable = false, length = 255)
    private String filename;

    @Column(name = "uploaded_by", nullable = false)
    private UUID uploadedBy;

    @Column(name = "dry_run", nullable = false)
    private boolean dryRun = true;

    @Column(name = "total_rows", nullable = false)
    private int totalRows;

    @Column(name = "imported_count", nullable = false)
    private int importedCount;

    @Column(name = "duplicate_count", nullable = false)
    private int duplicateCount;

    @Column(name = "quarantined_count", nullable = false)
    private int quarantinedCount;

    @Column(name = "invalid_count", nullable = false)
    private int invalidCount;

    @Column(name = "status", nullable = false, length = 32)
    private String status = "PREVIEWED";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected SoftwareLicenseImportBatch() {
    }

    public SoftwareLicenseImportBatch(
            String filename,
            UUID uploadedBy,
            boolean dryRun,
            int totalRows,
            int importedCount,
            int duplicateCount,
            int quarantinedCount,
            int invalidCount,
            String status
    ) {
        this.filename = filename;
        this.uploadedBy = uploadedBy;
        this.dryRun = dryRun;
        this.totalRows = totalRows;
        this.importedCount = importedCount;
        this.duplicateCount = duplicateCount;
        this.quarantinedCount = quarantinedCount;
        this.invalidCount = invalidCount;
        this.status = status;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getFilename() { return filename; }
    public UUID getUploadedBy() { return uploadedBy; }
    public boolean isDryRun() { return dryRun; }
    public int getTotalRows() { return totalRows; }
    public int getImportedCount() { return importedCount; }
    public int getDuplicateCount() { return duplicateCount; }
    public int getQuarantinedCount() { return quarantinedCount; }
    public int getInvalidCount() { return invalidCount; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
