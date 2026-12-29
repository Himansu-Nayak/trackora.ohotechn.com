package com.ohotech.trackora.trackora_api.modules.repository;

import com.ohotech.trackora.trackora_api.modules.entity.AnalyticsSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AnalyticsSnapshotRepository extends JpaRepository<AnalyticsSnapshot, UUID> {
    List<AnalyticsSnapshot> findAllByOrganisationIdOrderByCreatedAtDesc(UUID organisationId);
}
