package com.ohotech.trackora.trackora_api.crm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "staff_tasks")
public class StaffTask {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "assigned_to_user_id", nullable = false)
    private UUID assignedToUserId;

    @Column(name = "lead_id")
    private UUID leadId;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "due_at")
    private Instant dueAt;

    @Column(name = "status", nullable = false, length = 24)
    private String status = "OPEN";

    @Column(name = "priority", nullable = false, length = 20)
    private String priority = "MEDIUM";

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected StaffTask() {
    }

    public StaffTask(UUID assignedToUserId, UUID leadId, String title, String description, Instant dueAt, String priority) {
        this.assignedToUserId = assignedToUserId;
        this.leadId = leadId;
        this.title = title;
        this.description = description;
        this.dueAt = dueAt;
        this.priority = priority;
        this.status = "OPEN";
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getAssignedToUserId() { return assignedToUserId; }
    public UUID getLeadId() { return leadId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Instant getDueAt() { return dueAt; }
    public String getStatus() { return status; }
    public String getPriority() { return priority; }
    public Instant getCompletedAt() { return completedAt; }
    public Instant getCreatedAt() { return createdAt; }

    public void setStatus(String status) {
        this.status = status;
        if ("COMPLETED".equals(status) && this.completedAt == null) {
            this.completedAt = Instant.now();
        }
    }
}
