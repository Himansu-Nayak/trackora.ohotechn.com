package com.ohotech.trackora.trackora_api.store.service;

import com.ohotech.trackora.trackora_api.auth.service.EmailDeliveryService;
import com.ohotech.trackora.trackora_api.billing.entity.Invoice;
import com.ohotech.trackora.trackora_api.billing.entity.PaymentRecord;
import com.ohotech.trackora.trackora_api.billing.repository.InvoiceRepository;
import com.ohotech.trackora.trackora_api.billing.repository.PaymentRecordRepository;
import com.ohotech.trackora.trackora_api.billing.service.BillingService;
import com.ohotech.trackora.trackora_api.billing.service.FinancialDocumentNumberService;
import com.ohotech.trackora.trackora_api.billing.service.PaymentGatewayAdapter;
import com.ohotech.trackora.trackora_api.billing.service.SupplierTaxProfileService;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.User;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.identity.entity.UserStatus;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.organisation.entity.Organisation;
import com.ohotech.trackora.trackora_api.organisation.entity.OrganisationStatus;
import com.ohotech.trackora.trackora_api.organisation.repository.OrganisationRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareAuditEvent;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseActivation;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseAssignment;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseDelivery;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseKey;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareOrder;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareOrderItem;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareProduct;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareSubscription;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareSubscriptionPlan;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareAuditEventRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseActivationRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseAssignmentRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseDeliveryRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseKeyRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareOrderItemRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareOrderRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareProductRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareSubscriptionPlanRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareSubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class SoftwareStoreOrderService {

    private static final int MAX_DELIVERY_ATTEMPTS = 3;

    private final SoftwareCatalogueService catalogueService;
    private final SoftwareProductRepository productRepository;
    private final SoftwareSubscriptionPlanRepository planRepository;
    private final SoftwareOrderRepository orderRepository;
    private final SoftwareOrderItemRepository orderItemRepository;
    private final SoftwareLicenseKeyRepository licenseKeyRepository;
    private final SoftwareLicenseAssignmentRepository assignmentRepository;
    private final SoftwareSubscriptionRepository subscriptionRepository;
    private final SoftwareLicenseActivationRepository activationRepository;
    private final SoftwareLicenseDeliveryRepository deliveryRepository;
    private final SoftwareAuditEventRepository auditRepository;
    private final LicenseKeyCryptoService cryptoService;
    private final LicenseActivationProvider activationProvider;
    private final PaymentGatewayAdapter paymentGatewayAdapter;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRecordRepository paymentRepository;
    private final OrganisationRepository organisationRepository;
    private final UserRepository userRepository;
    private final EmailDeliveryService emailDeliveryService;
    private final BillingService billingService;
    private final FinancialDocumentNumberService documentNumberService;
    private final SupplierTaxProfileService supplierTaxProfileService;

    public SoftwareStoreOrderService(
            SoftwareCatalogueService catalogueService,
            SoftwareProductRepository productRepository,
            SoftwareSubscriptionPlanRepository planRepository,
            SoftwareOrderRepository orderRepository,
            SoftwareOrderItemRepository orderItemRepository,
            SoftwareLicenseKeyRepository licenseKeyRepository,
            SoftwareLicenseAssignmentRepository assignmentRepository,
            SoftwareSubscriptionRepository subscriptionRepository,
            SoftwareLicenseActivationRepository activationRepository,
            SoftwareLicenseDeliveryRepository deliveryRepository,
            SoftwareAuditEventRepository auditRepository,
            LicenseKeyCryptoService cryptoService,
            LicenseActivationProvider activationProvider,
            PaymentGatewayAdapter paymentGatewayAdapter,
            InvoiceRepository invoiceRepository,
            PaymentRecordRepository paymentRepository,
            OrganisationRepository organisationRepository,
            UserRepository userRepository,
            EmailDeliveryService emailDeliveryService,
            BillingService billingService,
            FinancialDocumentNumberService documentNumberService,
            SupplierTaxProfileService supplierTaxProfileService
    ) {
        this.catalogueService = catalogueService;
        this.productRepository = productRepository;
        this.planRepository = planRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.licenseKeyRepository = licenseKeyRepository;
        this.assignmentRepository = assignmentRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.activationRepository = activationRepository;
        this.deliveryRepository = deliveryRepository;
        this.auditRepository = auditRepository;
        this.cryptoService = cryptoService;
        this.activationProvider = activationProvider;
        this.paymentGatewayAdapter = paymentGatewayAdapter;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.organisationRepository = organisationRepository;
        this.userRepository = userRepository;
        this.emailDeliveryService = emailDeliveryService;
        this.billingService = billingService;
        this.documentNumberService = documentNumberService;
        this.supplierTaxProfileService = supplierTaxProfileService;
    }

    @Transactional
    public StoreOrderResult createOrder(
            UUID organisationId,
            String planCode,
            int quantity,
            String billingGstin,
            String billingAddress,
            String placeOfSupply,
            TrackoraPrincipal actor
    ) {
        if (quantity <= 0 || quantity > 50) {
            throw new IllegalArgumentException("Quantity must be between 1 and 50.");
        }
        SoftwareSubscriptionPlan plan = planRepository.findByCode(planCode.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new ResourceNotFoundException("Software plan not found: " + planCode));
        if (!plan.isActive()) {
            throw new IllegalStateException("Selected software plan is inactive.");
        }
        SoftwareProduct product = productRepository.findById(plan.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Software product not found."));
        if (!"PUBLISHED".equals(product.getSalesStatus()) || !catalogueService.isDistributionApproved(product, Instant.now())) {
            throw new IllegalStateException("Software product is not approved/published for sale.");
        }

        long subtotalPaise = Math.multiplyExact(plan.getBasePricePaise(), (long) quantity);
        BillingService.GstCalculation gst = billingService.calculateGst(BigDecimal.valueOf(subtotalPaise, 2), plan.getGstRatePct());
        boolean intraState = placeOfSupply != null && "ODISHA".equalsIgnoreCase(placeOfSupply.trim());
        long cgstPaise = intraState ? gst.gstPaise() / 2L : 0L;
        long sgstPaise = intraState ? gst.gstPaise() - cgstPaise : 0L;
        long igstPaise = intraState ? 0L : gst.gstPaise();

        String fy = FinancialDocumentNumberService.resolveIndianFinancialYear(Instant.now());
        String invoiceNum = documentNumberService.allocateNextNumber("INVOICE", "INV", fy);
        String orgName = organisationRepository.findById(organisationId).map(Organisation::getName).orElse(null);

        Invoice invoice = new Invoice(
                invoiceNum, organisationId, UUID.randomUUID(),
                gst.subtotalInr(), gst.gstRatePct(), gst.gstAmountInr(), gst.totalInr()
        );
        invoice.applyCommercialSnapshot(
                gst.subtotalPaise(), gst.gstPaise(), gst.totalPaise(),
                cgstPaise, sgstPaise, igstPaise,
                intraState ? "CGST_SGST" : "IGST",
                plan.getCode(), product.getName() + " - " + plan.getName(),
                orgName, billingGstin, billingAddress, placeOfSupply
        );
        var taxSnap = supplierTaxProfileService.resolveSnapshotForDate(LocalDate.now(ZoneId.of("Asia/Kolkata")));
        invoice.applySupplierSnapshot(
                taxSnap.legalName(), taxSnap.gstin(), taxSnap.address(), taxSnap.state(),
                fy, taxSnap.sacCode(), taxSnap.documentNature()
        );
        invoice = invoiceRepository.save(invoice);

        PaymentGatewayAdapter.GatewayOrderResult gwOrder = paymentGatewayAdapter.createOrder(
                organisationId, invoice.getId(), gst.totalPaise(), "INR", "sto-ord-" + invoice.getId()
        );
        String gatewayOrderId = "sto_" + invoice.getId().toString().replace("-", "").substring(0, 20);
        if (gwOrder.configured() && gwOrder.gatewayOrderId() != null) {
            gatewayOrderId = gwOrder.gatewayOrderId();
        }

        PaymentRecord payment = new PaymentRecord(
                invoice.getId(), organisationId, invoice.getTotalInr(), "CASHFREE", "CREATED", gatewayOrderId, actor.userId()
        );
        payment.setAmountPaise(gst.totalPaise());
        payment.setGatewayName(gwOrder.gatewayName());
        payment.setGatewayOrderId(gatewayOrderId);
        payment.setIdempotencyKey("sto-ord-" + invoice.getId());
        paymentRepository.save(payment);

        SoftwareOrder order = orderRepository.save(new SoftwareOrder(
                "SWO/" + fy + "/" + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase(Locale.ROOT),
                organisationId,
                actor.userId(),
                invoice.getId(),
                gatewayOrderId,
                gst.subtotalPaise(),
                gst.gstPaise(),
                gst.totalPaise()
        ));
        orderItemRepository.save(new SoftwareOrderItem(
                order.getId(), product.getId(), plan.getVariantId(), plan.getId(),
                quantity, plan.getBasePricePaise(), plan.getGstRatePct(), gst.totalPaise()
        ));

        recordAudit(organisationId, actor, "SOFTWARE_ORDER_CREATED", "ORDER", order.getId().toString(),
                "Plan=" + plan.getCode() + ", Qty=" + quantity + ", TotalPaise=" + gst.totalPaise());
        return new StoreOrderResult(order, invoice, gwOrder);
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> processCashfreeWebhook(Map<String, Object> payload) {
        String eventType = String.valueOf(payload.getOrDefault("type", "")).trim().toUpperCase(Locale.ROOT);
        Map<String, Object> data = payload.get("data") instanceof Map<?, ?> d ? (Map<String, Object>) d : Map.of();
        Map<String, Object> orderMap = data.get("order") instanceof Map<?, ?> o ? (Map<String, Object>) o : Map.of();
        Map<String, Object> paymentMap = data.get("payment") instanceof Map<?, ?> p ? (Map<String, Object>) p : Map.of();

        String gatewayOrderId = orderMap.get("order_id") != null ? String.valueOf(orderMap.get("order_id")).trim() : "";
        SoftwareOrder order = orderRepository.findByGatewayOrderId(gatewayOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Software order not found for gatewayOrderId: " + gatewayOrderId));

        if ("PAYMENT_FAILED_WEBHOOK".equals(eventType) || "PAYMENT_USER_DROPPED_WEBHOOK".equals(eventType)) {
            if (!"FULFILLED".equals(order.getStatus()) && !"PAID".equals(order.getStatus()) && !"OUT_OF_STOCK".equals(order.getStatus())) {
                order.setStatus("FAILED");
                orderRepository.save(order);
            }
            return Map.of("status", "FAILED_RECORDED", "orderId", gatewayOrderId);
        }

        if (!"PAYMENT_SUCCESS_WEBHOOK".equals(eventType)) {
            return Map.of("status", "IGNORED_EVENT_TYPE", "orderId", gatewayOrderId);
        }
        if ("FULFILLED".equals(order.getStatus()) || "OUT_OF_STOCK".equals(order.getStatus())) {
            return Map.of("status", "ALREADY_PROCESSED", "orderId", gatewayOrderId);
        }

        String currency = String.valueOf(orderMap.getOrDefault("order_currency", "")).trim();
        if (!"INR".equalsIgnoreCase(currency)) {
            throw new IllegalArgumentException("Invalid currency in software order webhook: " + currency);
        }
        BigDecimal amount = orderMap.get("order_amount") != null
                ? new BigDecimal(String.valueOf(orderMap.get("order_amount"))).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        if (amount.compareTo(BigDecimal.valueOf(order.getTotalPaise(), 2)) != 0) {
            throw new IllegalArgumentException("Webhook amount mismatch for software order " + gatewayOrderId);
        }

        if (paymentGatewayAdapter.isConfigured()) {
            var remote = paymentGatewayAdapter.fetchOrderStatus(gatewayOrderId);
            if (!remote.found() || !"PAID".equalsIgnoreCase(remote.orderStatus())) {
                throw new IllegalStateException("Cashfree server verification did not confirm PAID for " + gatewayOrderId);
            }
            if (remote.orderCurrency() != null && !"INR".equalsIgnoreCase(remote.orderCurrency())) {
                throw new IllegalStateException("Cashfree server currency mismatch for " + gatewayOrderId);
            }
            if (remote.orderAmount() == null || remote.orderAmount().setScale(2, RoundingMode.HALF_UP)
                    .compareTo(BigDecimal.valueOf(order.getTotalPaise(), 2)) != 0) {
                throw new IllegalStateException("Cashfree server amount mismatch for " + gatewayOrderId);
            }
        }

        String cfPaymentId = paymentMap.get("cf_payment_id") != null
                ? String.valueOf(paymentMap.get("cf_payment_id"))
                : gatewayOrderId;
        return fulfillPaidOrder(order, cfPaymentId);
    }

    @Transactional
    public Map<String, Object> fulfillPaidOrder(SoftwareOrder order, String cfPaymentId) {
        if ("FULFILLED".equals(order.getStatus()) || "OUT_OF_STOCK".equals(order.getStatus())) {
            return Map.of("status", order.getStatus(), "orderId", order.getId().toString());
        }
        order.setStatus("PAID");
        order.setGatewayPaymentId(cfPaymentId);
        orderRepository.save(order);

        if (order.getInvoiceId() != null) {
            invoiceRepository.findById(order.getInvoiceId()).ifPresent(inv -> {
                inv.markPaid();
                invoiceRepository.save(inv);
            });
        }
        if (order.getGatewayOrderId() != null) {
            paymentRepository.findByGatewayOrderId(order.getGatewayOrderId()).ifPresent(p -> {
                p.setPaymentState("VERIFIED");
                p.setGatewayPaymentId(cfPaymentId);
                paymentRepository.save(p);
            });
        }

        List<SoftwareOrderItem> items = orderItemRepository.findAllByOrderId(order.getId());
        for (SoftwareOrderItem item : items) {
            SoftwareSubscriptionPlan plan = planRepository.findById(item.getPlanId())
                    .orElseThrow(() -> new ResourceNotFoundException("Plan not found."));
            for (int q = 0; q < item.getQuantity(); q++) {
                var keyOpt = licenseKeyRepository.lockNextAvailableKey(item.getProductId(), item.getVariantId(), item.getPlanId());
                if (keyOpt.isEmpty()) {
                    order.setStatus("OUT_OF_STOCK");
                    orderRepository.save(order);
                    alertAdminsOutOfStock(order, item.getProductId());
                    recordAudit(order.getOrganisationId(), null, "SOFTWARE_ORDER_OUT_OF_STOCK", "ORDER",
                            order.getId().toString(), "Paid order awaiting stock for product " + item.getProductId());
                    return Map.of("status", "OUT_OF_STOCK", "orderId", order.getId().toString());
                }

                SoftwareLicenseKey key = keyOpt.get();
                key.setStatus("ASSIGNED");
                licenseKeyRepository.save(key);

                SoftwareLicenseAssignment assignment = assignmentRepository.save(new SoftwareLicenseAssignment(
                        order.getId(), item.getId(), order.getOrganisationId(), item.getProductId(), item.getVariantId(), key.getId()
                ));

                Instant now = Instant.now();
                Instant startsAt = "FROM_PURCHASE".equals(plan.getStartPolicy()) ? now : null;
                Instant expiresAt = startsAt != null ? startsAt.plus(plan.getDurationDays(), ChronoUnit.DAYS) : null;
                String subStatus = startsAt != null ? "ACTIVE" : "PENDING";
                subscriptionRepository.save(new SoftwareSubscription(
                        order.getOrganisationId(), item.getProductId(), item.getVariantId(),
                        item.getPlanId(), assignment.getId(), order.getId(), subStatus, startsAt, expiresAt
                ));

                var actOutcome = activationProvider.activateLicense(key.getMaskedKey());
                activationRepository.save(new SoftwareLicenseActivation(
                        assignment.getId(), activationProvider.providerName(),
                        actOutcome.status(), actOutcome.vendorReference(), actOutcome.message()
                ));
            }
        }

        order.setStatus("FULFILLED");
        orderRepository.save(order);

        String recipientEmail = userRepository.findById(order.getBuyerUserId())
                .map(User::getEmail)
                .orElse("customer@trackora.ohotechn.com");
        SoftwareLicenseDelivery delivery = deliveryRepository.findByOrderId(order.getId())
                .orElseGet(() -> deliveryRepository.save(new SoftwareLicenseDelivery(order.getId(), order.getOrganisationId(), recipientEmail)));

        dispatchLicenseEmail(order, delivery);
        recordAudit(order.getOrganisationId(), null, "SOFTWARE_ORDER_FULFILLED", "ORDER",
                order.getId().toString(), "Allocated licenses and queued delivery");
        return Map.of("status", "FULFILLED", "orderId", order.getId().toString());
    }

    private void dispatchLicenseEmail(SoftwareOrder order, SoftwareLicenseDelivery delivery) {
        if ("SENT".equals(delivery.getStatus())) {
            return;
        }
        if (delivery.getOrganisationId() == null || !order.getOrganisationId().equals(delivery.getOrganisationId())) {
            delivery.markRetryOrFailed("Recipient organisation mismatch; delivery blocked.", MAX_DELIVERY_ATTEMPTS);
            deliveryRepository.save(delivery);
            return;
        }
        Organisation organisation = organisationRepository.findById(order.getOrganisationId()).orElse(null);
        if (organisation != null && organisation.getStatus() != OrganisationStatus.ACTIVE) {
            delivery.markRetryOrFailed("Organisation is not active/approved (status=" + organisation.getStatus() + "); delivery blocked.", MAX_DELIVERY_ATTEMPTS);
            deliveryRepository.save(delivery);
            return;
        }
        User buyer = userRepository.findById(order.getBuyerUserId()).orElse(null);
        if (buyer != null && buyer.getStatus() != UserStatus.ACTIVE) {
            delivery.markRetryOrFailed("Buyer account is not active/verified (status=" + buyer.getStatus() + "); delivery blocked.", MAX_DELIVERY_ATTEMPTS);
            deliveryRepository.save(delivery);
            return;
        }
        if (buyer != null && (delivery.getRecipientEmail() == null
                || !buyer.getEmail().equalsIgnoreCase(delivery.getRecipientEmail().trim()))) {
            delivery.markRetryOrFailed("Recipient email does not match verified order buyer; delivery blocked.", MAX_DELIVERY_ATTEMPTS);
            deliveryRepository.save(delivery);
            return;
        }
        if (!cryptoService.isConfigured()) {
            delivery.markRetryOrFailed("Store license encryption keys are not configured; cannot decrypt key for delivery.", MAX_DELIVERY_ATTEMPTS);
            deliveryRepository.save(delivery);
            return;
        }
        List<SoftwareLicenseAssignment> assignments = assignmentRepository.findAllByOrderId(order.getId());
        if (assignments.isEmpty()) {
            delivery.markRetryOrFailed("No license assignments found for order.", MAX_DELIVERY_ATTEMPTS);
            deliveryRepository.save(delivery);
            return;
        }
        String maskedSummary = "Software license delivery email dispatched for order " + order.getOrderNumber() + " (keys masked).";

        try {
            StringBuilder rawBody = new StringBuilder();
            rawBody.append("TRACKORA Software Store — License Delivery\n\n");
            rawBody.append("Order Number: ").append(order.getOrderNumber()).append("\n");
            rawBody.append("Payment Reference: ").append(order.getGatewayPaymentId()).append("\n\n");
            for (SoftwareLicenseAssignment a : assignments) {
                if (!order.getOrganisationId().equals(a.getOrganisationId())) {
                    throw new IllegalStateException("License assignment organisation mismatch; delivery blocked.");
                }
                if (a.getOrderId() == null || !order.getId().equals(a.getOrderId())) {
                    throw new IllegalStateException("License assignment order mismatch; delivery blocked.");
                }
                if (a.getRevokedAt() != null) {
                    throw new IllegalStateException("License assignment has been revoked; delivery blocked.");
                }
                SoftwareLicenseKey k = licenseKeyRepository.findById(a.getLicenseKeyId()).orElse(null);
                if (k == null) {
                    throw new IllegalStateException("License key record missing; delivery blocked.");
                }
                if (!"ASSIGNED".equals(k.getStatus()) && !"ACTIVATED".equals(k.getStatus())) {
                    throw new IllegalStateException("License key is not in deliverable state (status=" + k.getStatus() + "); delivery blocked.");
                }
                String plain = cryptoService.decrypt(k.getEncryptedKey());
                rawBody.append("Assigned License Key: ").append(plain).append("\n");
            }
            rawBody.append("\nDownload your authorized installer from https://trackora.ohotechn.com/dashboard/software\n");

            boolean sent = emailDeliveryService.sendMaskedOutboxEmail(
                    delivery.getRecipientEmail(),
                    "TRACKORA — Your Software License (" + order.getOrderNumber() + ")",
                    rawBody.toString(),
                    maskedSummary,
                    "SOFTWARE_LICENSE_DELIVERY"
            );
            if (sent) {
                delivery.markSent();
            } else {
                delivery.markRetryOrFailed("Mail provider unconfigured or deferred", MAX_DELIVERY_ATTEMPTS);
            }
        } catch (RuntimeException ex) {
            delivery.markRetryOrFailed(ex.getMessage(), MAX_DELIVERY_ATTEMPTS);
        }
        deliveryRepository.save(delivery);
    }

    @Transactional
    public SoftwareLicenseDelivery retryDelivery(UUID deliveryId, TrackoraPrincipal actor) {
        if (actor == null || actor.role() != UserRole.PLATFORM_SUPER_ADMIN) {
            throw new UnauthorizedException("Platform Super Admin privileges required to retry license deliveries.");
        }
        SoftwareLicenseDelivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery record not found."));
        if ("SENT".equals(delivery.getStatus())) {
            return delivery;
        }
        SoftwareOrder order = orderRepository.findById(delivery.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found for delivery."));
        dispatchLicenseEmail(order, delivery);
        return delivery;
    }

    @Transactional
    public String revealLicenseKey(UUID assignmentId, TrackoraPrincipal actor) {
        SoftwareLicenseAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("License assignment not found."));
        boolean isSuperAdmin = actor != null && actor.role() == UserRole.PLATFORM_SUPER_ADMIN;
        if (!isSuperAdmin && (actor == null || actor.organisationId() == null || !assignment.getOrganisationId().equals(actor.organisationId()))) {
            throw new UnauthorizedException("You are not authorized to reveal this license key.");
        }
        SoftwareLicenseKey key = licenseKeyRepository.findById(assignment.getLicenseKeyId())
                .orElseThrow(() -> new ResourceNotFoundException("License key record not found."));
        String plain = cryptoService.decrypt(key.getEncryptedKey());
        recordAudit(assignment.getOrganisationId(), actor, "LICENSE_KEY_REVEALED", "ASSIGNMENT",
                assignmentId.toString(), "Revealed key ending in " + key.getLast4());
        return plain;
    }

    @Transactional
    public Map<String, Object> initiateSoftwareRefund(UUID orderId, String reason, TrackoraPrincipal actor) {
        if (actor == null || actor.role() != UserRole.PLATFORM_SUPER_ADMIN) {
            throw new UnauthorizedException("Platform Super Admin privileges required for software refunds.");
        }
        SoftwareOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Software order not found."));
        if (order.getGatewayOrderId() != null) {
            PaymentRecord payment = paymentRepository.findByGatewayOrderId(order.getGatewayOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Payment record not found for order."));
            billingService.initiateAdminRefund(payment.getId(), null, reason, actor);
        }
        order.setStatus("CANCELLED");
        orderRepository.save(order);

        for (SoftwareSubscription sub : subscriptionRepository.findAllByOrderId(orderId)) {
            sub.setStatus("REFUNDED");
            subscriptionRepository.save(sub);
        }

        String revocationOutcome = "NONE";
        for (SoftwareLicenseAssignment a : assignmentRepository.findAllByOrderId(orderId)) {
            var rev = activationProvider.revokeLicense(a.getId().toString());
            revocationOutcome = rev.status();
            activationRepository.save(new SoftwareLicenseActivation(
                    a.getId(), activationProvider.providerName(), rev.status(), rev.vendorReference(), rev.message()
            ));
            if (rev.supported()) {
                a.markRevoked();
                assignmentRepository.save(a);
            }
        }
        recordAudit(order.getOrganisationId(), actor, "SOFTWARE_REFUND_PROCESSED", "ORDER",
                orderId.toString(), "Refund processed; vendor revocation state=" + revocationOutcome);
        return Map.of("status", "REFUNDED", "orderId", orderId.toString(), "vendorRevocationStatus", revocationOutcome);
    }

    private void alertAdminsOutOfStock(SoftwareOrder order, UUID productId) {
        try {
            for (User admin : userRepository.findAllByRole(UserRole.PLATFORM_SUPER_ADMIN)) {
                emailDeliveryService.sendNotificationEmail(
                        admin.getEmail(),
                        "TRACKORA Admin Alert — Software Out of Stock (" + order.getOrderNumber() + ")",
                        "Paid software order " + order.getOrderNumber() + " could not be fulfilled because product " + productId + " has 0 AVAILABLE keys.",
                        "ADMIN_SOFTWARE_OUT_OF_STOCK"
                );
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void recordAudit(UUID orgId, TrackoraPrincipal actor, String eventType, String targetType, String targetId, String detail) {
        if (auditRepository != null) {
            auditRepository.save(new SoftwareAuditEvent(
                    orgId,
                    actor != null ? actor.userId() : null,
                    actor != null ? actor.email() : "system",
                    eventType,
                    targetType,
                    targetId,
                    detail
            ));
        }
    }

    public record StoreOrderResult(
            SoftwareOrder order,
            Invoice invoice,
            PaymentGatewayAdapter.GatewayOrderResult gatewayOrder
    ) {
    }
}
