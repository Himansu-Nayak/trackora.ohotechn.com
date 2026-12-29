package com.ohotech.trackora.trackora_api.billing.repository;

import com.ohotech.trackora.trackora_api.billing.entity.TrialHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TrialHistoryRepository extends JpaRepository<TrialHistory, UUID> {
    Optional<TrialHistory> findByOrganisationId(UUID organisationId);
    boolean existsByOrganisationId(UUID organisationId);
    boolean existsByNormalizedEmailIgnoreCase(String normalizedEmail);
    boolean existsByNormalizedOrgNameIgnoreCase(String normalizedOrgName);
    List<TrialHistory> findAllByOrderByCreatedAtDesc();
}
