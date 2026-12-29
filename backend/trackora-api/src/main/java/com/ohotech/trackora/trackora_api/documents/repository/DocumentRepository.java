package com.ohotech.trackora.trackora_api.documents.repository;

import com.ohotech.trackora.trackora_api.documents.entity.DocumentRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DocumentRepository extends JpaRepository<DocumentRecord, UUID> {
    List<DocumentRecord> findAllByOrganisationIdOrderByCreatedAtDesc(UUID organisationId);
    Optional<DocumentRecord> findByIdAndOrganisationId(UUID id, UUID organisationId);
}
