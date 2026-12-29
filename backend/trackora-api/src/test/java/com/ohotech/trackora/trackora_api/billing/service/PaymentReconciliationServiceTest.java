package com.ohotech.trackora.trackora_api.billing.service;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.billing.entity.Invoice;
import com.ohotech.trackora.trackora_api.billing.entity.PaymentRecord;
import com.ohotech.trackora.trackora_api.billing.repository.InvoiceRepository;
import com.ohotech.trackora.trackora_api.billing.repository.PaymentRecordRepository;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PaymentReconciliationServiceTest {

    @Test
    void shouldReconcilePaidOrderAndDetectDiscrepancies() {
        PaymentRecordRepository paymentRepo = mock(PaymentRecordRepository.class);
        InvoiceRepository invoiceRepo = mock(InvoiceRepository.class);
        PaymentGatewayAdapter gateway = mock(PaymentGatewayAdapter.class);
        BillingService billingService = mock(BillingService.class);
        AuditLogService auditLogService = mock(AuditLogService.class);

        PaymentReconciliationService service = new PaymentReconciliationService(
                paymentRepo, invoiceRepo, gateway, billingService, auditLogService
        );

        UUID orgId = UUID.randomUUID();
        UUID invPaidId = UUID.randomUUID();
        UUID invMismatchId = UUID.randomUUID();
        UUID invExpiredId = UUID.randomUUID();

        PaymentRecord paidPending = new PaymentRecord(invPaidId, orgId, new BigDecimal("2360.00"), "CASHFREE", "CREATED", "trk_paid", null);
        paidPending.setGatewayOrderId("trk_paid");
        Invoice invPaid = new Invoice("TRK-INV-10", orgId, UUID.randomUUID(), new BigDecimal("2000.00"), new BigDecimal("18.00"), new BigDecimal("360.00"), new BigDecimal("2360.00"));

        PaymentRecord mismatchPending = new PaymentRecord(invMismatchId, orgId, new BigDecimal("2360.00"), "CASHFREE", "PENDING", "trk_mis", null);
        mismatchPending.setGatewayOrderId("trk_mis");
        Invoice invMismatch = new Invoice("TRK-INV-11", orgId, UUID.randomUUID(), new BigDecimal("2000.00"), new BigDecimal("18.00"), new BigDecimal("360.00"), new BigDecimal("2360.00"));

        PaymentRecord expiredPending = new PaymentRecord(invExpiredId, orgId, new BigDecimal("2360.00"), "CASHFREE", "CREATED", "trk_exp", null);
        expiredPending.setGatewayOrderId("trk_exp");
        Invoice invExpired = new Invoice("TRK-INV-12", orgId, UUID.randomUUID(), new BigDecimal("2000.00"), new BigDecimal("18.00"), new BigDecimal("360.00"), new BigDecimal("2360.00"));

        when(paymentRepo.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(paidPending, mismatchPending, expiredPending));
        when(gateway.isConfigured()).thenReturn(true);

        when(invoiceRepo.findByIdAndOrganisationId(invPaidId, orgId)).thenReturn(Optional.of(invPaid));
        when(invoiceRepo.findByIdAndOrganisationId(invMismatchId, orgId)).thenReturn(Optional.of(invMismatch));
        when(invoiceRepo.findByIdAndOrganisationId(invExpiredId, orgId)).thenReturn(Optional.of(invExpired));

        when(gateway.fetchOrderStatus("trk_paid")).thenReturn(
                new PaymentGatewayAdapter.GatewayOrderStatusResult(true, "trk_paid", "PAID", new BigDecimal("2360.00"), "INR", "cf_pay_1", "OK")
        );
        when(gateway.fetchOrderStatus("trk_mis")).thenReturn(
                new PaymentGatewayAdapter.GatewayOrderStatusResult(true, "trk_mis", "PAID", new BigDecimal("100.00"), "INR", "cf_pay_2", "OK")
        );
        when(gateway.fetchOrderStatus("trk_exp")).thenReturn(
                new PaymentGatewayAdapter.GatewayOrderStatusResult(true, "trk_exp", "EXPIRED", new BigDecimal("2360.00"), "INR", null, "EXPIRED")
        );

        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "super@ohotech.com", "Super", UserRole.PLATFORM_SUPER_ADMIN);
        var result = service.reconcilePendingPayments(admin);

        assertEquals(3, result.inspectedCount());
        assertEquals(1, result.verifiedCount());
        assertEquals(1, result.discrepancyCount());
        verify(billingService).verifyAndActivateFromReconciliation(paidPending, invPaid, "cf_pay_1", admin);
        verify(billingService, never()).verifyAndActivateFromReconciliation(eq(mismatchPending), any(), any(), any());
        verify(auditLogService).record(eq(orgId), any(), any(), eq("PAYMENT_RECONCILIATION_DISCREPANCY"), eq("PAYMENT"), any(), any());
        assertEquals("EXPIRED", expiredPending.getPaymentState());
    }

    @Test
    void shouldDetectCurrencyMismatchAndNeverOverwriteFinalStates() {
        PaymentRecordRepository paymentRepo = mock(PaymentRecordRepository.class);
        InvoiceRepository invoiceRepo = mock(InvoiceRepository.class);
        PaymentGatewayAdapter gateway = mock(PaymentGatewayAdapter.class);
        BillingService billingService = mock(BillingService.class);
        AuditLogService auditLogService = mock(AuditLogService.class);

        PaymentReconciliationService service = new PaymentReconciliationService(
                paymentRepo, invoiceRepo, gateway, billingService, auditLogService
        );

        UUID orgId = UUID.randomUUID();
        UUID invId = UUID.randomUUID();
        UUID verId = UUID.randomUUID();
        UUID curId = UUID.randomUUID();

        PaymentRecord alreadyVerified = new PaymentRecord(invId, orgId, new BigDecimal("2360.00"), "CASHFREE", "VERIFIED", "trk_done", null);
        alreadyVerified.setGatewayOrderId("trk_done");

        PaymentRecord currencyMismatch = new PaymentRecord(invId, orgId, new BigDecimal("2360.00"), "CASHFREE", "PENDING", "trk_usd", null);
        currencyMismatch.setGatewayOrderId("trk_usd");

        Invoice inv = new Invoice("TRK-INV-20", orgId, UUID.randomUUID(), new BigDecimal("2000.00"), new BigDecimal("18.00"), new BigDecimal("360.00"), new BigDecimal("2360.00"));
        when(paymentRepo.findById(verId)).thenReturn(Optional.of(alreadyVerified));
        when(paymentRepo.findById(curId)).thenReturn(Optional.of(currencyMismatch));
        when(gateway.isConfigured()).thenReturn(true);
        when(invoiceRepo.findByIdAndOrganisationId(invId, orgId)).thenReturn(Optional.of(inv));
        when(gateway.fetchOrderStatus("trk_usd")).thenReturn(
                new PaymentGatewayAdapter.GatewayOrderStatusResult(true, "trk_usd", "PAID", new BigDecimal("2360.00"), "USD", "cf_usd", "OK")
        );

        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "super@ohotech.com", "Super", UserRole.PLATFORM_SUPER_ADMIN);
        var finalRes = service.reconcileSinglePayment(verId, admin);
        assertEquals("ALREADY_FINAL", finalRes.outcome());
        assertEquals("VERIFIED", alreadyVerified.getPaymentState());

        var curRes = service.reconcileSinglePayment(curId, admin);
        assertEquals("DISCREPANCY_CURRENCY", curRes.outcome());
        verify(billingService, never()).verifyAndActivateFromReconciliation(eq(currencyMismatch), any(), any(), any());
    }
}
