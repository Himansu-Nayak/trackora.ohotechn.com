package com.ohotech.trackora.trackora_api.admin.controller;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.billing.entity.FinancialNote;
import com.ohotech.trackora.trackora_api.billing.entity.Invoice;
import com.ohotech.trackora.trackora_api.billing.entity.OrganisationSubscription;
import com.ohotech.trackora.trackora_api.billing.entity.PaymentRecord;
import com.ohotech.trackora.trackora_api.billing.entity.SubscriptionAuditLog;
import com.ohotech.trackora.trackora_api.billing.entity.SubscriptionPlan;
import com.ohotech.trackora.trackora_api.billing.entity.TrialHistory;
import com.ohotech.trackora.trackora_api.billing.repository.FinancialNoteRepository;
import com.ohotech.trackora.trackora_api.billing.repository.InvoiceRepository;
import com.ohotech.trackora.trackora_api.billing.repository.OrganisationSubscriptionRepository;
import com.ohotech.trackora.trackora_api.billing.repository.PaymentRecordRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionAuditLogRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionPlanRepository;
import com.ohotech.trackora.trackora_api.billing.repository.TrialHistoryRepository;
import com.ohotech.trackora.trackora_api.billing.service.BillingService;
import com.ohotech.trackora.trackora_api.billing.service.FinancialOperationsService;
import com.ohotech.trackora.trackora_api.billing.service.FinancialPdfService;
import com.ohotech.trackora.trackora_api.billing.service.PaymentReconciliationService;
import com.ohotech.trackora.trackora_api.billing.service.SubscriptionStateTransitionValidator;
import com.ohotech.trackora.trackora_api.billing.service.TrialService;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/billing")
public class AdminBillingController {

    private final OrganisationSubscriptionRepository subscriptionRepository;
    private final PaymentRecordRepository paymentRepository;
    private final TrialHistoryRepository trialHistoryRepository;
    private final SubscriptionAuditLogRepository subscriptionAuditLogRepository;
    private final TrialService trialService;
    private final AuditLogService auditLogService;
    private final SubscriptionPlanRepository planRepository;
    private final BillingService billingService;
    private final PaymentReconciliationService reconciliationService;
    private FinancialOperationsService financialOperationsService;
    private InvoiceRepository invoiceRepository;
    private FinancialNoteRepository financialNoteRepository;
    private FinancialPdfService financialPdfService;

    @Autowired(required = false)
    public void setFinancialOperationsService(FinancialOperationsService financialOperationsService) {
        this.financialOperationsService = financialOperationsService;
    }

    @Autowired(required = false)
    public void setFinancialPdfSupport(
            InvoiceRepository invoiceRepository,
            FinancialNoteRepository financialNoteRepository,
            FinancialPdfService financialPdfService
    ) {
        this.invoiceRepository = invoiceRepository;
        this.financialNoteRepository = financialNoteRepository;
        this.financialPdfService = financialPdfService;
    }

    public AdminBillingController(
            OrganisationSubscriptionRepository subscriptionRepository,
            PaymentRecordRepository paymentRepository,
            TrialHistoryRepository trialHistoryRepository,
            SubscriptionAuditLogRepository subscriptionAuditLogRepository,
            TrialService trialService,
            AuditLogService auditLogService
    ) {
        this(
                subscriptionRepository,
                paymentRepository,
                trialHistoryRepository,
                subscriptionAuditLogRepository,
                trialService,
                auditLogService,
                null,
                null,
                null
        );
    }

    @Autowired
    public AdminBillingController(
            OrganisationSubscriptionRepository subscriptionRepository,
            PaymentRecordRepository paymentRepository,
            TrialHistoryRepository trialHistoryRepository,
            SubscriptionAuditLogRepository subscriptionAuditLogRepository,
            TrialService trialService,
            AuditLogService auditLogService,
            SubscriptionPlanRepository planRepository,
            BillingService billingService,
            PaymentReconciliationService reconciliationService
    ) {
        this.subscriptionRepository = subscriptionRepository;
        this.paymentRepository = paymentRepository;
        this.trialHistoryRepository = trialHistoryRepository;
        this.subscriptionAuditLogRepository = subscriptionAuditLogRepository;
        this.trialService = trialService;
        this.auditLogService = auditLogService;
        this.planRepository = planRepository;
        this.billingService = billingService;
        this.reconciliationService = reconciliationService;
    }

