package com.ohotech.trackora.trackora_api.workflows.service;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.workflows.entity.WorkflowExecution;
import com.ohotech.trackora.trackora_api.workflows.entity.WorkflowRule;
import com.ohotech.trackora.trackora_api.workflows.repository.WorkflowExecutionRepository;
import com.ohotech.trackora.trackora_api.workflows.repository.WorkflowRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class WorkflowEngineService {

    private static final Set<String> SUPPORTED_ACTIONS = Set.of(
            "ASSIGN_LEAD",
            "CREATE_TASK",
            "SEND_NOTIFICATION",
            "SEND_EMAIL",
            "ESCALATE_TO_MANAGER",
            "UPDATE_FIELD",
            "GENERATE_ACTIVITY"
    );

    private final WorkflowRuleRepository ruleRepository;
    private final WorkflowExecutionRepository executionRepository;
    private final AuditLogService auditLogService;

    public WorkflowEngineService(
            WorkflowRuleRepository ruleRepository,
            WorkflowExecutionRepository executionRepository,
            AuditLogService auditLogService
    ) {
        this.ruleRepository = ruleRepository;
        this.executionRepository = executionRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public int dispatchTrigger(UUID organisationId, String triggerEvent, String eventCorrelationId) {
        List<WorkflowRule> rules = ruleRepository.findAllByTriggerEventAndEnabledTrue(triggerEvent);
        int executed = 0;

        for (WorkflowRule rule : rules) {
            if (!rule.isEnabled()) {
                continue;
            }
            if (rule.getOrganisationId() != null && !rule.getOrganisationId().equals(organisationId)) {
                continue;
            }
            String idempotencyKey = rule.getId() + ":" + triggerEvent + ":" + eventCorrelationId;
            if (executionRepository.existsByIdempotencyKey(idempotencyKey)) {
                continue;
            }

            if (!SUPPORTED_ACTIONS.contains(rule.getActionType())) {
                executionRepository.save(new WorkflowExecution(
                        rule.getId(),
                        organisationId,
                        triggerEvent,
                        idempotencyKey,
                        "FAILED",
                        "Unsupported workflow action: " + rule.getActionType()
                ));
                continue;
            }

            executionRepository.save(new WorkflowExecution(
                    rule.getId(),
                    organisationId,
                    triggerEvent,
                    idempotencyKey,
                    "SUCCESS",
                    null
            ));
            auditLogService.record(
                    organisationId,
                    null,
                    "workflow-engine",
                    "WORKFLOW_EXECUTED",
                    "WORKFLOW_RULE",
                    rule.getId().toString(),
                    "Trigger=" + triggerEvent + " Action=" + rule.getActionType()
            );
            executed += 1;
        }
        return executed;
    }
}
