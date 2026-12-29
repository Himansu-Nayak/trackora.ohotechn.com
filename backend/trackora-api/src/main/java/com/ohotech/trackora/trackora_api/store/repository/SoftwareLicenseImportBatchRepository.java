package com.ohotech.trackora.trackora_api.store.repository;

import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseImportBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SoftwareLicenseImportBatchRepository extends JpaRepository<SoftwareLicenseImportBatch, UUID> {
    List<SoftwareLicenseImportBatch> findAllByOrderByCreatedAtDesc();
}
