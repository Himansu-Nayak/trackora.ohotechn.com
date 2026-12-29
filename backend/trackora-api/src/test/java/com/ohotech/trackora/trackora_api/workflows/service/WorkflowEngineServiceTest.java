package com.ohotech.trackora.trackora_api.workflows.service;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.workflows.entity.WorkflowExecution;
import com.ohotech.trackora.trackora_api.workflows.entity.WorkflowRule;
import com.ohotech.trackora.trackora_api.workflows.repository.WorkflowExecutionRepository;
import com.ohotech.trackora.trackora_api.workflows.repository.WorkflowRuleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WorkflowEngineServiceTest {

    @Test
    void shouldExecuteRuleOncePerIdempotencyKey() {
        UUID orgId = UUID.randomUUID();
        WorkflowRule rule = new WorkflowRule(
                orgId, "Notify on Ticket", "SUPPORT_TICKET_CREATED", null, "SEND_NOTIFICATION", null, UUID.randomUUID()
        );
        ReflectionTestUtils.setField(rule, "id", UUID.randomUUID());

        WorkflowRuleRepository ruleRepo = mock(WorkflowRuleRepository.class);
        WorkflowExecutionRepository execRepo = mock(WorkflowExecutionRepository.class);
        when(ruleRepo.findAllByTriggerEventAndEnabledTrue("SUPPORT_TICKET_CREATED")).thenReturn(List.of(rule));
        when(execRepo.existsByIdempotencyKey(any())).thenReturn(false).thenReturn(true);

        WorkflowEngineService engine = new WorkflowEngineService(ruleRepo, execRepo, mock(AuditLogService.class));

        int firstRun = engine.dispatchTrigger(orgId, "SUPPORT_TICKET_CREATED", "tkt-100");
        int duplicateRun = engine.dispatchTrigger(orgId, "SUPPORT_TICKET_CREATED", "tkt-100");

        assertEquals(1, firstRun);
        assertEquals(0, duplicateRun);
        verify(execRepo, times(1)).save(any(WorkflowExecution.class));
    }

    @Test
    void shouldRecordFailedExecutionForUnsupportedAction() {
        UUID orgId = UUID.randomUUID();
        WorkflowRule badRule = new WorkflowRule(
                orgId, "Unsafe Rule", "SUPPORT_TICKET_CREATED", null, "EXEC_SHELL_SCRIPT", null, UUID.randomUUID()
        );
        ReflectionTestUtils.setField(badRule, "id", UUID.randomUUID());

        WorkflowRuleRepository ruleRepo = mock(WorkflowRuleRepository.class);
        WorkflowExecutionRepository execRepo = mock(WorkflowExecutionRepository.class);
        when(ruleRepo.findAllByTriggerEventAndEnabledTrue("SUPPORT_TICKET_CREATED")).thenReturn(List.of(badRule));
        when(execRepo.existsByIdempotencyKey(any())).thenReturn(false);

        WorkflowEngineService engine = new WorkflowEngineService(ruleRepo, execRepo, mock(AuditLogService.class));
        int executed = engine.dispatchTrigger(orgId, "SUPPORT_TICKET_CREATED", "tkt-200");

        assertEquals(0, executed);
        verify(execRepo).save(argThat(exec -> "FAILED".equals(exec.getStatus())));
    }
}