    @GetMapping("/subscriptions")
    public List<OrganisationSubscription> listAllSubscriptions(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requirePlatformAdmin(principal);
        return subscriptionRepository.findAllByOrderByCreatedAtDesc();
    }

    @GetMapping("/payments")
    public List<PaymentRecord> listAllPayments(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requirePlatformAdmin(principal);
        return paymentRepository.findAllByOrderByCreatedAtDesc();
    }

    @GetMapping("/trials")
    public List<TrialHistory> listAllTrials(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requirePlatformAdmin(principal);
        return trialHistoryRepository.findAllByOrderByCreatedAtDesc();
    }

    @GetMapping("/plans")
    public List<SubscriptionPlan> listAllPlans(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requirePlatformAdmin(principal);
        return planRepository != null ? planRepository.findAll() : List.of();
    }

    @PatchMapping("/plans/{planId}")
    @Transactional
    public SubscriptionPlan updatePlanLimits(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID planId,
            @Valid @RequestBody UpdatePlanConfigRequest request
    ) {
        requirePlatformAdmin(principal);
        if (planRepository == null) {
            throw new ResourceNotFoundException("Plan repository unavailable.");
        }
        SubscriptionPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found."));
        if (request.maxUsers() != null) {
            plan.setMaxUsers(request.maxUsers());
        }
        if (request.maxDevices() != null) {
            plan.setMaxDevices(request.maxDevices());
        }
        if (request.gstRatePct() != null) {
            plan.setGstRatePct(request.gstRatePct());
        }
        if (request.trialDays() != null) {
            plan.setTrialDays(request.trialDays());
        }
        if (request.active() != null) {
            plan.setActive(request.active());
        }
        SubscriptionPlan saved = planRepository.save(plan);
        auditLogService.record(
                null,
                principal.userId(),
                principal.email(),
                "SUBSCRIPTION_PLAN_UPDATED",
                "SUBSCRIPTION_PLAN",
                plan.getId().toString(),
                "Updated plan " + plan.getCode() + " (maxUsers=" + plan.getMaxUsers() + ", maxDevices=" + plan.getMaxDevices() + ", gst=" + plan.getGstRatePct() + "%)"
        );
        return saved;
    }

    @GetMapping("/audit-logs/{organisationId}")
    public List<SubscriptionAuditLog> listSubscriptionAuditLogs(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID organisationId
    ) {
        requirePlatformAdmin(principal);
        return subscriptionAuditLogRepository.findAllByOrganisationIdOrderByCreatedAtDesc(organisationId);
    }

    @GetMapping("/revenue")
    public AdminRevenueSummary getRevenueSummary(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requirePlatformAdmin(principal);
        List<PaymentRecord> allPayments = paymentRepository.findAllByOrderByCreatedAtDesc();
        long verifiedPaise = allPayments.stream()
                .filter(p -> "VERIFIED".equals(p.getPaymentState()))
                .mapToLong(p -> p.getAmountPaise() != null ? p.getAmountPaise() : p.getAmountInr().movePointRight(2).longValue())
                .sum();
        long refundedPaise = allPayments.stream()
                .mapToLong(PaymentRecord::getRefundedPaise)
                .sum();

        return new AdminRevenueSummary(
                BigDecimal.valueOf(verifiedPaise, 2),
                verifiedPaise,
                BigDecimal.valueOf(refundedPaise, 2),
                subscriptionRepository.countByStatus("TRIAL"),
                subscriptionRepository.countByStatus("ACTIVE"),
                subscriptionRepository.countByStatus("EXPIRED"),
                subscriptionRepository.countByStatus("SUSPENDED"),
                allPayments.stream().filter(p -> "VERIFIED".equals(p.getPaymentState())).count(),
                allPayments.stream().filter(p -> "FAILED".equals(p.getPaymentState())).count()
        );
    }

