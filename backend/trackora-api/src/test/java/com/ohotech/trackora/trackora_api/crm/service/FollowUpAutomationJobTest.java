package com.ohotech.trackora.trackora_api.crm.service;

import com.ohotech.trackora.trackora_api.crm.entity.StaffTask;
import com.ohotech.trackora.trackora_api.crm.repository.StaffTaskRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FollowUpAutomationJobTest {

    @Test
    void shouldMarkExpiredOpenTasksAsOverdue() {
        StaffTask task = new StaffTask(
                UUID.randomUUID(), null, "Follow up Acme", "Call CTO",
                Instant.now().minusSeconds(3600), "HIGH"
        );
        StaffTaskRepository repo = mock(StaffTaskRepository.class);
        when(repo.findAllByStatusInAndDueAtBefore(any(), any())).thenReturn(List.of(task));

        FollowUpAutomationJob job = new FollowUpAutomationJob(repo);
        job.markOverdueTasks();

        assertEquals("OVERDUE", task.getStatus());
        verify(repo).save(task);
    }
}
