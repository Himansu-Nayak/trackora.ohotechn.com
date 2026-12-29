package com.ohotech.trackora.trackora_api.workflows.controller;

import com.ohotech.trackora.trackora_api.billing.service.SubscriptionEntitlementService;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import com.ohotech.trackora.trackora_api.workflows.entity.WorkflowExecution;
import com.ohotech.trackora.trackora_api.workflows.entity.WorkflowRule;
import com.ohotech.trackora.trackora_api.workflows.repository.WorkflowExecutionRepository;
import com.ohotech.trackora.trackora_api.workflows.repository.WorkflowRuleRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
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

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workflows")
public class WorkflowController {

    private final WorkflowRuleRepository ruleRepository;
    private final WorkflowExecutionRepository executionRepository;
    private final SubscriptionEntitlementService entitlementService;

    public WorkflowController(WorkflowRuleRepository ruleRepository, WorkflowExecutionRepository executionRepository) {
        this(ruleRepository, executionRepository, null);
    }

    @Autowired
    public WorkflowController(
            WorkflowRuleRepository ruleRepository,
            WorkflowExecutionRepository executionRepository,
            SubscriptionEntitlementService entitlementService
    ) {
        this.ruleRepository = ruleRepository;
        this.executionRepository = executionRepository;
        this.entitlementService = entitlementService;
    }

    @GetMapping
    public List<WorkflowRule> listWorkflows(@AuthenticationPrincipal TrackoraPrincipal principal) {
        return ruleRepository.findAllByOrganisationIdOrderByCreatedAtDesc(requireAdminOrg(principal));
    }

    @PostMapping
    public ResponseEntity<WorkflowRule> createWorkflow(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody CreateWorkflowRequest request
    ) {
        UUID orgId = requireAdminOrg(principal);
        if (entitlementService != null) {
            entitlementService.requireActiveEntitlement(orgId);
        }
        WorkflowRule saved = ruleRepository.save(
                new WorkflowRule(
                        orgId,
                        request.name().trim(),
                        request.triggerEvent().trim().toUpperCase(Locale.ROOT),
                        request.conditionJson(),
                        request.actionType().trim().toUpperCase(Locale.ROOT),
                        request.actionConfigJson(),
                        principal.userId()
                )
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PatchMapping("/{workflowId}/toggle")
    public WorkflowRule toggleWorkflow(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID workflowId
    ) {
        UUID orgId = requireAdminOrg(principal);
        if (entitlementService != null) {
            entitlementService.requireActiveEntitlement(orgId);
        }
        WorkflowRule rule = ruleRepository.findByIdAndOrganisationId(workflowId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow rule not found."));
        rule.setEnabled(!rule.isEnabled());
        return ruleRepository.save(rule);
    }

    @GetMapping("/executions")
    public List<WorkflowExecution> listExecutions(@AuthenticationPrincipal TrackoraPrincipal principal) {
        return executionRepository.findTop50ByOrganisationIdOrderByExecutedAtDesc(requireAdminOrg(principal));
    }

    private UUID requireAdminOrg(TrackoraPrincipal principal) {
        if (principal == null || principal.organisationId() == null) {
            throw new UnauthorizedException("Organisation context is required.");
        }
        if (principal.role() != UserRole.ORG_ADMIN && principal.role() != UserRole.SECURITY_ADMIN) {
            throw new UnauthorizedException("Organisation Admin privileges are required for workflows.");
        }
        return principal.organisationId();
    }

    public record CreateWorkflowRequest(
            @NotBlank String name,
            @NotBlank String triggerEvent,
            String conditionJson,
            @NotBlank String actionType,
            String actionConfigJson
    ) {
    }
}