    @PostMapping("/trials/{organisationId}/extend")
    public TrialHistory extendTrial(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID organisationId,
            @Valid @RequestBody ExtendTrialRequest request
    ) {
        requirePlatformAdmin(principal);
        return trialService.extendTrial(organisationId, request.extraDays(), request.reason(), principal);
    }

    @PostMapping("/subscriptions/{subscriptionId}/suspend")
    @Transactional
    public OrganisationSubscription suspendSubscription(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID subscriptionId,
            @RequestBody(required = false) StatusActionRequest request
    ) {
        requirePlatformAdmin(principal);
        OrganisationSubscription sub = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found."));
        String prev = sub.getStatus();
        SubscriptionStateTransitionValidator.assertAllowed(prev, "SUSPENDED");
        String reason = request != null && request.reason() != null && !request.reason().isBlank()
                ? request.reason().trim()
                : "Suspended by platform administrator";
        sub.setStatus("SUSPENDED");
        sub.setSuspensionReason(reason);
        subscriptionRepository.save(sub);

        subscriptionAuditLogRepository.save(new SubscriptionAuditLog(
                sub.getOrganisationId(), sub.getId(), prev, "SUSPENDED",
                principal.userId(), principal.email(), reason
        ));
        auditLogService.record(
                sub.getOrganisationId(), principal.userId(), principal.email(),
                "SUBSCRIPTION_SUSPENDED", "SUBSCRIPTION", sub.getId().toString(), reason
        );
        return sub;
    }

    @PostMapping("/payments/{paymentId}/refund")
    @Transactional
    public PaymentRecord refundPayment(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID paymentId,
            @RequestBody(required = false) RefundRequest request
    ) {
        requirePlatformAdmin(principal);
        if (billingService != null) {
            return billingService.initiateAdminRefund(
                    paymentId,
                    request != null ? request.refundPaise() : null,
                    request != null ? request.reason() : null,
                    principal
            );
        }
        PaymentRecord payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found."));
        long fullPaise = payment.getAmountPaise() != null
                ? payment.getAmountPaise()
                : payment.getAmountInr().movePointRight(2).longValueExact();
        long refundPaise = request != null && request.refundPaise() != null && request.refundPaise() > 0
                ? Math.min(request.refundPaise(), fullPaise)
                : fullPaise;
        boolean partial = refundPaise < fullPaise;
        payment.markRefunded(refundPaise, partial);
        paymentRepository.save(payment);

        auditLogService.record(
                payment.getOrganisationId(), principal.userId(), principal.email(),
                "PAYMENT_REFUNDED", "PAYMENT", payment.getId().toString(),
                "Refunded " + refundPaise + " paise (" + (partial ? "PARTIAL" : "FULL") + ")"
        );
        return payment;
    }

    @PostMapping("/reconcile")
    public PaymentReconciliationService.ReconciliationBatchResult reconcilePendingPayments(
            @AuthenticationPrincipal TrackoraPrincipal principal
    ) {
        requirePlatformAdmin(principal);
        if (reconciliationService == null) {
            throw new ResourceNotFoundException("Payment reconciliation service unavailable.");
        }
        return reconciliationService.reconcilePendingPayments(principal);
    }

    @PostMapping("/payments/{paymentId}/reconcile")
    public PaymentReconciliationService.ReconciliationItemResult reconcileSinglePayment(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID paymentId
    ) {
        requirePlatformAdmin(principal);
        if (reconciliationService == null) {
            throw new ResourceNotFoundException("Payment reconciliation service unavailable.");
        }
        return reconciliationService.reconcileSinglePayment(paymentId, principal);
    }

    @GetMapping("/financial-summary")
    public FinancialOperationsService.FinancialSummaryReport getFinancialSummary(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @RequestParam(required = false) String financialYear
    ) {
        requirePlatformAdmin(principal);
        if (financialOperationsService == null) {
            throw new ResourceNotFoundException("Financial operations service unavailable.");
        }
        return financialOperationsService.getFinancialSummary(financialYear);
    }

