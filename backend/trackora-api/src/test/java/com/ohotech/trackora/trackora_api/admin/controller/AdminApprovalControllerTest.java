package com.ohotech.trackora.trackora_api.admin.controller;

import com.ohotech.trackora.trackora_api.audit.repository.AuditLogRepository;
import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.auth.entity.UserSession;
import com.ohotech.trackora.trackora_api.auth.repository.LoginHistoryRepository;
import com.ohotech.trackora.trackora_api.auth.repository.UserSessionRepository;
import com.ohotech.trackora.trackora_api.auth.service.EmailDeliveryService;
import com.ohotech.trackora.trackora_api.billing.service.TrialService;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.User;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.identity.entity.UserStatus;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.leads.repository.LeadRepository;
import com.ohotech.trackora.trackora_api.notifications.repository.EmailOutboxRepository;
import com.ohotech.trackora.trackora_api.organisation.entity.Organisation;
import com.ohotech.trackora.trackora_api.organisation.entity.OrganisationStatus;
import com.ohotech.trackora.trackora_api.organisation.repository.OrganisationRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminApprovalControllerTest {

    private final OrganisationRepository organisationRepository = mock(OrganisationRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final LeadRepository leadRepository = mock(LeadRepository.class);
    private final AuditLogService auditLogService = mock(AuditLogService.class);
    private final EmailDeliveryService emailDeliveryService = mock(EmailDeliveryService.class);
    private final TrialService trialService = mock(TrialService.class);
    private final UserSessionRepository sessionRepository = mock(UserSessionRepository.class);

    private final AdminApprovalController controller = new AdminApprovalController(
            organisationRepository,
            userRepository,
            leadRepository,
            mock(AuditLogRepository.class),
            auditLogService,
            mock(EmailOutboxRepository.class),
            emailDeliveryService,
            mock(LoginHistoryRepository.class),
            trialService,
            sessionRepository
    );

    @Test
    void shouldRejectOrgAdminFromCrossTenantPlatformApprovals() {
        TrackoraPrincipal orgAdmin = new TrackoraPrincipal(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "admin@customer.com",
                "Customer Admin",
                UserRole.ORG_ADMIN
        );

        assertThrows(
                UnauthorizedException.class,
                () -> controller.getApprovalsOverview(orgAdmin)
        );
    }

    @Test
    void shouldRejectApprovalWhenEmailNotVerifiedAndPreventDuplicateApproval() {
        TrackoraPrincipal superAdmin = new TrackoraPrincipal(
                UUID.randomUUID(), null, "super@trackora.ohotechn.com", "Super", UserRole.PLATFORM_SUPER_ADMIN
        );
        UUID orgId = UUID.randomUUID();
        Organisation unverifiedOrg = new Organisation("Unverified Org", "unverified-org");
        unverifiedOrg.setStatus(OrganisationStatus.PENDING_VERIFICATION);

        when(organisationRepository.findById(orgId)).thenReturn(Optional.of(unverifiedOrg));
        assertThrows(IllegalStateException.class, () -> controller.approveOrganisation(superAdmin, orgId));
        verify(trialService, never()).startTrialOnApproval(unverifiedOrg, "a@b.com", superAdmin);

        Organisation pendingApprovalButUnverifiedUser = new Organisation("Odd Org", "odd-org");
        pendingApprovalButUnverifiedUser.setStatus(OrganisationStatus.PENDING_APPROVAL);
        User unverifiedUser = new User(pendingApprovalButUnverifiedUser, "u@odd.com", "hash", "U", UserRole.ORG_ADMIN);
        unverifiedUser.setStatus(UserStatus.PENDING_VERIFICATION);

        when(organisationRepository.findById(orgId)).thenReturn(Optional.of(pendingApprovalButUnverifiedUser));
        when(userRepository.findAllByOrganisationId(orgId)).thenReturn(List.of(unverifiedUser));
        assertThrows(IllegalStateException.class, () -> controller.approveOrganisation(superAdmin, orgId));
    }

    @Test
    void shouldApproveVerifiedOrgStartTrialAndSuspendRevokingSessions() {
        TrackoraPrincipal superAdmin = new TrackoraPrincipal(
                UUID.randomUUID(), null, "super@trackora.ohotechn.com", "Super", UserRole.PLATFORM_SUPER_ADMIN
        );
        UUID orgId = UUID.randomUUID();
        Organisation org = new Organisation("Verified Org", "verified-org");
        org.setStatus(OrganisationStatus.PENDING_APPROVAL);
        User orgAdmin = new User(org, "admin@verified.com", "hash", "Admin", UserRole.ORG_ADMIN);
        orgAdmin.setStatus(UserStatus.PENDING_APPROVAL);

        when(organisationRepository.findById(orgId)).thenReturn(Optional.of(org));
        when(userRepository.findAllByOrganisationId(orgId)).thenReturn(List.of(orgAdmin));
        when(leadRepository.findFirstByOrganisationIdOrderByCreatedAtDesc(orgId)).thenReturn(Optional.empty());

        var res = controller.approveOrganisation(superAdmin, orgId);
        assertEquals("ACTIVE", res.status());
        assertEquals(UserStatus.ACTIVE, orgAdmin.getStatus());
        verify(trialService).startTrialOnApproval(org, "admin@verified.com", superAdmin);

        // Duplicate approval must fail
        assertThrows(IllegalStateException.class, () -> controller.approveOrganisation(superAdmin, orgId));

        // Suspend revokes active sessions
        UserSession activeSession = new UserSession(UUID.randomUUID(), orgAdmin.getId(), orgId, "127.0.0.1", "UA", Instant.now().plus(1, ChronoUnit.DAYS));
        when(sessionRepository.findAllByUserIdOrderByCreatedAtDesc(orgAdmin.getId())).thenReturn(List.of(activeSession));
        var susRes = controller.suspendOrganisation(superAdmin, orgId, new AdminApprovalController.RejectRequest("Compliance hold"));
        assertEquals("SUSPENDED", susRes.status());
        assertNotNull(activeSession.getRevokedAt());

        // Reactivate restores ACTIVE
        var reactRes = controller.reactivateOrganisation(superAdmin, orgId);
        assertEquals("ACTIVE", reactRes.status());
    }
}
