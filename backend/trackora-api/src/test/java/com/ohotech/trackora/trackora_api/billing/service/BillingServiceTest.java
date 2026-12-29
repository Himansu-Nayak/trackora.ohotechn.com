package com.ohotech.trackora.trackora_api.billing.service;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.auth.service.EmailDeliveryService;
import com.ohotech.trackora.trackora_api.billing.entity.Invoice;
import com.ohotech.trackora.trackora_api.billing.entity.OrganisationSubscription;
import com.ohotech.trackora.trackora_api.billing.entity.PaymentRecord;
import com.ohotech.trackora.trackora_api.billing.entity.SubscriptionPlan;
import com.ohotech.trackora.trackora_api.billing.repository.InvoiceRepository;
import com.ohotech.trackora.trackora_api.billing.repository.OrganisationSubscriptionRepository;
import com.ohotech.trackora.trackora_api.billing.repository.PaymentRecordRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionAuditLogRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionPlanRepository;
import com.ohotech.trackora.trackora_api.common.exception.DuplicateResourceException;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.organisation.repository.OrganisationRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BillingServiceTest {

    private final SubscriptionPlanRepository planRepository = mock(SubscriptionPlanRepository.class);
    private final OrganisationSubscriptionRepository subscriptionRepository = mock(OrganisationSubscriptionRepository.class);
    private final InvoiceRepository invoiceRepository = mock(InvoiceRepository.class);
    private final PaymentRecordRepository paymentRepository = mock(PaymentRecordRepository.class);
    private final PaymentGatewayAdapter gatewayAdapter = mock(PaymentGatewayAdapter.class);
    private final BillingService billingService = new BillingService(
            planRepository,
            subscriptionRepository,
            invoiceRepository,
            paymentRepository,
            mock(AuditLogService.class),
            mock(EmailDeliveryService.class),
            mock(SubscriptionAuditLogRepository.class),
            mock(OrganisationRepository.class),
            mock(UserRepository.class),
            gatewayAdapter
    );

    @Test
    void shouldCalculateExactGstForOneYearPlan() {
        var gst = billingService.calculateGst(new BigDecimal("2000.00"), new BigDecimal("18.00"));
        assertEquals(new BigDecimal("2000.00"), gst.subtotalInr());
        assertEquals(new BigDecimal("360.00"), gst.gstAmountInr());
        assertEquals(new BigDecimal("2360.00"), gst.totalInr());
        assertEquals(200000L, gst.subtotalPaise());
        assertEquals(36000L, gst.gstPaise());
        assertEquals(236000L, gst.totalPaise());
    }

    @Test
    void shouldCalculateExactGstForFivePlusOneYearPlan() {
        var gst = billingService.calculateGst(new BigDecimal("10000.00"), new BigDecimal("18.00"));
        assertEquals(new BigDecimal("10000.00"), gst.subtotalInr());
        assertEquals(new BigDecimal("1800.00"), gst.gstAmountInr());
        assertEquals(new BigDecimal("11800.00"), gst.totalInr());
        assertEquals(1000000L, gst.subtotalPaise());
        assertEquals(180000L, gst.gstPaise());
        assertEquals(1180000L, gst.totalPaise());
    }

    @Test
    void shouldRejectDuplicatePaymentOnAlreadyPaidInvoice() {
        UUID orgId = UUID.randomUUID();
        UUID invoiceId = UUID.randomUUID();
        Invoice paidInvoice = new Invoice(
                "TRK-INV-1", orgId, UUID.randomUUID(),
                new BigDecimal("2000.00"), new BigDecimal("18.00"),
                new BigDecimal("360.00"), new BigDecimal("2360.00")
        );
        paidInvoice.markPaid();
        when(invoiceRepository.findByIdAndOrganisationId(invoiceId, orgId)).thenReturn(Optional.of(paidInvoice));

        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), orgId, "a@acme.com", "Admin", UserRole.ORG_ADMIN);

        assertThrows(
                DuplicateResourceException.class,
                () -> billingService.recordPayment(orgId, invoiceId, "UPI", "VERIFIED", "TXN-2", admin)
        );
    }

    @Test
    void shouldRejectWebhookWithUnknownOrderWrongCurrencyOrWrongAmount() {
        when(paymentRepository.findByGatewayOrderId("trk_unknown")).thenReturn(Optional.empty());
        assertThrows(
                ResourceNotFoundException.class,
                () -> billingService.processCashfreeWebhook(Map.of(
                        "type", "PAYMENT_SUCCESS_WEBHOOK",
                        "data", Map.of("order", Map.of("order_id", "trk_unknown", "order_amount", 2360.00, "order_currency", "INR"))
                ))
        );

        UUID orgId = UUID.randomUUID();
        UUID invId = UUID.randomUUID();
        PaymentRecord rec = new PaymentRecord(invId, orgId, new BigDecimal("2360.00"), "CASHFREE", "CREATED", "trk_1", null);
        Invoice inv = new Invoice("TRK-INV-2", orgId, UUID.randomUUID(), new BigDecimal("2000.00"), new BigDecimal("18.00"), new BigDecimal("360.00"), new BigDecimal("2360.00"));
        when(paymentRepository.findByGatewayOrderId("trk_1")).thenReturn(Optional.of(rec));
        when(invoiceRepository.findByIdAndOrganisationId(invId, orgId)).thenReturn(Optional.of(inv));

        assertThrows(
                IllegalArgumentException.class,
                () -> billingService.processCashfreeWebhook(Map.of(
                        "type", "PAYMENT_SUCCESS_WEBHOOK",
                        "data", Map.of("order", Map.of("order_id", "trk_1", "order_amount", 2360.00, "order_currency", "USD"))
                ))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> billingService.processCashfreeWebhook(Map.of(
                        "type", "PAYMENT_SUCCESS_WEBHOOK",
                        "data", Map.of("order", Map.of("order_id", "trk_1", "order_amount", 100.00, "order_currency", "INR"))
                ))
        );
    }

    @Test
    void shouldVerifyServerSideAndActivateSubscriptionOnceOnCashfreeSuccessWebhook() {
        UUID orgId = UUID.randomUUID();
        UUID invId = UUID.randomUUID();
        UUID subId = UUID.randomUUID();
        UUID planId = UUID.randomUUID();

        PaymentRecord rec = new PaymentRecord(invId, orgId, new BigDecimal("2360.00"), "CASHFREE", "CREATED", "trk_ok", null);
        Invoice inv = new Invoice("TRK-INV-OK", orgId, subId, new BigDecimal("2000.00"), new BigDecimal("18.00"), new BigDecimal("360.00"), new BigDecimal("2360.00"));
        OrganisationSubscription sub = new OrganisationSubscription(orgId, planId);
        SubscriptionPlan plan = mock(SubscriptionPlan.class);
        when(plan.getName()).thenReturn("Annual Protection");
        when(plan.getTotalValidityYears()).thenReturn(1);
        when(plan.getPaidYears()).thenReturn(1);
        when(plan.getBonusYears()).thenReturn(0);

        when(paymentRepository.findByGatewayOrderId("trk_ok")).thenReturn(Optional.of(rec));
        when(invoiceRepository.findByIdAndOrganisationId(invId, orgId)).thenReturn(Optional.of(inv));
        when(subscriptionRepository.findById(subId)).thenReturn(Optional.of(sub));
        when(subscriptionRepository.findAllByOrganisationIdOrderByCreatedAtDesc(orgId)).thenReturn(List.of());
        when(planRepository.findById(planId)).thenReturn(Optional.of(plan));
        when(gatewayAdapter.isConfigured()).thenReturn(true);
        when(gatewayAdapter.fetchOrderStatus("trk_ok")).thenReturn(
                new PaymentGatewayAdapter.GatewayOrderStatusResult(true, "trk_ok", "PAID", new BigDecimal("2360.00"), "INR", "cf_1", "OK")
        );
        when(paymentRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        var res = billingService.processCashfreeWebhook(Map.of(
                "type", "PAYMENT_SUCCESS_WEBHOOK",
                "data", Map.of(
                        "order", Map.of("order_id", "trk_ok", "order_amount", 2360.00, "order_currency", "INR"),
                        "payment", Map.of("cf_payment_id", "cf_pay_123")
                )
        ));
        assertEquals("VERIFIED_AND_ACTIVATED", res.get("status"));
        assertEquals("VERIFIED", rec.getPaymentState());
        assertEquals("ACTIVE", sub.getStatus());

        // Replay / duplicate webhook must return ALREADY_VERIFIED without double activation
        var dup = billingService.processCashfreeWebhook(Map.of(
                "type", "PAYMENT_SUCCESS_WEBHOOK",
                "data", Map.of("order", Map.of("order_id", "trk_ok", "order_amount", 2360.00, "order_currency", "INR"))
        ));
        assertEquals("ALREADY_VERIFIED", dup.get("status"));
    }

    @Test
    void shouldHandleFailedAndRefundWebhooksWithoutActivatingSubscription() {
        UUID orgId = UUID.randomUUID();
        UUID invId = UUID.randomUUID();
        UUID subId = UUID.randomUUID();

        PaymentRecord rec = new PaymentRecord(invId, orgId, new BigDecimal("2360.00"), "CASHFREE", "CREATED", "trk_fail", null);
        rec.setAmountPaise(236000L);
        Invoice inv = new Invoice("TRK-INV-FAIL", orgId, subId, new BigDecimal("2000.00"), new BigDecimal("18.00"), new BigDecimal("360.00"), new BigDecimal("2360.00"));

        when(paymentRepository.findByGatewayOrderId("trk_fail")).thenReturn(Optional.of(rec));
        when(invoiceRepository.findByIdAndOrganisationId(invId, orgId)).thenReturn(Optional.of(inv));
        when(paymentRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        var failed = billingService.processCashfreeWebhook(Map.of(
                "type", "PAYMENT_FAILED_WEBHOOK",
                "data", Map.of("order", Map.of("order_id", "trk_fail"))
        ));
        assertEquals("FAILED_RECORDED", failed.get("status"));
        assertEquals("FAILED", rec.getPaymentState());

        var refund = billingService.processCashfreeWebhook(Map.of(
                "type", "REFUND_STATUS_WEBHOOK",
                "data", Map.of(
                        "order", Map.of("order_id", "trk_fail"),
                        "refund", Map.of("refund_status", "SUCCESS", "refund_amount", 2360.00)
                )
        ));
        assertEquals("REFUND_RECORDED", refund.get("status"));
        assertEquals("REFUNDED", rec.getPaymentState());
        assertEquals(236000L, rec.getRefundedPaise());
    }

    @Test
    void shouldRejectTenantSelfMarkingPaymentVerified() {
        UUID orgId = UUID.randomUUID();
        UUID invoiceId = UUID.randomUUID();
        Invoice unpaidInvoice = new Invoice(
                "TRK-INV-UNPAID", orgId, UUID.randomUUID(),
                new BigDecimal("2000.00"), new BigDecimal("18.00"),
                new BigDecimal("360.00"), new BigDecimal("2360.00")
        );
        when(invoiceRepository.findByIdAndOrganisationId(invoiceId, orgId)).thenReturn(Optional.of(unpaidInvoice));
        TrackoraPrincipal orgAdmin = new TrackoraPrincipal(UUID.randomUUID(), orgId, "a@acme.com", "Admin", UserRole.ORG_ADMIN);

        assertThrows(
                UnauthorizedException.class,
                () -> billingService.recordPayment(orgId, invoiceId, "UPI", "VERIFIED", "TXN-FAKE", orgAdmin)
        );
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void shouldHandleExpiredAndCancelledWebhooksWithoutOverwritingVerified() {
        UUID orgId = UUID.randomUUID();
        UUID invId = UUID.randomUUID();
        PaymentRecord rec = new PaymentRecord(invId, orgId, new BigDecimal("2360.00"), "CASHFREE", "CREATED", "trk_exp2", null);
        Invoice inv = new Invoice("TRK-INV-EXP", orgId, UUID.randomUUID(), new BigDecimal("2000.00"), new BigDecimal("18.00"), new BigDecimal("360.00"), new BigDecimal("2360.00"));

        when(paymentRepository.findByGatewayOrderId("trk_exp2")).thenReturn(Optional.of(rec));
        when(invoiceRepository.findByIdAndOrganisationId(invId, orgId)).thenReturn(Optional.of(inv));
        when(paymentRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        var expired = billingService.processCashfreeWebhook(Map.of(
                "type", "PAYMENT_EXPIRED_WEBHOOK",
                "data", Map.of("order", Map.of("order_id", "trk_exp2"))
        ));
        assertEquals("EXPIRED_RECORDED", expired.get("status"));
        assertEquals("EXPIRED", rec.getPaymentState());

        // Stale FAILED/CANCELLED event must never overwrite an already VERIFIED payment
        PaymentRecord verified = new PaymentRecord(invId, orgId, new BigDecimal("2360.00"), "CASHFREE", "VERIFIED", "trk_ver", null);
        when(paymentRepository.findByGatewayOrderId("trk_ver")).thenReturn(Optional.of(verified));
        var cancelled = billingService.processCashfreeWebhook(Map.of(
                "type", "PAYMENT_CANCELLED_WEBHOOK",
                "data", Map.of("order", Map.of("order_id", "trk_ver"))
        ));
        assertEquals("CANCELLED_RECORDED", cancelled.get("status"));
        assertEquals("VERIFIED", verified.getPaymentState());
    }

    @Test
    void shouldRejectRefundForUnverifiedPayment() {
        UUID paymentId = UUID.randomUUID();
        PaymentRecord unverified = new PaymentRecord(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("2360.00"), "CASHFREE", "CREATED", "trk_unv", null);
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(unverified));
        TrackoraPrincipal superAdmin = new TrackoraPrincipal(UUID.randomUUID(), null, "super@ohotech.com", "Super", UserRole.PLATFORM_SUPER_ADMIN);

        assertThrows(
                IllegalStateException.class,
                () -> billingService.initiateAdminRefund(paymentId, null, "Test", superAdmin)
        );
    }

    @Test
    void shouldExecuteGatewayRefundAccumulatePartialAndRejectOverRefund() {
        UUID orgId = UUID.randomUUID();
        UUID paymentId = UUID.randomUUID();
        PaymentRecord verified = new PaymentRecord(UUID.randomUUID(), orgId, new BigDecimal("2360.00"), "CASHFREE", "VERIFIED", "trk_ref1", null);
        verified.setAmountPaise(236000L);
        verified.setGatewayOrderId("trk_ref1");

        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(verified));
        when(paymentRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(gatewayAdapter.isConfigured()).thenReturn(true);
        when(gatewayAdapter.initiateRefund(eq("trk_ref1"), any(), eq(100000L), any()))
                .thenReturn(new PaymentGatewayAdapter.GatewayRefundResult(true, "SUCCESS", "cf_ref_1", "Partial refund ok"));
        when(gatewayAdapter.initiateRefund(eq("trk_ref1"), any(), eq(136000L), any()))
                .thenReturn(new PaymentGatewayAdapter.GatewayRefundResult(true, "SUCCESS", "cf_ref_2", "Remaining refund ok"));

        TrackoraPrincipal superAdmin = new TrackoraPrincipal(UUID.randomUUID(), null, "super@ohotech.com", "Super", UserRole.PLATFORM_SUPER_ADMIN);

        var first = billingService.initiateAdminRefund(paymentId, 100000L, "Partial", superAdmin);
        assertEquals("PARTIALLY_REFUNDED", first.getPaymentState());
        assertEquals(100000L, first.getRefundedPaise());

        // Requesting more than remaining 136000L caps to remaining 136000L and transitions to REFUNDED
        var second = billingService.initiateAdminRefund(paymentId, 500000L, "Final", superAdmin);
        assertEquals("REFUNDED", second.getPaymentState());
        assertEquals(236000L, second.getRefundedPaise());

        // Further refund on REFUNDED payment must be rejected
        assertThrows(
                IllegalStateException.class,
                () -> billingService.initiateAdminRefund(paymentId, 1000L, "Extra", superAdmin)
        );
    }

    @Test
    void shouldNotMarkRefundedWhenGatewayRefundFails() {
        UUID paymentId = UUID.randomUUID();
        PaymentRecord verified = new PaymentRecord(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("2360.00"), "CASHFREE", "VERIFIED", "trk_ref_fail", null);
        verified.setAmountPaise(236000L);
        verified.setGatewayOrderId("trk_ref_fail");

        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(verified));
        when(gatewayAdapter.isConfigured()).thenReturn(true);
        when(gatewayAdapter.initiateRefund(eq("trk_ref_fail"), any(), eq(236000L), any()))
                .thenReturn(new PaymentGatewayAdapter.GatewayRefundResult(false, "HTTP_502", null, "Gateway error"));

        TrackoraPrincipal superAdmin = new TrackoraPrincipal(UUID.randomUUID(), null, "super@ohotech.com", "Super", UserRole.PLATFORM_SUPER_ADMIN);
        assertThrows(
                IllegalStateException.class,
                () -> billingService.initiateAdminRefund(paymentId, null, "Fail test", superAdmin)
        );
        assertEquals("VERIFIED", verified.getPaymentState());
        assertEquals(0L, verified.getRefundedPaise());
    }
}
