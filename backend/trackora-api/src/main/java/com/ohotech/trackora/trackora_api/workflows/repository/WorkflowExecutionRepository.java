package com.ohotech.trackora.trackora_api.workflows.repository;

import com.ohotech.trackora.trackora_api.workflows.entity.WorkflowExecution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WorkflowExecutionRepository extends JpaRepository<WorkflowExecution, UUID> {
    boolean existsByIdempotencyKey(String idempotencyKey);
    List<WorkflowExecution> findTop50ByOrganisationIdOrderByExecutedAtDesc(UUID organisationId);
}