    @GetMapping("/notes")
    public List<FinancialNote> listAllFinancialNotes(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requirePlatformAdmin(principal);
        return financialOperationsService != null ? financialOperationsService.listAllNotes() : List.of();
    }

    @PostMapping("/invoices/{invoiceId}/credit-notes")
    public FinancialNote issueCreditNote(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID invoiceId,
            @Valid @RequestBody IssueFinancialNoteRequest request
    ) {
        requirePlatformAdmin(principal);
        if (financialOperationsService == null) {
            throw new ResourceNotFoundException("Financial operations service unavailable.");
        }
        return financialOperationsService.issueCreditNote(
                invoiceId, request.taxablePaise(), request.reason(), request.paymentId(), principal
        );
    }

    @PostMapping("/invoices/{invoiceId}/debit-notes")
    public FinancialNote issueDebitNote(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID invoiceId,
            @Valid @RequestBody IssueFinancialNoteRequest request
    ) {
        requirePlatformAdmin(principal);
        if (financialOperationsService == null) {
            throw new ResourceNotFoundException("Financial operations service unavailable.");
        }
        return financialOperationsService.issueDebitNote(
                invoiceId, request.taxablePaise(), request.reason(), request.paymentId(), principal
        );
    }

    @GetMapping(value = "/gst-register.csv", produces = "text/csv")
    public ResponseEntity<String> exportGstRegisterCsv(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @RequestParam(required = false) String financialYear
    ) {
        requirePlatformAdmin(principal);
        if (financialOperationsService == null) {
            throw new ResourceNotFoundException("Financial operations service unavailable.");
        }
        String csv = financialOperationsService.exportGstRegisterCsv(financialYear);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"trackora-gst-register.csv\"")
                .body(csv);
    }

    @GetMapping(value = "/invoices/{invoiceId}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadAdminInvoicePdf(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID invoiceId
    ) {
        requirePlatformAdmin(principal);
        if (invoiceRepository == null) {
            throw new ResourceNotFoundException("Invoice repository unavailable.");
        }
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found."));
        FinancialPdfService pdf = financialPdfService != null ? financialPdfService : new FinancialPdfService();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"invoice-" + invoice.getId() + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf.renderInvoicePdf(invoice));
    }

    @GetMapping(value = "/notes/{noteId}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadAdminNotePdf(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID noteId
    ) {
        requirePlatformAdmin(principal);
        if (financialNoteRepository == null) {
            throw new ResourceNotFoundException("Financial note repository unavailable.");
        }
        FinancialNote note = financialNoteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Financial note not found."));
        FinancialPdfService pdf = financialPdfService != null ? financialPdfService : new FinancialPdfService();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"note-" + note.getId() + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf.renderFinancialNotePdf(note));
    }

    public record IssueFinancialNoteRequest(@Min(1) long taxablePaise, String reason, UUID paymentId) {
    }

    private void requirePlatformAdmin(TrackoraPrincipal principal) {
        if (principal == null || principal.role() != UserRole.PLATFORM_SUPER_ADMIN) {
            throw new UnauthorizedException("Platform Super Admin privileges are required.");
        }
    }

    public record ExtendTrialRequest(@Min(1) @Max(30) int extraDays, String reason) {
    }

    public record StatusActionRequest(String reason) {
    }

    public record RefundRequest(Long refundPaise, String reason) {
    }

    public record UpdatePlanConfigRequest(
            @Min(1) Integer maxUsers,
            @Min(1) Integer maxDevices,
            @DecimalMin("0.00") @DecimalMax("50.00") BigDecimal gstRatePct,
            @Min(1) @Max(60) Integer trialDays,
            Boolean active
    ) {
    }

    public record AdminRevenueSummary(
            BigDecimal totalVerifiedInr,
            long totalVerifiedPaise,
            BigDecimal totalRefundedInr,
            long activeTrials,
            long activePaidSubscriptions,
            long expiredSubscriptions,
            long suspendedSubscriptions,
            long verifiedPaymentCount,
            long failedPaymentCount
    ) {
    }
}
