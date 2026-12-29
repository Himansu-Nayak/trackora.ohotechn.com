package com.ohotech.trackora.trackora_api.billing.service;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.billing.entity.Invoice;
import com.ohotech.trackora.trackora_api.billing.entity.PaymentRecord;
import com.ohotech.trackora.trackora_api.billing.repository.InvoiceRepository;
import com.ohotech.trackora.trackora_api.billing.repository.PaymentRecordRepository;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentReconciliationService {

    private final PaymentRecordRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentGatewayAdapter paymentGatewayAdapter;
    private final BillingService billingService;
    private final AuditLogService auditLogService;

    public PaymentReconciliationService(
            PaymentRecordRepository paymentRepository,
            InvoiceRepository invoiceRepository,
            PaymentGatewayAdapter paymentGatewayAdapter,
            BillingService billingService,
            AuditLogService auditLogService
    ) {
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentGatewayAdapter = paymentGatewayAdapter;
        this.billingService = billingService;
        this.auditLogService = auditLogService;
    }

    @Scheduled(fixedDelayString = "${trackora.payment.reconciliation-interval-ms:300000}")
    @Transactional
    public void scheduledReconcilePendingPayments() {
        if (!paymentGatewayAdapter.isConfigured()) {
            return;
        }
        reconcilePendingPayments(null);
    }

    @Transactional
    public ReconciliationBatchResult reconcilePendingPayments(TrackoraPrincipal actor) {
        List<PaymentRecord> all = paymentRepository.findAllByOrderByCreatedAtDesc();
        List<ReconciliationItemResult> items = new ArrayList<>();
        int verifiedCount = 0;
        int discrepancyCount = 0;

        for (PaymentRecord payment : all) {
            if (!"CREATED".equals(payment.getPaymentState()) && !"PENDING".equals(payment.getPaymentState())) {
                continue;
            }
            if (payment.getGatewayOrderId() == null || payment.getGatewayOrderId().isBlank()) {
                continue;
            }
            ReconciliationItemResult item = reconcilePaymentRecord(payment, actor);
            items.add(item);
            if ("RECONCILED_VERIFIED".equals(item.outcome())) {
                verifiedCount++;
            } else if (item.outcome().startsWith("DISCREPANCY_")) {
                discrepancyCount++;
            }
        }
        return new ReconciliationBatchResult(items.size(), verifiedCount, discrepancyCount, items);
    }

    @Transactional
    public ReconciliationItemResult reconcileSinglePayment(UUID paymentId, TrackoraPrincipal actor) {
        PaymentRecord payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found."));
        return reconcilePaymentRecord(payment, actor);
    }

    private ReconciliationItemResult reconcilePaymentRecord(PaymentRecord payment, TrackoraPrincipal actor) {
        if ("VERIFIED".equals(payment.getPaymentState()) || "REFUNDED".equals(payment.getPaymentState())) {
            return new ReconciliationItemResult(payment.getId(), payment.getGatewayOrderId(), payment.getPaymentState(), "ALREADY_FINAL", "No reconciliation needed.");
        }
        if (!paymentGatewayAdapter.isConfigured()) {
            return new ReconciliationItemResult(payment.getId(), payment.getGatewayOrderId(), payment.getPaymentState(), "BLOCKED_UNCONFIGURED", "Payment gateway credentials are not configured.");
        }
        Invoice invoice = invoiceRepository.findByIdAndOrganisationId(payment.getInvoiceId(), payment.getOrganisationId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found for payment."));

        PaymentGatewayAdapter.GatewayOrderStatusResult remote = paymentGatewayAdapter.fetchOrderStatus(payment.getGatewayOrderId());
        if (!remote.found()) {
            return new ReconciliationItemResult(payment.getId(), payment.getGatewayOrderId(), payment.getPaymentState(), "GATEWAY_LOOKUP_FAILED", remote.message());
        }

        if ("PAID".equalsIgnoreCase(remote.orderStatus())) {
            if (remote.orderCurrency() != null && !"INR".equalsIgnoreCase(remote.orderCurrency())) {
                auditDiscrepancy(payment, actor, "CURRENCY_MISMATCH: " + remote.orderCurrency());
                return new ReconciliationItemResult(payment.getId(), payment.getGatewayOrderId(), payment.getPaymentState(), "DISCREPANCY_CURRENCY", "Gateway currency mismatch: " + remote.orderCurrency());
            }
            if (remote.orderAmount() == null || remote.orderAmount().setScale(2, RoundingMode.HALF_UP)
                    .compareTo(invoice.getTotalInr().setScale(2, RoundingMode.HALF_UP)) != 0) {
                auditDiscrepancy(payment, actor, "AMOUNT_MISMATCH: expected " + invoice.getTotalInr() + ", got " + remote.orderAmount());
                return new ReconciliationItemResult(payment.getId(), payment.getGatewayOrderId(), payment.getPaymentState(), "DISCREPANCY_AMOUNT", "Gateway amount mismatch.");
            }
            billingService.verifyAndActivateFromReconciliation(payment, invoice, remote.cfPaymentId(), actor);
            return new ReconciliationItemResult(payment.getId(), payment.getGatewayOrderId(), "VERIFIED", "RECONCILED_VERIFIED", "Verified via Cashfree order lookup and subscription activated.");
        }

        if ("EXPIRED".equalsIgnoreCase(remote.orderStatus())) {
            payment.setPaymentState("EXPIRED");
            payment.setFailureReason("RECONCILED_EXPIRED");
            paymentRepository.save(payment);
            return new ReconciliationItemResult(payment.getId(), payment.getGatewayOrderId(), "EXPIRED", "RECONCILED_EXPIRED", "Order expired on Cashfree.");
        }

        if ("TERMINATED".equalsIgnoreCase(remote.orderStatus())) {
            payment.setPaymentState("CANCELLED");
            payment.setFailureReason("RECONCILED_TERMINATED");
            paymentRepository.save(payment);
            return new ReconciliationItemResult(payment.getId(), payment.getGatewayOrderId(), "CANCELLED", "RECONCILED_CANCELLED", "Order terminated on Cashfree.");
        }

        return new ReconciliationItemResult(payment.getId(), payment.getGatewayOrderId(), payment.getPaymentState(), "STILL_PENDING", "Gateway status: " + remote.orderStatus());
    }

    private void auditDiscrepancy(PaymentRecord payment, TrackoraPrincipal actor, String detail) {
        if (auditLogService != null) {
            auditLogService.record(
                    payment.getOrganisationId(),
                    actor != null ? actor.userId() : null,
                    actor != null ? actor.email() : "reconciliation",
                    "PAYMENT_RECONCILIATION_DISCREPANCY",
                    "PAYMENT",
                    payment.getId() != null ? payment.getId().toString() : payment.getGatewayOrderId(),
                    detail
            );
        }
    }

    public record ReconciliationItemResult(
            UUID paymentId,
            String gatewayOrderId,
            String currentPaymentState,
            String outcome,
            String message
    ) {
    }

    public record ReconciliationBatchResult(
            int inspectedCount,
            int verifiedCount,
            int discrepancyCount,
            List<ReconciliationItemResult> items
    ) {
    }
}
