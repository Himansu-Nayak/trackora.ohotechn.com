package com.ohotech.trackora.trackora_api.billing.service;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.auth.service.EmailDeliveryService;
import com.ohotech.trackora.trackora_api.billing.entity.OrganisationSubscription;
import com.ohotech.trackora.trackora_api.billing.entity.SubscriptionPlan;
import com.ohotech.trackora.trackora_api.billing.entity.TrialHistory;
import com.ohotech.trackora.trackora_api.billing.repository.OrganisationSubscriptionRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionAuditLogRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionPlanRepository;
import com.ohotech.trackora.trackora_api.billing.repository.TrialHistoryRepository;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.organisation.entity.Organisation;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TrialServiceTest {

    private final TrialHistoryRepository trialHistoryRepository = mock(TrialHistoryRepository.class);
    private final OrganisationSubscriptionRepository subscriptionRepository = mock(OrganisationSubscriptionRepository.class);
    private final SubscriptionPlanRepository planRepository = mock(SubscriptionPlanRepository.class);
    private final SubscriptionAuditLogRepository auditLogRepository = mock(SubscriptionAuditLogRepository.class);
    private final AuditLogService auditLogService = mock(AuditLogService.class);
    private final EmailDeliveryService emailDeliveryService = mock(EmailDeliveryService.class);
    private final UserRepository userRepository = mock(UserRepository.class);

    private final TrialService trialService = new TrialService(
            trialHistoryRepository,
            subscriptionRepository,
            planRepository,
            auditLogRepository,
            auditLogService,
            emailDeliveryService,
            userRepository
    );

    @Test
    void shouldStartTenDayTrialOnOrganisationApproval() {
        UUID orgId = UUID.randomUUID();
        Organisation org = mock(Organisation.class);
        when(org.getId()).thenReturn(orgId);
        when(org.getName()).thenReturn("Acme Corp");

        SubscriptionPlan trialPlan = mock(SubscriptionPlan.class);
        when(trialPlan.getId()).thenReturn(UUID.randomUUID());

        when(trialHistoryRepository.existsByOrganisationId(orgId)).thenReturn(false);
        when(trialHistoryRepository.existsByNormalizedEmailIgnoreCase("admin@acme.com")).thenReturn(false);
        when(trialHistoryRepository.existsByNormalizedOrgNameIgnoreCase("acme corp")).thenReturn(false);
        when(subscriptionRepository.findFirstByOrganisationIdAndStatusInOrderByCreatedAtDesc(orgId, List.of("ACTIVE", "TRIAL")))
                .thenReturn(Optional.empty());
        when(planRepository.findByCode("TRIAL_10D")).thenReturn(Optional.of(trialPlan));
        when(subscriptionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "super@trackora.ohotechn.com", "Super", UserRole.PLATFORM_SUPER_ADMIN);
        Optional<OrganisationSubscription> result = trialService.startTrialOnApproval(org, "admin@acme.com", admin);

        assertTrue(result.isPresent());
        assertEquals("TRIAL", result.get().getStatus());
        long days = ChronoUnit.DAYS.between(result.get().getTrialStartsAt(), result.get().getTrialEndsAt());
        assertEquals(10L, days);
    }

    @Test
    void shouldPreventDuplicateTrialForSameEmail() {
        UUID orgId = UUID.randomUUID();
        Organisation org = mock(Organisation.class);
        when(org.getId()).thenReturn(orgId);
        when(org.getName()).thenReturn("Acme Two");

        when(trialHistoryRepository.existsByOrganisationId(orgId)).thenReturn(false);
        when(trialHistoryRepository.existsByNormalizedEmailIgnoreCase("repeat@acme.com")).thenReturn(true);

        Optional<OrganisationSubscription> result = trialService.startTrialOnApproval(org, "repeat@acme.com", null);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectInvalidTrialExtensionDays() {
        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "super@trackora.ohotechn.com", "Super", UserRole.PLATFORM_SUPER_ADMIN);
        assertThrows(IllegalArgumentException.class, () -> trialService.extendTrial(UUID.randomUUID(), 45, "Too long", admin));
    }

    @Test
    void shouldExtendTrialAndUpdateHistory() {
        UUID orgId = UUID.randomUUID();
        Instant initialEnd = Instant.now().plus(2, ChronoUnit.DAYS);
        TrialHistory history = new TrialHistory(orgId, "admin@acme.com", "acme", Instant.now().minus(8, ChronoUnit.DAYS), initialEnd);
        OrganisationSubscription sub = new OrganisationSubscription(orgId, UUID.randomUUID());
        sub.setStatus("TRIAL");
        sub.setTrialEndsAt(initialEnd);

        when(trialHistoryRepository.findByOrganisationId(orgId)).thenReturn(Optional.of(history));
        when(subscriptionRepository.findFirstByOrganisationIdOrderByCreatedAtDesc(orgId)).thenReturn(Optional.of(sub));
        when(userRepository.findAllByOrganisationId(orgId)).thenReturn(List.of());

        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "super@trackora.ohotechn.com", "Super", UserRole.PLATFORM_SUPER_ADMIN);
        TrialHistory updated = trialService.extendTrial(orgId, 7, "Enterprise pilot", admin);

        assertEquals(7, updated.getExtendedDays());
        assertEquals("TRIAL", sub.getStatus());
    }
}
