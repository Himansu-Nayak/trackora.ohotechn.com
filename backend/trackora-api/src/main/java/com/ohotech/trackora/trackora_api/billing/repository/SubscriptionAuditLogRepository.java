package com.ohotech.trackora.trackora_api.billing.repository;

import com.ohotech.trackora.trackora_api.billing.entity.SubscriptionAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SubscriptionAuditLogRepository extends JpaRepository<SubscriptionAuditLog, UUID> {
    List<SubscriptionAuditLog> findAllByOrganisationIdOrderByCreatedAtDesc(UUID organisationId);
}
