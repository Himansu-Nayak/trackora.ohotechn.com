package com.ohotech.trackora.trackora_api.billing.service;

import com.ohotech.trackora.trackora_api.auth.service.EmailDeliveryService;
import com.ohotech.trackora.trackora_api.billing.entity.OrganisationSubscription;
import com.ohotech.trackora.trackora_api.billing.repository.BillingNotificationSentRepository;
import com.ohotech.trackora.trackora_api.billing.repository.OrganisationSubscriptionRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionAuditLogRepository;
import com.ohotech.trackora.trackora_api.identity.entity.User;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TrialAndExpirySchedulerTest {

    @Test
    void shouldExpireTrialAndSendIdempotentAlertOnlyOnceUsingFixedClock() {
        Instant fixedNow = Instant.parse("2026-12-29T10:00:00Z");
        Clock fixedClock = Clock.fixed(fixedNow, ZoneOffset.UTC);

        OrganisationSubscriptionRepository subRepo = mock(OrganisationSubscriptionRepository.class);
        SubscriptionAuditLogRepository auditRepo = mock(SubscriptionAuditLogRepository.class);
        BillingNotificationSentRepository notifRepo = mock(BillingNotificationSentRepository.class);
        UserRepository userRepo = mock(UserRepository.class);
        EmailDeliveryService emailService = mock(EmailDeliveryService.class);

        UUID orgId = UUID.randomUUID();
        OrganisationSubscription expiredTrial = new OrganisationSubscription(orgId, UUID.randomUUID());
        expiredTrial.setStatus("TRIAL");
        expiredTrial.setTrialEndsAt(fixedNow.minus(1, ChronoUnit.SECONDS));

        User orgAdmin = mock(User.class);
        when(orgAdmin.getEmail()).thenReturn("admin@acme.com");

        when(subRepo.findAllByStatusIn(List.of("TRIAL", "ACTIVE")))
                .thenReturn(List.of(expiredTrial))
                .thenReturn(List.of());
        when(notifRepo.existsByNotificationKey(anyString())).thenReturn(false);
        when(userRepo.findAllByOrganisationId(orgId)).thenReturn(List.of(orgAdmin));

        TrialAndExpiryScheduler scheduler = new TrialAndExpiryScheduler(
                subRepo, auditRepo, notifRepo, userRepo, emailService, fixedClock
        );

        scheduler.processExpirationsAndReminders();
        assertEquals("EXPIRED", expiredTrial.getStatus());
        assertNotNull(expiredTrial.getGraceEndsAt());
        verify(auditRepo, times(1)).save(any());
        verify(emailService, times(1)).sendNotificationEmail(anyString(), anyString(), anyString(), anyString());

        // Second scheduler run must be idempotent and not send duplicate alerts
        scheduler.processExpirationsAndReminders();
        verify(emailService, times(1)).sendNotificationEmail(anyString(), anyString(), anyString(), anyString());
    }
}
