package com.ohotech.trackora.trackora_api.leads.controller;

import com.ohotech.trackora.trackora_api.billing.service.SubscriptionEntitlementService;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.leads.entity.Lead;
import com.ohotech.trackora.trackora_api.leads.entity.LeadActivity;
import com.ohotech.trackora.trackora_api.leads.service.LeadManagementService;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/crm/leads")
public class LeadManagementController {

    private final LeadManagementService leadService;
    private final SubscriptionEntitlementService entitlementService;

    public LeadManagementController(LeadManagementService leadService) {
        this(leadService, null);
    }

    @Autowired
    public LeadManagementController(
            LeadManagementService leadService,
            SubscriptionEntitlementService entitlementService
    ) {
        this.leadService = leadService;
        this.entitlementService = entitlementService;
    }

    @GetMapping
    public List<Lead> listLeads(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean overdueOnly
    ) {
        requireCrmStaff(principal);
        return leadService.listLeads(principal, status, q, overdueOnly);
    }

    @GetMapping("/export")
    public ResponseEntity<String> exportCsv(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requireCrmStaff(principal);
        String csv = leadService.exportCsv(leadService.listLeads(principal, null, null, false));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"trackora-leads.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }

    @PostMapping("/{leadId}/assign")
    public Lead assignLead(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID leadId,
            @Valid @RequestBody AssignLeadRequest request
    ) {
        requireCrmManager(principal);
        requireOrgEntitlementIfScoped(principal);
        return leadService.assignLead(leadId, request.assigneeUserId(), principal);
    }

    @PatchMapping("/{leadId}")
    public Lead updateLead(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID leadId,
            @RequestBody UpdateLeadRequest request
    ) {
        requireCrmStaff(principal);
        requireOrgEntitlementIfScoped(principal);
        return leadService.updateStatus(
                leadId,
                request.status(),
                request.priority(),
                request.nextFollowUpAt(),
                request.lostReason(),
                principal
        );
    }

    @PostMapping("/{leadId}/comments")
    public LeadActivity addComment(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID leadId,
            @Valid @RequestBody AddCommentRequest request
    ) {
        requireCrmStaff(principal);
        requireOrgEntitlementIfScoped(principal);
        return leadService.addComment(leadId, request.comment(), principal);
    }

    @GetMapping("/{leadId}/activities")
    public List<LeadActivity> listActivities(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID leadId
    ) {
        requireCrmStaff(principal);
        return leadService.listActivities(leadId);
    }

    @PostMapping("/{leadId}/convert")
    public Lead convertLead(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID leadId
    ) {
        requireCrmManager(principal);
        return leadService.convertLead(leadId, principal);
    }

    @PostMapping("/bulk-status")
    public List<Lead> bulkUpdateStatus(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody BulkStatusRequest request
    ) {
        requireCrmStaff(principal);
        return request.leadIds().stream()
                .map(id -> leadService.updateStatus(id, request.status(), null, null, request.lostReason(), principal))
                .toList();
    }

    public record BulkStatusRequest(
            @NotNull List<UUID> leadIds,
            @NotBlank String status,
            String lostReason
    ) {
    }

    private void requireOrgEntitlementIfScoped(TrackoraPrincipal principal) {
        if (entitlementService != null && principal != null && principal.organisationId() != null
                && principal.role() != UserRole.PLATFORM_SUPER_ADMIN) {
            entitlementService.requireActiveEntitlement(principal.organisationId());
        }
    }

    private void requireCrmStaff(TrackoraPrincipal principal) {
        if (principal == null) {
            throw new UnauthorizedException("Authentication is required.");
        }
        if (principal.role() != UserRole.PLATFORM_SUPER_ADMIN
                && principal.role() != UserRole.SALES_MANAGER
                && principal.role() != UserRole.SALES_EXECUTIVE
                && principal.role() != UserRole.SUPPORT) {
            throw new UnauthorizedException("CRM staff privileges are required.");
        }
    }

    private void requireCrmManager(TrackoraPrincipal principal) {
        if (principal == null) {
            throw new UnauthorizedException("Authentication is required.");
        }
        if (principal.role() != UserRole.PLATFORM_SUPER_ADMIN
                && principal.role() != UserRole.SALES_MANAGER) {
            throw new UnauthorizedException("Sales Manager or Super Admin privileges are required.");
        }
    }

    public record AssignLeadRequest(@NotNull UUID assigneeUserId) {
    }

    public record UpdateLeadRequest(
            String status,
            String priority,
            Instant nextFollowUpAt,
            String lostReason
    ) {
    }

    public record AddCommentRequest(@NotBlank String comment) {
    }
}
