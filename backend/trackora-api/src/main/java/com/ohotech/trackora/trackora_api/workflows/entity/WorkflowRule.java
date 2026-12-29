package com.ohotech.trackora.trackora_api.workflows.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workflow_rules")
public class WorkflowRule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "organisation_id")
    private UUID organisationId;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "trigger_event", nullable = false, length = 60)
    private String triggerEvent;

    @Column(name = "condition_json", length = 1000)
    private String conditionJson;

    @Column(name = "action_type", nullable = false, length = 60)
    private String actionType;

    @Column(name = "action_config_json", length = 1000)
    private String actionConfigJson;

    @Column(name = "is_enabled", nullable = false)
    private boolean enabled = true;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected WorkflowRule() {
    }

    public WorkflowRule(UUID organisationId, String name, String triggerEvent, String conditionJson, String actionType, String actionConfigJson, UUID createdBy) {
        this.organisationId = organisationId;
        this.name = name;
        this.triggerEvent = triggerEvent;
        this.conditionJson = conditionJson;
        this.actionType = actionType;
        this.actionConfigJson = actionConfigJson;
        this.createdBy = createdBy;
        this.enabled = true;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getOrganisationId() { return organisationId; }
    public String getName() { return name; }
    public String getTriggerEvent() { return triggerEvent; }
    public String getConditionJson() { return conditionJson; }
    public String getActionType() { return actionType; }
    public String getActionConfigJson() { return actionConfigJson; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
