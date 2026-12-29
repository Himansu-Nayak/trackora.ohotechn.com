package com.ohotech.trackora.trackora_api.organisation.controller;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.auth.entity.UserSession;
import com.ohotech.trackora.trackora_api.auth.repository.UserSessionRepository;
import com.ohotech.trackora.trackora_api.billing.service.SubscriptionEntitlementService;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.User;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.identity.entity.UserStatus;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.organisation.entity.Organisation;
import com.ohotech.trackora.trackora_api.organisation.repository.OrganisationRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OrganisationManagementControllerTest {

    private final OrganisationRepository organisationRepository = mock(OrganisationRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final AuditLogService auditLogService = mock(AuditLogService.class);
    private final SubscriptionEntitlementService entitlementService = mock(SubscriptionEntitlementService.class);
    private final UserSessionRepository sessionRepository = mock(UserSessionRepository.class);

    private final OrganisationManagementController controller = new OrganisationManagementController(
            organisationRepository,
            userRepository,
            new BCryptPasswordEncoder(),
            auditLogService,
            entitlementService,
            sessionRepository
    );

    @Test
    void shouldRejectCrossOrganisationMemberAccessAndPlatformRoleEscalation() {
        UUID orgId = UUID.randomUUID();
        UUID adminId = UUID.randomUUID();
        UUID foreignUserId = UUID.randomUUID();
        TrackoraPrincipal orgAdmin = new TrackoraPrincipal(adminId, orgId, "admin@org1.com", "Org1 Admin", UserRole.ORG_ADMIN);

        when(userRepository.findByIdAndOrganisationId(foreignUserId, orgId)).thenReturn(Optional.empty());
        assertThrows(
                ResourceNotFoundException.class,
                () -> controller.updateStaffRole(orgAdmin, foreignUserId, new OrganisationManagementController.UpdateStaffRoleRequest("EMPLOYEE"))
        );

        UUID memberId = UUID.randomUUID();
        Organisation org = new Organisation("Org 1", "org-1");
        User member = new User(org, "member@org1.com", "hash", "Member", UserRole.EMPLOYEE);
        when(userRepository.findByIdAndOrganisationId(memberId, orgId)).thenReturn(Optional.of(member));

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.updateStaffRole(orgAdmin, memberId, new OrganisationManagementController.UpdateStaffRoleRequest("PLATFORM_SUPER_ADMIN"))
        );
    }

    @Test
    void shouldRejectSelfSuspensionAndRevokeSessionsOnMemberSuspension() {
        UUID orgId = UUID.randomUUID();
        UUID adminId = UUID.randomUUID();
        TrackoraPrincipal orgAdmin = new TrackoraPrincipal(adminId, orgId, "admin@org1.com", "Org1 Admin", UserRole.ORG_ADMIN);

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.updateStaffStatus(orgAdmin, adminId, new OrganisationManagementController.UpdateStaffStatusRequest("SUSPENDED"))
        );

        TrackoraPrincipal employee = new TrackoraPrincipal(UUID.randomUUID(), orgId, "emp@org1.com", "Emp", UserRole.EMPLOYEE);
        assertThrows(
                UnauthorizedException.class,
                () -> controller.listStaff(employee)
        );

        UUID memberId = UUID.randomUUID();
        Organisation org = new Organisation("Org 1", "org-1");
        User member = new User(org, "member@org1.com", "hash", "Member", UserRole.EMPLOYEE);
        UserSession session = new UserSession(UUID.randomUUID(), memberId, orgId, "127.0.0.1", "UA", Instant.now().plus(1, ChronoUnit.DAYS));

        when(userRepository.findByIdAndOrganisationId(memberId, orgId)).thenReturn(Optional.of(member));
        when(userRepository.save(member)).thenReturn(member);
        when(sessionRepository.findAllByUserIdOrderByCreatedAtDesc(memberId)).thenReturn(List.of(session));

        var res = controller.updateStaffStatus(orgAdmin, memberId, new OrganisationManagementController.UpdateStaffStatusRequest("SUSPENDED"));
        assertEquals(UserStatus.SUSPENDED.name(), res.status());
        assertNotNull(session.getRevokedAt());
    }
}
