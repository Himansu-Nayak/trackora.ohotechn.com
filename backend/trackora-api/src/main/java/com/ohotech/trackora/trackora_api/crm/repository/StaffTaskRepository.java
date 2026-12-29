package com.ohotech.trackora.trackora_api.crm.repository;

import com.ohotech.trackora.trackora_api.crm.entity.StaffTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface StaffTaskRepository extends JpaRepository<StaffTask, UUID> {
    List<StaffTask> findAllByAssignedToUserIdOrderByCreatedAtDesc(UUID assignedToUserId);
    List<StaffTask> findAllByStatusInAndDueAtBefore(List<String> statuses, Instant now);
}
