package com.ohotech.trackora.trackora_api.billing.service;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.auth.service.EmailDeliveryService;
import com.ohotech.trackora.trackora_api.billing.entity.Invoice;
import com.ohotech.trackora.trackora_api.billing.entity.OrganisationSubscription;
import com.ohotech.trackora.trackora_api.billing.entity.PaymentRecord;
import com.ohotech.trackora.trackora_api.billing.entity.SubscriptionAuditLog;
import com.ohotech.trackora.trackora_api.billing.entity.SubscriptionPlan;
import com.ohotech.trackora.trackora_api.billing.repository.InvoiceRepository;
import com.ohotech.trackora.trackora_api.billing.repository.OrganisationSubscriptionRepository;
import com.ohotech.trackora.trackora_api.billing.repository.PaymentRecordRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionAuditLogRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionPlanRepository;
import com.ohotech.trackora.trackora_api.common.exception.DuplicateResourceException;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.User;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.organisation.entity.Organisation;
import com.ohotech.trackora.trackora_api.organisation.repository.OrganisationRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class BillingService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final String HOME_STATE = "ODISHA";
    private static final Pattern GSTIN_PATTERN = Pattern.compile("^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$");

    private final SubscriptionPlanRepository planRepository;
    private final OrganisationSubscriptionRepository subscriptionRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRecordRepository paymentRepository;
    private final AuditLogService auditLogService;
    private final EmailDeliveryService emailDeliveryService;
    private final SubscriptionAuditLogRepository subscriptionAuditLogRepository;
    private final OrganisationRepository organisationRepository;
    private final UserRepository userRepository;
    private final PaymentGatewayAdapter paymentGatewayAdapter;
    private FinancialDocumentNumberService documentNumberService;
    private SupplierTaxProfileService supplierTaxProfileService;

    @Value("${trackora.billing.company-legal-name:COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED}")
    private String supplierLegalName = "COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED";

    @Value("${trackora.billing.company-gstin:}")
    private String supplierGstin = "";

    @Value("${trackora.billing.company-address:}")
    private String supplierAddress = "";

    @Value("${trackora.billing.company-state:ODISHA}")
    private String supplierState = "ODISHA";

    @Value("${trackora.billing.sac-code:}")
    private String supplierSacCode = "";

    @Autowired(required = false)
    public void setDocumentNumberService(FinancialDocumentNumberService documentNumberService) {
        this.documentNumberService = documentNumberService;
    }

    @Autowired(required = false)
    public void setSupplierTaxProfileService(SupplierTaxProfileService supplierTaxProfileService) {
        this.supplierTaxProfileService = supplierTaxProfileService;
    }

    public BillingService(
            SubscriptionPlanRepository planRepository,
            OrganisationSubscriptionRepository subscriptionRepository,
            InvoiceRepository invoiceRepository,
            PaymentRecordRepository paymentRepository,
            AuditLogService auditLogService,
            EmailDeliveryService emailDeliveryService
    ) {
        this(
                planRepository,
                subscriptionRepository,
                invoiceRepository,
                paymentRepository,
                auditLogService,
                emailDeliveryService,
                null,
                null,
                null,
                new UnconfiguredPaymentGatewayAdapter("", "UNCONFIGURED")
        );
    }

    @Autowired
    public BillingService(
            SubscriptionPlanRepository planRepository,
            OrganisationSubscriptionRepository subscriptionRepository,
            InvoiceRepository invoiceRepository,
            PaymentRecordRepository paymentRepository,
            AuditLogService auditLogService,
            EmailDeliveryService emailDeliveryService,
            SubscriptionAuditLogRepository subscriptionAuditLogRepository,
            OrganisationRepository organisationRepository,
            UserRepository userRepository,
            PaymentGatewayAdapter paymentGatewayAdapter
    ) {
        this.planRepository = planRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.auditLogService = auditLogService;
        this.emailDeliveryService = emailDeliveryService;
        this.subscriptionAuditLogRepository = subscriptionAuditLogRepository;
        this.organisationRepository = organisationRepository;
        this.userRepository = userRepository;
        this.paymentGatewayAdapter = paymentGatewayAdapter != null
                ? paymentGatewayAdapter
                : new UnconfiguredPaymentGatewayAdapter("", "UNCONFIGURED");
    }

    public List<SubscriptionPlan> listActivePlans() {
        return planRepository.findAllByActiveTrueOrderByBasePriceInrAsc();
    }

    public GstCalculation calculateGst(BigDecimal subtotal, BigDecimal gstRatePct) {
        BigDecimal safeSubtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal safeRate = gstRatePct.setScale(2, RoundingMode.HALF_UP);
        long subtotalPaise = safeSubtotal.movePointRight(2).longValueExact();
        long rateBasisPoints = safeRate.movePointRight(2).longValueExact();
        long gstPaise = Math.round((subtotalPaise * rateBasisPoints) / 10000.0d);
        long totalPaise = subtotalPaise + gstPaise;

        BigDecimal gstAmount = BigDecimal.valueOf(gstPaise, 2);
        BigDecimal total = BigDecimal.valueOf(totalPaise, 2);
        return new GstCalculation(safeSubtotal, safeRate, gstAmount, total, subtotalPaise, gstPaise, totalPaise);
    }

    @Transactional
    public SubscriptionOrderResult createSubscriptionOrder(UUID organisationId, String planCode, TrackoraPrincipal actor) {
        return createSubscriptionOrder(organisationId, planCode, null, null, null, actor);
    }

    @Transactional
    public SubscriptionOrderResult createSubscriptionOrder(
            UUID organisationId,
            String planCode,
            String billingGstin,
            String billingAddress,
            String placeOfSupply,
            TrackoraPrincipal actor
    ) {
        SubscriptionPlan plan = planRepository.findByCode(planCode.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found: " + planCode));

        OrganisationSubscription sub = subscriptionRepository.save(
                new OrganisationSubscription(organisationId, plan.getId())
        );

        GstCalculation gst = calculateGst(plan.getBasePriceInr(), plan.getGstRatePct());
        boolean intraState = placeOfSupply != null && HOME_STATE.equalsIgnoreCase(placeOfSupply.trim());
        long cgstPaise = intraState ? gst.gstPaise() / 2 : 0L;
        long sgstPaise = intraState ? gst.gstPaise() - cgstPaise : 0L;
        long igstPaise = intraState ? 0L : gst.gstPaise();
        String taxType = intraState ? "CGST_SGST" : "IGST";

        String normalizedGstin = null;
        if (billingGstin != null && !billingGstin.isBlank()) {
            normalizedGstin = billingGstin.trim().toUpperCase(Locale.ROOT);
            if (!GSTIN_PATTERN.matcher(normalizedGstin).matches()) {
                throw new IllegalArgumentException("Invalid GSTIN format. Expected 15-character Indian GSTIN.");
            }
        }

        String orgName = organisationRepository != null
                ? organisationRepository.findById(organisationId).map(Organisation::getName).orElse(null)
                : null;

        String financialYear = FinancialDocumentNumberService.resolveIndianFinancialYear(Instant.now());
        String invoiceNumber = documentNumberService != null
                ? documentNumberService.allocateNextNumber("INVOICE", "INV", financialYear)
                : "INV/" + financialYear + "/" + UUID.randomUUID().toString().replace("-", "").substring(0, 5).toUpperCase(Locale.ROOT);
        Invoice invoice = new Invoice(
                invoiceNumber,
                organisationId,
                sub.getId(),
                gst.subtotalInr(),
                gst.gstRatePct(),
                gst.gstAmountInr(),
                gst.totalInr()
        );
        invoice.applyCommercialSnapshot(
                gst.subtotalPaise(),
                gst.gstPaise(),
                gst.totalPaise(),
                cgstPaise,
                sgstPaise,
                igstPaise,
                taxType,
                plan.getCode(),
                plan.getName(),
                orgName,
                normalizedGstin,
                billingAddress != null ? billingAddress.trim() : null,
                placeOfSupply != null ? placeOfSupply.trim() : null
        );
        if (supplierTaxProfileService != null) {
            var taxSnap = supplierTaxProfileService.resolveSnapshotForDate(java.time.LocalDate.now(java.time.ZoneId.of("Asia/Kolkata")));
            invoice.applySupplierSnapshot(
                    taxSnap.legalName(),
                    taxSnap.gstin(),
                    taxSnap.address(),
                    taxSnap.state(),
                    financialYear,
                    taxSnap.sacCode(),
                    taxSnap.documentNature()
            );
        } else {
            invoice.applySupplierSnapshot(
                    supplierLegalName,
                    supplierGstin != null && !supplierGstin.isBlank() ? supplierGstin.trim().toUpperCase(Locale.ROOT) : null,
                    supplierAddress != null && !supplierAddress.isBlank() ? supplierAddress.trim() : null,
                    supplierState != null && !supplierState.isBlank() ? supplierState.trim() : null,
                    financialYear,
                    supplierSacCode != null && !supplierSacCode.isBlank() ? supplierSacCode.trim() : null,
                    "PROVISIONAL_COMMERCIAL"
            );
        }
        invoice = invoiceRepository.save(invoice);

        String idempotencyKey = "ord-" + invoice.getId();
        PaymentGatewayAdapter.GatewayOrderResult gatewayOrder = paymentGatewayAdapter.createOrder(
                organisationId,
                invoice.getId(),
                gst.totalPaise(),
                "INR",
                idempotencyKey
        );

        PaymentRecord initialPayment = new PaymentRecord(
                invoice.getId(),
                organisationId,
                invoice.getTotalInr(),
                "CASHFREE",
                "CREATED",
                gatewayOrder.gatewayOrderId(),
                actor.userId()
        );
        initialPayment.setAmountPaise(gst.totalPaise());
        initialPayment.setGatewayName(gatewayOrder.gatewayName());
        initialPayment.setGatewayOrderId(gatewayOrder.gatewayOrderId());
        initialPayment.setIdempotencyKey(idempotencyKey);
        paymentRepository.save(initialPayment);

        auditLogService.record(
                organisationId,
                actor.userId(),
                actor.email(),
                "SUBSCRIPTION_ORDER_CREATED",
                "INVOICE",
                invoice.getId().toString(),
                "Plan " + plan.getCode() + " | Order " + gatewayOrder.gatewayOrderId() + " | Total INR " + gst.totalInr()
        );

        return new SubscriptionOrderResult(sub, invoice, plan, gatewayOrder);
    }

    @Transactional
    public PaymentRecord recordPayment(
            UUID organisationId,
            UUID invoiceId,
            String paymentMode,
            String paymentStateRaw,
            String transactionReference,
            TrackoraPrincipal actor
    ) {
        return recordPayment(organisationId, invoiceId, paymentMode, paymentStateRaw, transactionReference, null, actor);
    }

    @Transactional
    public PaymentRecord recordPayment(
            UUID organisationId,
            UUID invoiceId,
            String paymentMode,
            String paymentStateRaw,
            String transactionReference,
            String idempotencyKey,
            TrackoraPrincipal actor
    ) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = paymentRepository.findByIdempotencyKey(idempotencyKey.trim());
            if (existing.isPresent()) {
                return existing.get();
            }
        }

        Invoice invoice = invoiceRepository.findByIdAndOrganisationId(invoiceId, organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found for your organisation."));

        if ("PAID".equals(invoice.getStatus())) {
            throw new DuplicateResourceException("This invoice has already been paid.");
        }

        String paymentState = paymentStateRaw.trim().toUpperCase(Locale.ROOT);
        if (!List.of("CREATED", "PENDING", "SIMULATED", "VERIFIED", "FAILED", "CANCELLED").contains(paymentState)) {
            throw new IllegalArgumentException("Invalid payment state: " + paymentState);
        }
        if ("VERIFIED".equals(paymentState) && (actor == null || actor.role() != UserRole.PLATFORM_SUPER_ADMIN)) {
            throw new UnauthorizedException("Only an independently verified Cashfree payment or Platform Super Admin can mark a payment as VERIFIED.");
        }

        PaymentRecord payment = new PaymentRecord(
                invoice.getId(),
                organisationId,
                invoice.getTotalInr(),
                paymentMode.trim().toUpperCase(Locale.ROOT),
                paymentState,
                transactionReference != null ? transactionReference.trim() : null,
                actor.userId()
        );
        long amountPaise = invoice.getTotalPaise() != null
                ? invoice.getTotalPaise()
                : invoice.getTotalInr().movePointRight(2).longValueExact();
        payment.setAmountPaise(amountPaise);
        payment.setGatewayName(paymentGatewayAdapter.gatewayName());
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            payment.setIdempotencyKey(idempotencyKey.trim());
        }
        payment = paymentRepository.save(payment);

        if ("VERIFIED".equals(paymentState)) {
            activateSubscriptionForPaidInvoice(organisationId, invoice, payment, actor.userId(), actor.email());
        }

        auditLogService.record(
                organisationId,
                actor.userId(),
                actor.email(),
                "PAYMENT_RECORDED",
                "PAYMENT",
                payment.getId().toString(),
                "Invoice " + invoice.getInvoiceNumber() + " | State: " + paymentState
        );

        return payment;
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> processCashfreeWebhook(Map<String, Object> payload) {
        String eventType = String.valueOf(payload.getOrDefault("type", "")).trim().toUpperCase(Locale.ROOT);
        Map<String, Object> data = payload.get("data") instanceof Map<?, ?> d ? (Map<String, Object>) d : Map.of();
        Map<String, Object> orderMap = data.get("order") instanceof Map<?, ?> o ? (Map<String, Object>) o : Map.of();
        Map<String, Object> paymentMap = data.get("payment") instanceof Map<?, ?> p ? (Map<String, Object>) p : Map.of();

        String orderId = orderMap.get("order_id") != null ? String.valueOf(orderMap.get("order_id")).trim() : "";
        if (orderId.isBlank()) {
            throw new IllegalArgumentException("Missing order_id in Cashfree webhook payload.");
        }

        PaymentRecord payment = paymentRepository.findByGatewayOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Unknown Cashfree order_id: " + orderId));
        Invoice invoice = invoiceRepository.findByIdAndOrganisationId(payment.getInvoiceId(), payment.getOrganisationId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found for order: " + orderId));

        if ("PAYMENT_FAILED_WEBHOOK".equals(eventType) || "PAYMENT_USER_DROPPED_WEBHOOK".equals(eventType)) {
            if (!"VERIFIED".equals(payment.getPaymentState()) && !"REFUNDED".equals(payment.getPaymentState())
                    && !"PARTIALLY_REFUNDED".equals(payment.getPaymentState())) {
                payment.setPaymentState("FAILED");
                payment.setFailureReason(eventType);
                paymentRepository.save(payment);
            }
            return Map.of("status", "FAILED_RECORDED", "orderId", orderId);
        }

        if ("PAYMENT_EXPIRED_WEBHOOK".equals(eventType) || "ORDER_EXPIRED_WEBHOOK".equals(eventType)) {
            if (!"VERIFIED".equals(payment.getPaymentState()) && !"REFUNDED".equals(payment.getPaymentState())
                    && !"PARTIALLY_REFUNDED".equals(payment.getPaymentState())) {
                payment.setPaymentState("EXPIRED");
                payment.setFailureReason(eventType);
                paymentRepository.save(payment);
            }
            return Map.of("status", "EXPIRED_RECORDED", "orderId", orderId);
        }

        if ("PAYMENT_CANCELLED_WEBHOOK".equals(eventType)) {
            if (!"VERIFIED".equals(payment.getPaymentState()) && !"REFUNDED".equals(payment.getPaymentState())
                    && !"PARTIALLY_REFUNDED".equals(payment.getPaymentState())) {
                payment.setPaymentState("CANCELLED");
                payment.setFailureReason(eventType);
                paymentRepository.save(payment);
            }
            return Map.of("status", "CANCELLED_RECORDED", "orderId", orderId);
        }

        if ("REFUND_STATUS_WEBHOOK".equals(eventType)) {
            Map<String, Object> refundMap = data.get("refund") instanceof Map<?, ?> r ? (Map<String, Object>) r : Map.of();
            String refundStatus = String.valueOf(refundMap.getOrDefault("refund_status", "SUCCESS")).toUpperCase(Locale.ROOT);
            if ("SUCCESS".equals(refundStatus)) {
                BigDecimal refundAmt = refundMap.get("refund_amount") != null
                        ? new BigDecimal(String.valueOf(refundMap.get("refund_amount")))
                        : invoice.getTotalInr();
                long refundPaise = refundAmt.movePointRight(2).longValueExact();
                long fullPaise = payment.getAmountPaise() != null ? payment.getAmountPaise() : invoice.getTotalInr().movePointRight(2).longValueExact();
                payment.markRefunded(Math.min(refundPaise, fullPaise), refundPaise < fullPaise);
                paymentRepository.save(payment);
            }
            return Map.of("status", "REFUND_RECORDED", "orderId", orderId);
        }

        if (!"PAYMENT_SUCCESS_WEBHOOK".equals(eventType)) {
            return Map.of("status", "IGNORED_EVENT_TYPE", "orderId", orderId, "type", eventType);
        }

        if ("PAID".equals(invoice.getStatus()) || "VERIFIED".equals(payment.getPaymentState())) {
            return Map.of("status", "ALREADY_VERIFIED", "orderId", orderId);
        }

        String webhookCurrency = String.valueOf(orderMap.getOrDefault("order_currency", "")).trim();
        if (!"INR".equalsIgnoreCase(webhookCurrency)) {
            throw new IllegalArgumentException("Invalid order currency in webhook: " + webhookCurrency);
        }
        BigDecimal webhookAmount = orderMap.get("order_amount") != null
                ? new BigDecimal(String.valueOf(orderMap.get("order_amount"))).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        if (webhookAmount.compareTo(invoice.getTotalInr().setScale(2, RoundingMode.HALF_UP)) != 0) {
            throw new IllegalArgumentException("Webhook order_amount mismatch for order " + orderId);
        }

        if (paymentGatewayAdapter.isConfigured()) {
            PaymentGatewayAdapter.GatewayOrderStatusResult remote = paymentGatewayAdapter.fetchOrderStatus(orderId);
            if (!remote.found() || !"PAID".equalsIgnoreCase(remote.orderStatus())) {
                throw new IllegalStateException("Cashfree server verification did not confirm PAID status for order " + orderId);
            }
            if (remote.orderCurrency() != null && !"INR".equalsIgnoreCase(remote.orderCurrency())) {
                throw new IllegalStateException("Cashfree server currency mismatch for order " + orderId);
            }
            if (remote.orderAmount() != null && remote.orderAmount().setScale(2, RoundingMode.HALF_UP)
                    .compareTo(invoice.getTotalInr().setScale(2, RoundingMode.HALF_UP)) != 0) {
                throw new IllegalStateException("Cashfree server amount mismatch for order " + orderId);
            }
        }

        String cfPaymentId = paymentMap.get("cf_payment_id") != null
                ? String.valueOf(paymentMap.get("cf_payment_id"))
                : orderId;
        payment.setPaymentState("VERIFIED");
        payment.setGatewayPaymentId(cfPaymentId);
        paymentRepository.save(payment);

        String customerEmail = resolveOrganisationNotifyEmail(payment.getOrganisationId());
        activateSubscriptionForPaidInvoice(payment.getOrganisationId(), invoice, payment, null, customerEmail);
        return Map.of("status", "VERIFIED_AND_ACTIVATED", "orderId", orderId, "invoiceNumber", invoice.getInvoiceNumber());
    }

    public Map<String, Object> getOrderStatusForOrganisation(UUID organisationId, String gatewayOrderId) {
        PaymentRecord payment = paymentRepository.findByGatewayOrderId(gatewayOrderId)
                .filter(p -> p.getOrganisationId().equals(organisationId))
                .orElseThrow(() -> new ResourceNotFoundException("Order not found for your organisation."));
        Invoice invoice = invoiceRepository.findByIdAndOrganisationId(payment.getInvoiceId(), organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found for your organisation."));

        if (("CREATED".equals(payment.getPaymentState()) || "PENDING".equals(payment.getPaymentState()))
                && paymentGatewayAdapter.isConfigured()) {
            PaymentGatewayAdapter.GatewayOrderStatusResult remote = paymentGatewayAdapter.fetchOrderStatus(gatewayOrderId);
            if (remote.found() && "PAID".equalsIgnoreCase(remote.orderStatus())
                    && (remote.orderCurrency() == null || "INR".equalsIgnoreCase(remote.orderCurrency()))
                    && remote.orderAmount() != null
                    && remote.orderAmount().setScale(2, RoundingMode.HALF_UP).compareTo(invoice.getTotalInr().setScale(2, RoundingMode.HALF_UP)) == 0) {
                payment.setPaymentState("VERIFIED");
                if (remote.cfPaymentId() != null && !remote.cfPaymentId().isBlank()) {
                    payment.setGatewayPaymentId(remote.cfPaymentId());
                }
                paymentRepository.save(payment);
                activateSubscriptionForPaidInvoice(organisationId, invoice, payment, null, resolveOrganisationNotifyEmail(organisationId));
            } else if (remote.found() && "EXPIRED".equalsIgnoreCase(remote.orderStatus())) {
                payment.setPaymentState("EXPIRED");
                payment.setFailureReason("CASHFREE_ORDER_EXPIRED");
                paymentRepository.save(payment);
            } else if (remote.found() && "TERMINATED".equalsIgnoreCase(remote.orderStatus())) {
                payment.setPaymentState("CANCELLED");
                payment.setFailureReason("CASHFREE_ORDER_TERMINATED");
                paymentRepository.save(payment);
            }
        }

        return Map.of(
                "orderId", gatewayOrderId,
                "paymentState", payment.getPaymentState(),
                "invoiceNumber", invoice.getInvoiceNumber(),
                "invoiceStatus", invoice.getStatus(),
                "totalInr", invoice.getTotalInr()
        );
    }

    @Transactional
    public PaymentRecord initiateAdminRefund(
            UUID paymentId,
            Long requestedRefundPaise,
            String reason,
            TrackoraPrincipal actor
    ) {
        PaymentRecord payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found."));
        if (!"VERIFIED".equals(payment.getPaymentState()) && !"PARTIALLY_REFUNDED".equals(payment.getPaymentState())) {
            throw new IllegalStateException("Only VERIFIED or PARTIALLY_REFUNDED payments can be refunded. Current state: " + payment.getPaymentState());
        }
        long fullPaise = payment.getAmountPaise() != null
                ? payment.getAmountPaise()
                : payment.getAmountInr().movePointRight(2).longValueExact();
        long remainingPaise = Math.max(0L, fullPaise - payment.getRefundedPaise());
        if (remainingPaise <= 0L) {
            throw new DuplicateResourceException("This payment has already been fully refunded.");
        }
        long refundPaise = requestedRefundPaise != null && requestedRefundPaise > 0
                ? Math.min(requestedRefundPaise, remainingPaise)
                : remainingPaise;

        if (paymentGatewayAdapter.isConfigured() && payment.getGatewayOrderId() != null && !payment.getGatewayOrderId().isBlank()) {
            String refundRef = "rf_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
            PaymentGatewayAdapter.GatewayRefundResult gwResult = paymentGatewayAdapter.initiateRefund(
                    payment.getGatewayOrderId(),
                    refundRef,
                    refundPaise,
                    reason != null && !reason.isBlank() ? reason.trim() : "Trackora administrative refund"
            );
            if (!gwResult.success()) {
                throw new IllegalStateException("Gateway refund failed: " + gwResult.message());
            }
        }

        long totalRefundedPaise = payment.getRefundedPaise() + refundPaise;
        boolean partial = totalRefundedPaise < fullPaise;
        payment.markRefunded(totalRefundedPaise, partial);
        paymentRepository.save(payment);

        auditLogService.record(
                payment.getOrganisationId(),
                actor.userId(),
                actor.email(),
                "PAYMENT_REFUNDED",
                "PAYMENT",
                payment.getId() != null ? payment.getId().toString() : payment.getGatewayOrderId(),
                "Refunded " + refundPaise + " paise (" + (partial ? "PARTIAL" : "FULL") + ")"
        );
        return payment;
    }

    @Transactional
    public void verifyAndActivateFromReconciliation(PaymentRecord payment, Invoice invoice, String cfPaymentId, TrackoraPrincipal actor) {
        if ("PAID".equals(invoice.getStatus()) || "VERIFIED".equals(payment.getPaymentState())) {
            return;
        }
        payment.setPaymentState("VERIFIED");
        if (cfPaymentId != null && !cfPaymentId.isBlank()) {
            payment.setGatewayPaymentId(cfPaymentId);
        }
        paymentRepository.save(payment);
        String email = resolveOrganisationNotifyEmail(payment.getOrganisationId());
        activateSubscriptionForPaidInvoice(
                payment.getOrganisationId(),
                invoice,
                payment,
                actor != null ? actor.userId() : null,
                email != null ? email : (actor != null ? actor.email() : "reconciliation")
        );
    }

    private String resolveOrganisationNotifyEmail(UUID organisationId) {
        if (userRepository == null) {
            return null;
        }
        return userRepository.findAllByOrganisationId(organisationId).stream()
                .map(User::getEmail)
                .findFirst()
                .orElse(null);
    }

    private void activateSubscriptionForPaidInvoice(
            UUID organisationId,
            Invoice invoice,
            PaymentRecord payment,
            UUID actorUserId,
            String actorEmail
    ) {
        invoice.markPaid();
        invoiceRepository.save(invoice);

        OrganisationSubscription sub = subscriptionRepository.findById(invoice.getSubscriptionId())
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found."));
        SubscriptionPlan plan = planRepository.findById(sub.getPlanId())
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found."));

        Instant now = Instant.now();
        Instant startsAt = resolveStackedStartTime(organisationId, sub.getId(), now);
        Instant expiresAt = plan.getTotalValidityYears() > 0
                ? SubscriptionDateCalculator.addCalendarYears(startsAt, plan.getPaidYears(), plan.getBonusYears())
                : SubscriptionDateCalculator.addTrialDays(startsAt, plan.getEffectiveDurationDays());

        String prevStatus = sub.getStatus();
        SubscriptionStateTransitionValidator.assertAllowed(prevStatus, "ACTIVE");
        sub.setStatus("ACTIVE");
        sub.setStartsAt(startsAt);
        sub.setExpiresAt(expiresAt);
        sub.setGraceEndsAt(SubscriptionDateCalculator.gracePeriodEnd(expiresAt));
        sub.setPaymentReference(payment.getTransactionReference());
        subscriptionRepository.save(sub);

        if (subscriptionAuditLogRepository != null) {
            subscriptionAuditLogRepository.save(new SubscriptionAuditLog(
                    organisationId,
                    sub.getId(),
                    prevStatus,
                    "ACTIVE",
                    actorUserId,
                    actorEmail != null ? actorEmail : "cashfree-webhook",
                    "Paid invoice " + invoice.getInvoiceNumber() + " verified. Active from " + startsAt + " to " + expiresAt
            ));
        }

        try {
            if (actorEmail != null && !actorEmail.isBlank()) {
                emailDeliveryService.sendNotificationEmail(
                        actorEmail,
                        "TRACKORA — Subscription Activated (" + invoice.getInvoiceNumber() + ")",
                        "Your Trackora plan (" + plan.getName() + ") is now ACTIVE until " + expiresAt
                                + ". Total paid: INR " + invoice.getTotalInr() + " (In-built Antivirus included).",
                        "PAYMENT_CONFIRMED"
                );
            }
            if (userRepository != null) {
                for (User platformAdmin : userRepository.findAllByRole(UserRole.PLATFORM_SUPER_ADMIN)) {
                    emailDeliveryService.sendNotificationEmail(
                            platformAdmin.getEmail(),
                            "TRACKORA Admin Alert — Payment Received (" + invoice.getInvoiceNumber() + ")",
                            "Organisation " + organisationId + " completed payment of INR " + invoice.getTotalInr()
                                    + " for plan " + plan.getName() + ". Active until " + expiresAt + ".",
                            "ADMIN_PAYMENT_RECEIVED"
                    );
                }
            }
        } catch (RuntimeException ignored) {
            // Notification delivery failures must never roll back a verified payment or subscription activation.
        }
    }

    private Instant resolveStackedStartTime(UUID organisationId, UUID targetSubId, Instant now) {
        List<OrganisationSubscription> existing = subscriptionRepository.findAllByOrganisationIdOrderByCreatedAtDesc(organisationId);
        Instant latestEnd = now;
        for (OrganisationSubscription candidate : existing) {
            if (candidate.getId().equals(targetSubId)) {
                continue;
            }
            if ("TRIAL".equals(candidate.getStatus()) && candidate.getTrialEndsAt() != null
                    && candidate.getTrialEndsAt().isAfter(latestEnd)) {
                latestEnd = candidate.getTrialEndsAt();
            } else if ("ACTIVE".equals(candidate.getStatus()) && candidate.getExpiresAt() != null
                    && candidate.getExpiresAt().isAfter(latestEnd)) {
                latestEnd = candidate.getExpiresAt();
            }
        }
        return latestEnd;
    }

    public record GstCalculation(
            BigDecimal subtotalInr,
            BigDecimal gstRatePct,
            BigDecimal gstAmountInr,
            BigDecimal totalInr,
            long subtotalPaise,
            long gstPaise,
            long totalPaise
    ) {
        public GstCalculation(BigDecimal subtotalInr, BigDecimal gstRatePct, BigDecimal gstAmountInr, BigDecimal totalInr) {
            this(
                    subtotalInr,
                    gstRatePct,
                    gstAmountInr,
                    totalInr,
                    subtotalInr.movePointRight(2).longValueExact(),
                    gstAmountInr.movePointRight(2).longValueExact(),
                    totalInr.movePointRight(2).longValueExact()
            );
        }
    }

    public record SubscriptionOrderResult(
            OrganisationSubscription subscription,
            Invoice invoice,
            SubscriptionPlan plan,
            PaymentGatewayAdapter.GatewayOrderResult gatewayOrder
    ) {
        public SubscriptionOrderResult(OrganisationSubscription subscription, Invoice invoice, SubscriptionPlan plan) {
            this(subscription, invoice, plan, null);
        }
    }
}
