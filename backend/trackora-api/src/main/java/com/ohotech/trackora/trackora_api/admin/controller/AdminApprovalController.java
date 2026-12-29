package com.ohotech.trackora.trackora_api.admin.controller;

import com.ohotech.trackora.trackora_api.audit.entity.AuditLog;
import com.ohotech.trackora.trackora_api.audit.repository.AuditLogRepository;
import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.auth.entity.LoginHistory;
import com.ohotech.trackora.trackora_api.auth.entity.UserSession;
import com.ohotech.trackora.trackora_api.auth.repository.LoginHistoryRepository;
import com.ohotech.trackora.trackora_api.auth.repository.UserSessionRepository;
import com.ohotech.trackora.trackora_api.auth.service.EmailDeliveryService;
import com.ohotech.trackora.trackora_api.billing.service.TrialService;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.User;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.identity.entity.UserStatus;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.leads.entity.Lead;
import com.ohotech.trackora.trackora_api.leads.repository.LeadRepository;
import com.ohotech.trackora.trackora_api.notifications.entity.EmailOutbox;
import com.ohotech.trackora.trackora_api.notifications.repository.EmailOutboxRepository;
import com.ohotech.trackora.trackora_api.organisation.entity.Organisation;
import com.ohotech.trackora.trackora_api.organisation.entity.OrganisationStatus;
import com.ohotech.trackora.trackora_api.organisation.repository.OrganisationRepository;
import com.ohotech.trackora.trackora_api.organisation.service.OrganisationStateTransitionValidator;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminApprovalController {

    private final OrganisationRepository organisationRepository;
    private final UserRepository userRepository;
    private final LeadRepository leadRepository;
    private final AuditLogRepository auditLogRepository;
    private final AuditLogService auditLogService;
    private final EmailOutboxRepository emailOutboxRepository;
    private final EmailDeliveryService emailDeliveryService;
    private final LoginHistoryRepository loginHistoryRepository;
    private final TrialService trialService;
    private final UserSessionRepository sessionRepository;

    public AdminApprovalController(
            OrganisationRepository organisationRepository,
            UserRepository userRepository,
            LeadRepository leadRepository,
            AuditLogRepository auditLogRepository,
            AuditLogService auditLogService,
            EmailOutboxRepository emailOutboxRepository,
            EmailDeliveryService emailDeliveryService,
            LoginHistoryRepository loginHistoryRepository
    ) {
        this(
                organisationRepository,
                userRepository,
                leadRepository,
                auditLogRepository,
                auditLogService,
                emailOutboxRepository,
                emailDeliveryService,
                loginHistoryRepository,
                null,
                null
        );
    }

    @Autowired
    public AdminApprovalController(
            OrganisationRepository organisationRepository,
            UserRepository userRepository,
            LeadRepository leadRepository,
            AuditLogRepository auditLogRepository,
            AuditLogService auditLogService,
            EmailOutboxRepository emailOutboxRepository,
            EmailDeliveryService emailDeliveryService,
            LoginHistoryRepository loginHistoryRepository,
            TrialService trialService,
            UserSessionRepository sessionRepository
    ) {
        this.organisationRepository = organisationRepository;
        this.userRepository = userRepository;
        this.leadRepository = leadRepository;
        this.auditLogRepository = auditLogRepository;
        this.auditLogService = auditLogService;
        this.emailOutboxRepository = emailOutboxRepository;
        this.emailDeliveryService = emailDeliveryService;
        this.loginHistoryRepository = loginHistoryRepository;
        this.trialService = trialService;
        this.sessionRepository = sessionRepository;
    }

    @GetMapping("/approvals")
    public AdminApprovalsOverview getApprovalsOverview(
            @AuthenticationPrincipal TrackoraPrincipal principal
    ) {
        requirePlatformAdmin(principal);
        List<OrganisationApprovalItem> organisations = organisationRepository.findAll().stream()
                .map(org -> {
                    List<User> orgUsers = userRepository.findAllByOrganisationId(org.getId());
                    User primaryAdmin = orgUsers.isEmpty() ? null : orgUsers.get(0);
                    return new OrganisationApprovalItem(
                            org.getId(),
                            org.getName(),
                            org.getSlug(),
                            org.getStatus().name(),
                            org.getRejectionReason(),
                            primaryAdmin != null ? primaryAdmin.getFullName() : "—",
                            primaryAdmin != null ? primaryAdmin.getEmail() : "—",
                            org.getCreatedAt()
                    );
                })
                .toList();

        List<Lead> leads = leadRepository.findAllByOrderByCreatedAtDesc();
        return new AdminApprovalsOverview(organisations, leads);
    }

    @PostMapping("/approvals/{organisationId}/approve")
    @Transactional
    public ApprovalDecisionResponse approveOrganisation(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID organisationId
    ) {
        requirePlatformAdmin(principal);
        Organisation org = organisationRepository.findById(organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation not found."));
        OrganisationStatus previousStatus = org.getStatus();
        OrganisationStateTransitionValidator.assertAllowed(previousStatus, OrganisationStatus.ACTIVE);

        List<User> orgUsers = userRepository.findAllByOrganisationId(organisationId);
        boolean hasVerifiedUser = orgUsers.stream()
                .anyMatch(u -> u.getStatus() == UserStatus.PENDING_APPROVAL || u.getStatus() == UserStatus.ACTIVE);
        if (!hasVerifiedUser) {
            throw new IllegalStateException("Administrator email verification must be completed before organisation approval.");
        }

        org.setStatus(OrganisationStatus.ACTIVE);
        org.setRejectionReason(null);
        org.setReviewedAt(Instant.now());
        org.setReviewedBy(principal.userId());
        organisationRepository.save(org);

        String primaryAdminEmail = null;
        for (User user : orgUsers) {
            if (primaryAdminEmail == null) {
                primaryAdminEmail = user.getEmail();
            }
            if (user.getStatus() == UserStatus.PENDING_APPROVAL) {
                user.setStatus(UserStatus.ACTIVE);
                userRepository.save(user);
                emailDeliveryService.sendNotificationEmail(
                        user.getEmail(),
                        "TRACKORA — Your Organisation Workspace Is Approved",
                        "Your organisation workspace (" + org.getName() + ") has been approved by Trackora Admin. You may now sign in at https://trackora.ohotechn.com/login.",
                        "ORG_APPROVED"
                );
            }
        }

        if (trialService != null) {
            trialService.startTrialOnApproval(org, primaryAdminEmail, principal);
        }

        leadRepository.findFirstByOrganisationIdOrderByCreatedAtDesc(organisationId)
                .ifPresent(lead -> {
                    lead.setStatus("APPROVED");
                    leadRepository.save(lead);
                });

        auditLogService.record(
                organisationId,
                principal.userId(),
                principal.email(),
                "ORGANISATION_APPROVED",
                "ORGANISATION",
                organisationId.toString(),
                "Approved organisation: " + org.getName() + " (" + previousStatus + " -> ACTIVE)"
        );

        return new ApprovalDecisionResponse(
                org.getId(),
                org.getStatus().name(),
                "Organisation approved and administrator account activated."
        );
    }

    @PostMapping("/approvals/{organisationId}/reject")
    @Transactional
    public ApprovalDecisionResponse rejectOrganisation(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID organisationId,
            @RequestBody(required = false) RejectRequest request
    ) {
        requirePlatformAdmin(principal);
        String reason = request != null && request.reason() != null && !request.reason().isBlank()
                ? request.reason().trim()
                : "Registration did not meet verification requirements.";

        Organisation org = organisationRepository.findById(organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation not found."));
        OrganisationStatus previousStatus = org.getStatus();
        OrganisationStateTransitionValidator.assertAllowed(previousStatus, OrganisationStatus.REJECTED);
        org.setStatus(OrganisationStatus.REJECTED);
        org.setRejectionReason(reason);
        org.setReviewedAt(Instant.now());
        org.setReviewedBy(principal.userId());
        organisationRepository.save(org);

        for (User user : userRepository.findAllByOrganisationId(organisationId)) {
            user.setStatus(UserStatus.REJECTED);
            userRepository.save(user);
            emailDeliveryService.sendNotificationEmail(
                    user.getEmail(),
                    "TRACKORA — Organisation Registration Update",
                    "Your registration for " + org.getName() + " was not approved. Reason: " + reason,
                    "ORG_REJECTED"
            );
        }

        leadRepository.findFirstByOrganisationIdOrderByCreatedAtDesc(organisationId)
                .ifPresent(lead -> {
                    lead.setStatus("REJECTED");
                    leadRepository.save(lead);
                });

        auditLogService.record(
                organisationId,
                principal.userId(),
                principal.email(),
                "ORGANISATION_REJECTED",
                "ORGANISATION",
                organisationId.toString(),
                "Rejected organisation: " + org.getName() + " | Reason: " + reason
        );

        return new ApprovalDecisionResponse(
                org.getId(),
                org.getStatus().name(),
                "Organisation registration rejected."
        );
    }

    @PostMapping("/approvals/{organisationId}/suspend")
    @Transactional
    public ApprovalDecisionResponse suspendOrganisation(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID organisationId,
            @RequestBody(required = false) RejectRequest request
    ) {
        requirePlatformAdmin(principal);
        String reason = request != null && request.reason() != null && !request.reason().isBlank()
                ? request.reason().trim()
                : "Organisation suspended by Platform Administrator.";

        Organisation org = organisationRepository.findById(organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation not found."));
        OrganisationStatus previousStatus = org.getStatus();
        OrganisationStateTransitionValidator.assertAllowed(previousStatus, OrganisationStatus.SUSPENDED);
        org.setStatus(OrganisationStatus.SUSPENDED);
        org.setRejectionReason(reason);
        org.setReviewedAt(Instant.now());
        org.setReviewedBy(principal.userId());
        organisationRepository.save(org);

        for (User user : userRepository.findAllByOrganisationId(organisationId)) {
            if (sessionRepository != null) {
                for (UserSession session : sessionRepository.findAllByUserIdOrderByCreatedAtDesc(user.getId())) {
                    if (session.getRevokedAt() == null) {
                        session.revoke();
                        sessionRepository.save(session);
                    }
                }
            }
            emailDeliveryService.sendNotificationEmail(
                    user.getEmail(),
                    "TRACKORA — Organisation Workspace Suspended",
                    "Your organisation workspace (" + org.getName() + ") has been suspended. Reason: " + reason,
                    "ORG_SUSPENDED"
            );
        }

        auditLogService.record(
                organisationId,
                principal.userId(),
                principal.email(),
                "ORGANISATION_SUSPENDED",
                "ORGANISATION",
                organisationId.toString(),
                "Suspended organisation (" + previousStatus + " -> SUSPENDED) | Reason: " + reason
        );

        return new ApprovalDecisionResponse(
                org.getId(),
                org.getStatus().name(),
                "Organisation suspended and active sessions revoked."
        );
    }

    @PostMapping("/approvals/{organisationId}/reactivate")
    @Transactional
    public ApprovalDecisionResponse reactivateOrganisation(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID organisationId
    ) {
        requirePlatformAdmin(principal);
        Organisation org = organisationRepository.findById(organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation not found."));
        if (org.getStatus() != OrganisationStatus.SUSPENDED) {
            throw new IllegalStateException("Only suspended organisations can be reactivated.");
        }
        OrganisationStateTransitionValidator.assertAllowed(OrganisationStatus.SUSPENDED, OrganisationStatus.ACTIVE);
        org.setStatus(OrganisationStatus.ACTIVE);
        org.setRejectionReason(null);
        org.setReviewedAt(Instant.now());
        org.setReviewedBy(principal.userId());
        organisationRepository.save(org);

        for (User user : userRepository.findAllByOrganisationId(organisationId)) {
            if (user.getStatus() == UserStatus.ACTIVE) {
                emailDeliveryService.sendNotificationEmail(
                        user.getEmail(),
                        "TRACKORA — Organisation Workspace Reactivated",
                        "Your organisation workspace (" + org.getName() + ") has been reactivated.",
                        "ORG_REACTIVATED"
                );
            }
        }

        auditLogService.record(
                organisationId,
                principal.userId(),
                principal.email(),
                "ORGANISATION_REACTIVATED",
                "ORGANISATION",
                organisationId.toString(),
                "Reactivated organisation (SUSPENDED -> ACTIVE)"
        );

        return new ApprovalDecisionResponse(
                org.getId(),
                org.getStatus().name(),
                "Organisation reactivated."
        );
    }

    @GetMapping("/audit-logs")
    public List<AuditLog> getAuditLogs(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requirePlatformAdmin(principal);
        return auditLogRepository.findTop100ByOrderByCreatedAtDesc();
    }

    @GetMapping("/emails")
    public List<EmailOutbox> getEmailOutbox(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requirePlatformAdmin(principal);
        return emailOutboxRepository.findTop100ByOrderByCreatedAtDesc();
    }

    @GetMapping("/security-events")
    public List<LoginHistory> getSecurityEvents(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requirePlatformAdmin(principal);
        return loginHistoryRepository.findTop50ByOrderByCreatedAtDesc();
    }

    private void requirePlatformAdmin(TrackoraPrincipal principal) {
        if (principal == null) {
            throw new UnauthorizedException("Authentication is required.");
        }
        if (principal.role() != UserRole.PLATFORM_SUPER_ADMIN) {
            throw new UnauthorizedException("Platform Super Admin privileges are required.");
        }
    }

    public record RejectRequest(String reason) {
    }

    public record AdminApprovalsOverview(
            List<OrganisationApprovalItem> organisations,
            List<Lead> leads
    ) {
    }

    public record OrganisationApprovalItem(
            UUID organisationId,
            String organisationName,
            String organisationSlug,
            String status,
            String rejectionReason,
            String adminName,
            String adminEmail,
            Instant createdAt
    ) {
    }

    public record ApprovalDecisionResponse(
            UUID organisationId,
            String status,
            String message
    ) {
    }
}
