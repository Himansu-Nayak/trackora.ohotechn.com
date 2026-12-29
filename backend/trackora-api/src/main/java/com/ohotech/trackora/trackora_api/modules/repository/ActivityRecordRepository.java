package com.ohotech.trackora.trackora_api.modules.repository;

import com.ohotech.trackora.trackora_api.modules.entity.ActivityRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ActivityRecordRepository extends JpaRepository<ActivityRecord, UUID> {
    List<ActivityRecord> findAllByOrganisationIdOrderByRecordedAtDesc(UUID organisationId);
    long countByOrganisationId(UUID organisationId);
}
