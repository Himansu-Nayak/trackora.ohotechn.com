package com.ohotech.trackora.trackora_api.crm.service;

import com.ohotech.trackora.trackora_api.crm.entity.StaffTask;
import com.ohotech.trackora.trackora_api.crm.repository.StaffTaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class FollowUpAutomationJob {

    private static final Logger log = LoggerFactory.getLogger(FollowUpAutomationJob.class);

    private final StaffTaskRepository taskRepository;

    public FollowUpAutomationJob(StaffTaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void markOverdueTasks() {
        List<StaffTask> overdue = taskRepository.findAllByStatusInAndDueAtBefore(
                List.of("OPEN", "IN_PROGRESS"),
                Instant.now()
        );
        for (StaffTask task : overdue) {
            task.setStatus("OVERDUE");
            taskRepository.save(task);
        }
        if (!overdue.isEmpty()) {
            log.info("FollowUpAutomationJob marked {} tasks OVERDUE", overdue.size());
        }
    }
}
