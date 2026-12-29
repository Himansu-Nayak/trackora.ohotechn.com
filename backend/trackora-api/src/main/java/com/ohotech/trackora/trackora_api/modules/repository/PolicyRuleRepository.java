package com.ohotech.trackora.trackora_api.modules.repository;

import com.ohotech.trackora.trackora_api.modules.entity.PolicyRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PolicyRuleRepository extends JpaRepository<PolicyRule, UUID> {
    List<PolicyRule> findAllByOrganisationIdOrderByCreatedAtDesc(UUID organisationId);
    Optional<PolicyRule> findByIdAndOrganisationId(UUID id, UUID organisationId);
    long countByOrganisationIdAndEnabledTrue(UUID organisationId);
}
