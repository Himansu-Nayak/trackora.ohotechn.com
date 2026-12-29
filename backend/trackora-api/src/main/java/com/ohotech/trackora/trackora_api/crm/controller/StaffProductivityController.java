package com.ohotech.trackora.trackora_api.crm.controller;

import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.crm.entity.StaffTask;
import com.ohotech.trackora.trackora_api.crm.repository.StaffTaskRepository;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.leads.entity.Lead;
import com.ohotech.trackora.trackora_api.leads.repository.LeadRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/staff")
public class StaffProductivityController {

    private final StaffTaskRepository taskRepository;
    private final LeadRepository leadRepository;

    public StaffProductivityController(StaffTaskRepository taskRepository, LeadRepository leadRepository) {
        this.taskRepository = taskRepository;
        this.leadRepository = leadRepository;
    }

    @GetMapping("/tasks")
    public List<StaffTask> listMyTasks(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requireCrmStaff(principal);
        return taskRepository.findAllByAssignedToUserIdOrderByCreatedAtDesc(principal.userId());
    }

    @PostMapping("/tasks")
    public ResponseEntity<StaffTask> createTask(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody CreateTaskRequest request
    ) {
        requireCrmStaff(principal);
        UUID assignee = request.assignedToUserId() != null ? request.assignedToUserId() : principal.userId();
        String priority = request.priority() != null ? request.priority().trim().toUpperCase(Locale.ROOT) : "MEDIUM";
        StaffTask saved = taskRepository.save(
                new StaffTask(assignee, request.leadId(), request.title().trim(), request.description(), request.dueAt(), priority)
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PatchMapping("/tasks/{taskId}/status")
    public StaffTask updateTaskStatus(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID taskId,
            @Valid @RequestBody UpdateTaskStatusRequest request
    ) {
        requireCrmStaff(principal);
        StaffTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found."));
        if (!task.getAssignedToUserId().equals(principal.userId())
                && principal.role() != UserRole.PLATFORM_SUPER_ADMIN
                && principal.role() != UserRole.SALES_MANAGER) {
            throw new UnauthorizedException("You can only update your own tasks.");
        }
        task.setStatus(request.status().trim().toUpperCase(Locale.ROOT));
        return taskRepository.save(task);
    }

    @GetMapping("/performance")
    public StaffPerformanceSummary getMyPerformance(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requireCrmStaff(principal);
        List<Lead> myLeads = leadRepository.findAllByAssignedToUserIdOrderByCreatedAtDesc(principal.userId());
        long assigned = myLeads.size();
        long qualified = myLeads.stream().filter(l -> "QUALIFIED".equals(l.getStatus())).count();
        long converted = myLeads.stream().filter(l -> "CONVERTED".equals(l.getStatus())).count();
        List<StaffTask> myTasks = taskRepository.findAllByAssignedToUserIdOrderByCreatedAtDesc(principal.userId());
        long completedTasks = myTasks.stream().filter(t -> "COMPLETED".equals(t.getStatus())).count();
        long overdueTasks = myTasks.stream().filter(t -> "OVERDUE".equals(t.getStatus())).count();
        return new StaffPerformanceSummary(assigned, qualified, converted, myTasks.size(), completedTasks, overdueTasks);
    }

    private void requireCrmStaff(TrackoraPrincipal principal) {
        if (principal == null || (principal.role() != UserRole.PLATFORM_SUPER_ADMIN
                && principal.role() != UserRole.SALES_MANAGER
                && principal.role() != UserRole.SALES_EXECUTIVE
                && principal.role() != UserRole.SUPPORT)) {
            throw new UnauthorizedException("CRM or Support staff privileges are required.");
        }
    }

    public record CreateTaskRequest(
            UUID assignedToUserId,
            UUID leadId,
            @NotBlank String title,
            String description,
            Instant dueAt,
            String priority
    ) {
    }

    public record UpdateTaskStatusRequest(@NotBlank String status) {
    }

    public record StaffPerformanceSummary(
            long assignedLeads,
            long qualifiedLeads,
            long convertedLeads,
            long totalTasks,
            long completedTasks,
            long overdueTasks
    ) {
    }
}
