package com.ohotech.trackora.trackora_api.billing.service;

import com.ohotech.trackora.trackora_api.billing.entity.OrganisationSubscription;
import com.ohotech.trackora.trackora_api.billing.entity.SubscriptionPlan;
import com.ohotech.trackora.trackora_api.billing.repository.OrganisationSubscriptionRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionPlanRepository;
import com.ohotech.trackora.trackora_api.common.exception.SubscriptionRequiredException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SubscriptionEntitlementServiceTest {

    private final OrganisationSubscriptionRepository subscriptionRepository = mock(OrganisationSubscriptionRepository.class);
    private final SubscriptionPlanRepository planRepository = mock(SubscriptionPlanRepository.class);
    private final SubscriptionEntitlementService entitlementService =
            new SubscriptionEntitlementService(subscriptionRepository, planRepository);

    @Test
    void shouldGrantEntitlementForActiveTrial() {
        UUID orgId = UUID.randomUUID();
        UUID planId = UUID.randomUUID();
        OrganisationSubscription sub = new OrganisationSubscription(orgId, planId);
        sub.setStatus("TRIAL");
        sub.setTrialEndsAt(Instant.now().plus(5, ChronoUnit.DAYS));

        SubscriptionPlan plan = mock(SubscriptionPlan.class);
        when(plan.getCode()).thenReturn("TRIAL_10D");
        when(plan.getName()).thenReturn("10-Day Enterprise Trial");
        when(plan.isAntivirusIncluded()).thenReturn(true);
        when(plan.getMaxUsers()).thenReturn(25);
        when(plan.getMaxDevices()).thenReturn(50);

        when(subscriptionRepository.findFirstByOrganisationIdAndStatusInOrderByCreatedAtDesc(orgId, List.of("ACTIVE", "TRIAL")))
                .thenReturn(Optional.of(sub));
        when(planRepository.findById(planId)).thenReturn(Optional.of(plan));

        var snapshot = entitlementService.requireActiveEntitlement(orgId);
        assertTrue(snapshot.entitled());
        assertTrue(snapshot.readEntitled());
        assertFalse(snapshot.inGracePeriod());
        assertEquals("TRIAL", snapshot.status());
        assertTrue(snapshot.antivirusIncluded());
    }

    @Test
    void shouldAllowReadOnlyGraceForThreeDaysAfterExpiryThenBlockReads() {
        UUID orgId = UUID.randomUUID();
        UUID planId = UUID.randomUUID();
        OrganisationSubscription sub = new OrganisationSubscription(orgId, planId);
        sub.setStatus("TRIAL");
        sub.setTrialEndsAt(Instant.now().minus(1, ChronoUnit.DAYS));

        when(subscriptionRepository.findFirstByOrganisationIdAndStatusInOrderByCreatedAtDesc(orgId, List.of("ACTIVE", "TRIAL")))
                .thenReturn(Optional.of(sub));
        when(planRepository.findById(planId)).thenReturn(Optional.empty());

        var graceSnapshot = entitlementService.getEntitlementSnapshot(orgId);
        assertFalse(graceSnapshot.entitled());
        assertTrue(graceSnapshot.readEntitled());
        assertTrue(graceSnapshot.inGracePeriod());
        assertEquals("GRACE_READ_ONLY", graceSnapshot.status());

        // Read allowed during 3-day grace, writes blocked
        entitlementService.requireReadEntitlement(orgId);
        assertThrows(SubscriptionRequiredException.class, () -> entitlementService.requireActiveEntitlement(orgId));

        // After 3-day grace (4 days expired), both writes and paid module reads are blocked
        sub.setTrialEndsAt(Instant.now().minus(4, ChronoUnit.DAYS));
        var expiredSnapshot = entitlementService.getEntitlementSnapshot(orgId);
        assertFalse(expiredSnapshot.entitled());
        assertFalse(expiredSnapshot.readEntitled());
        assertEquals("EXPIRED", expiredSnapshot.status());
        assertThrows(SubscriptionRequiredException.class, () -> entitlementService.requireReadEntitlement(orgId));
    }

    @Test
    void shouldBlockWhenUserQuotaExceeded() {
        UUID orgId = UUID.randomUUID();
        UUID planId = UUID.randomUUID();
        OrganisationSubscription sub = new OrganisationSubscription(orgId, planId);
        sub.setStatus("ACTIVE");
        sub.setExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS));

        SubscriptionPlan plan = mock(SubscriptionPlan.class);
        when(plan.getMaxUsers()).thenReturn(25);
        when(plan.getMaxDevices()).thenReturn(50);

        when(subscriptionRepository.findFirstByOrganisationIdAndStatusInOrderByCreatedAtDesc(orgId, List.of("ACTIVE", "TRIAL")))
                .thenReturn(Optional.of(sub));
        when(planRepository.findById(planId)).thenReturn(Optional.of(plan));

        assertThrows(SubscriptionRequiredException.class, () -> entitlementService.checkUserQuota(orgId, 25));
    }
}
