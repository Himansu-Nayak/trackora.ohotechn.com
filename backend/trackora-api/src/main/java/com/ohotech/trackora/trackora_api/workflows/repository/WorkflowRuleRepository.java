package com.ohotech.trackora.trackora_api.workflows.repository;

import com.ohotech.trackora.trackora_api.workflows.entity.WorkflowRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkflowRuleRepository extends JpaRepository<WorkflowRule, UUID> {
    List<WorkflowRule> findAllByOrganisationIdOrderByCreatedAtDesc(UUID organisationId);
    List<WorkflowRule> findAllByTriggerEventAndEnabledTrue(String triggerEvent);
    Optional<WorkflowRule> findByIdAndOrganisationId(UUID id, UUID organisationId);
}
