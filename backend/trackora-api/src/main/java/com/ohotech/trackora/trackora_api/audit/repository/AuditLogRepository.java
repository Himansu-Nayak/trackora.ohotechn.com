package com.ohotech.trackora.trackora_api.audit.repository;

import com.ohotech.trackora.trackora_api.audit.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    List<AuditLog> findTop100ByOrderByCreatedAtDesc();
    List<AuditLog> findTop100ByOrganisationIdOrderByCreatedAtDesc(UUID organisationId);
}
