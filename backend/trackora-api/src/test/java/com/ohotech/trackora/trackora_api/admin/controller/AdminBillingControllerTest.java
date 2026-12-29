package com.ohotech.trackora.trackora_api.admin.controller;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.billing.entity.PaymentRecord;
import com.ohotech.trackora.trackora_api.billing.repository.OrganisationSubscriptionRepository;
import com.ohotech.trackora.trackora_api.billing.repository.PaymentRecordRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionAuditLogRepository;
import com.ohotech.trackora.trackora_api.billing.repository.TrialHistoryRepository;
import com.ohotech.trackora.trackora_api.billing.service.TrialService;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminBillingControllerTest {

    private final OrganisationSubscriptionRepository subscriptionRepository = mock(OrganisationSubscriptionRepository.class);
    private final PaymentRecordRepository paymentRepository = mock(PaymentRecordRepository.class);
    private final AdminBillingController controller = new AdminBillingController(
            subscriptionRepository,
            paymentRepository,
            mock(TrialHistoryRepository.class),
            mock(SubscriptionAuditLogRepository.class),
            mock(TrialService.class),
            mock(AuditLogService.class)
    );

    @Test
    void shouldRejectNonPlatformAdminFromRevenueEndpoint() {
        TrackoraPrincipal orgAdmin = new TrackoraPrincipal(UUID.randomUUID(), UUID.randomUUID(), "org@acme.com", "Org Admin", UserRole.ORG_ADMIN);
        assertThrows(UnauthorizedException.class, () -> controller.getRevenueSummary(orgAdmin));
    }

    @Test
    void shouldComputeVerifiedRevenueSummaryForSuperAdmin() {
        TrackoraPrincipal superAdmin = new TrackoraPrincipal(UUID.randomUUID(), null, "super@trackora.ohotechn.com", "Super", UserRole.PLATFORM_SUPER_ADMIN);

        PaymentRecord verified = new PaymentRecord(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("2360.00"), "UPI", "VERIFIED", "TXN-1", UUID.randomUUID());
        verified.setAmountPaise(236000L);
        PaymentRecord failed = new PaymentRecord(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("11800.00"), "CARD", "FAILED", "TXN-2", UUID.randomUUID());
        failed.setAmountPaise(1180000L);

        when(paymentRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(verified, failed));
        when(subscriptionRepository.countByStatus("TRIAL")).thenReturn(3L);
        when(subscriptionRepository.countByStatus("ACTIVE")).thenReturn(2L);
        when(subscriptionRepository.countByStatus("EXPIRED")).thenReturn(1L);
        when(subscriptionRepository.countByStatus("SUSPENDED")).thenReturn(0L);

        var summary = controller.getRevenueSummary(superAdmin);
        assertEquals(236000L, summary.totalVerifiedPaise());
        assertEquals(3L, summary.activeTrials());
        assertEquals(1L, summary.verifiedPaymentCount());
        assertEquals(1L, summary.failedPaymentCount());
    }
}
