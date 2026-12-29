package com.ohotech.trackora.trackora_api.workflows.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workflow_executions")
public class WorkflowExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "workflow_id", nullable = false)
    private UUID workflowId;

    @Column(name = "organisation_id")
    private UUID organisationId;

    @Column(name = "trigger_event", nullable = false, length = 60)
    private String triggerEvent;

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 150)
    private String idempotencyKey;

    @Column(name = "status", nullable = false, length = 24)
    private String status;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Column(name = "executed_at", nullable = false, updatable = false)
    private Instant executedAt = Instant.now();

    protected WorkflowExecution() {
    }

    public WorkflowExecution(UUID workflowId, UUID organisationId, String triggerEvent, String idempotencyKey, String status, String errorMessage) {
        this.workflowId = workflowId;
        this.organisationId = organisationId;
        this.triggerEvent = triggerEvent;
        this.idempotencyKey = idempotencyKey;
        this.status = status;
        this.errorMessage = errorMessage;
        this.executedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getWorkflowId() { return workflowId; }
    public String getStatus() { return status; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public Instant getExecutedAt() { return executedAt; }
}
