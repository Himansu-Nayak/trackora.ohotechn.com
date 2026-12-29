package com.ohotech.trackora.trackora_api.billing.controller;

import com.ohotech.trackora.trackora_api.billing.entity.FinancialNote;
import com.ohotech.trackora.trackora_api.billing.entity.Invoice;
import com.ohotech.trackora.trackora_api.billing.entity.OrganisationSubscription;
import com.ohotech.trackora.trackora_api.billing.entity.PaymentRecord;
import com.ohotech.trackora.trackora_api.billing.entity.SubscriptionPlan;
import com.ohotech.trackora.trackora_api.billing.repository.FinancialNoteRepository;
import com.ohotech.trackora.trackora_api.billing.repository.InvoiceRepository;
import com.ohotech.trackora.trackora_api.billing.repository.OrganisationSubscriptionRepository;
import com.ohotech.trackora.trackora_api.billing.repository.PaymentRecordRepository;
import com.ohotech.trackora.trackora_api.billing.service.BillingService;
import com.ohotech.trackora.trackora_api.billing.service.FinancialOperationsService;
import com.ohotech.trackora.trackora_api.billing.service.FinancialPdfService;
import com.ohotech.trackora.trackora_api.billing.service.SubscriptionEntitlementService;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.directory.repository.DeviceRepository;
import com.ohotech.trackora.trackora_api.directory.repository.EmployeeRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/billing")
public class BillingController {

    private final BillingService billingService;
    private final OrganisationSubscriptionRepository subscriptionRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRecordRepository paymentRepository;
    private final SubscriptionEntitlementService entitlementService;
    private final EmployeeRepository employeeRepository;
    private final DeviceRepository deviceRepository;
    private FinancialOperationsService financialOperationsService;
    private FinancialNoteRepository financialNoteRepository;
    private FinancialPdfService financialPdfService;

    @Autowired(required = false)
    public void setFinancialOperationsService(FinancialOperationsService financialOperationsService) {
        this.financialOperationsService = financialOperationsService;
    }

    @Autowired(required = false)
    public void setFinancialPdfSupport(
            FinancialNoteRepository financialNoteRepository,
            FinancialPdfService financialPdfService
    ) {
        this.financialNoteRepository = financialNoteRepository;
        this.financialPdfService = financialPdfService;
    }

    @Value("${trackora.billing.company-legal-name:COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED}")
    private String companyLegalName = "COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED";

    @Value("${trackora.billing.company-gstin:}")
    private String companyGstin = "";

    @Value("${trackora.billing.company-address:}")
    private String companyAddress = "";

    public BillingController(
            BillingService billingService,
            OrganisationSubscriptionRepository subscriptionRepository,
            InvoiceRepository invoiceRepository,
            PaymentRecordRepository paymentRepository
    ) {
        this(billingService, subscriptionRepository, invoiceRepository, paymentRepository, null, null, null);
    }

    public BillingController(
            BillingService billingService,
            OrganisationSubscriptionRepository subscriptionRepository,
            InvoiceRepository invoiceRepository,
            PaymentRecordRepository paymentRepository,
            SubscriptionEntitlementService entitlementService
    ) {
        this(billingService, subscriptionRepository, invoiceRepository, paymentRepository, entitlementService, null, null);
    }

    @Autowired
    public BillingController(
            BillingService billingService,
            OrganisationSubscriptionRepository subscriptionRepository,
            InvoiceRepository invoiceRepository,
            PaymentRecordRepository paymentRepository,
            SubscriptionEntitlementService entitlementService,
            EmployeeRepository employeeRepository,
            DeviceRepository deviceRepository
    ) {
        this.billingService = billingService;
        this.subscriptionRepository = subscriptionRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.entitlementService = entitlementService;
        this.employeeRepository = employeeRepository;
        this.deviceRepository = deviceRepository;
    }

    @GetMapping("/plans")
    public List<SubscriptionPlan> listPlans() {
        return billingService.listActivePlans();
    }

    @GetMapping("/entitlement")
    public SubscriptionEntitlementService.EntitlementSnapshot getEntitlement(
            @AuthenticationPrincipal TrackoraPrincipal principal
    ) {
        UUID orgId = requireOrgId(principal);
        if (entitlementService == null) {
            return new SubscriptionEntitlementService.EntitlementSnapshot(
                    "UNKNOWN", false, false, false, 0, false, 0, 0, null, null, null, null, null, "Entitlement service unavailable."
            );
        }
        return entitlementService.getEntitlementSnapshot(orgId);
    }

    @GetMapping("/usage")
    public BillingUsageSummary getUsageSummary(@AuthenticationPrincipal TrackoraPrincipal principal) {
        UUID orgId = requireOrgId(principal);
        long currentUsers = employeeRepository != null ? employeeRepository.countByOrganisationId(orgId) : 0L;
        long currentDevices = deviceRepository != null ? deviceRepository.countByOrganisationId(orgId) : 0L;
        var ent = entitlementService != null
                ? entitlementService.getEntitlementSnapshot(orgId)
                : new SubscriptionEntitlementService.EntitlementSnapshot(
                "UNKNOWN", false, false, false, 0, false, 0, 0, null, null, null, null, null, "Unavailable"
        );
        return new BillingUsageSummary(
                currentUsers,
                ent.maxUsers(),
                currentDevices,
                ent.maxDevices(),
                ent.status()
        );
    }

    @GetMapping("/subscriptions")
    public List<OrganisationSubscription> listSubscriptions(@AuthenticationPrincipal TrackoraPrincipal principal) {
        return subscriptionRepository.findAllByOrganisationIdOrderByCreatedAtDesc(requireOrgId(principal));
    }

    @PostMapping("/subscriptions")
    public ResponseEntity<BillingService.SubscriptionOrderResult> createOrder(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody CreateOrderRequest request
    ) {
        UUID orgId = requireOrgId(principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(billingService.createSubscriptionOrder(
                        orgId,
                        request.planCode(),
                        request.billingGstin(),
                        request.billingAddress(),
                        request.placeOfSupply(),
                        principal
                ));
    }

    @GetMapping("/invoices")
    public List<Invoice> listInvoices(@AuthenticationPrincipal TrackoraPrincipal principal) {
        return invoiceRepository.findAllByOrganisationIdOrderByIssuedAtDesc(requireOrgId(principal));
    }

    @GetMapping("/notes")
    public List<FinancialNote> listFinancialNotes(@AuthenticationPrincipal TrackoraPrincipal principal) {
        UUID orgId = requireOrgId(principal);
        return financialOperationsService != null ? financialOperationsService.listNotesForOrganisation(orgId) : List.of();
    }

    @GetMapping(value = "/invoices/{invoiceId}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadInvoicePdf(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID invoiceId
    ) {
        UUID orgId = requireOrgId(principal);
        Invoice invoice = invoiceRepository.findByIdAndOrganisationId(invoiceId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found for your organisation."));
        FinancialPdfService pdf = financialPdfService != null ? financialPdfService : new FinancialPdfService();
        byte[] bytes = pdf.renderInvoicePdf(invoice);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"invoice-" + invoice.getId() + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }

    @GetMapping(value = "/notes/{noteId}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadNotePdf(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID noteId
    ) {
        UUID orgId = requireOrgId(principal);
        if (financialNoteRepository == null) {
            throw new ResourceNotFoundException("Financial note repository unavailable.");
        }
        FinancialNote note = financialNoteRepository.findById(noteId)
                .filter(n -> n.getOrganisationId().equals(orgId))
                .orElseThrow(() -> new ResourceNotFoundException("Financial note not found for your organisation."));
        FinancialPdfService pdf = financialPdfService != null ? financialPdfService : new FinancialPdfService();
        byte[] bytes = pdf.renderFinancialNotePdf(note);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"note-" + note.getId() + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }

    @GetMapping("/orders/{orderId}/status")
    public Map<String, Object> getOrderStatus(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable String orderId
    ) {
        return billingService.getOrderStatusForOrganisation(requireOrgId(principal), orderId);
    }

    @GetMapping("/legal-entity")
    public Map<String, String> getLegalEntityDetails() {
        return Map.of(
                "legalName", companyLegalName,
                "gstin", companyGstin != null ? companyGstin : "",
                "address", companyAddress != null ? companyAddress : ""
        );
    }

    @GetMapping("/payments")
    public List<PaymentRecord> listPayments(@AuthenticationPrincipal TrackoraPrincipal principal) {
        return paymentRepository.findAllByOrganisationIdOrderByCreatedAtDesc(requireOrgId(principal));
    }

    @PostMapping("/payments/record")
    public ResponseEntity<PaymentRecord> recordPayment(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody RecordPaymentRequest request
    ) {
        UUID orgId = requireOrgId(principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(billingService.recordPayment(
                        orgId,
                        request.invoiceId(),
                        request.paymentMode(),
                        request.paymentState(),
                        request.transactionReference(),
                        request.idempotencyKey(),
                        principal
                ));
    }

    private UUID requireOrgId(TrackoraPrincipal principal) {
        if (principal == null || principal.organisationId() == null) {
            throw new UnauthorizedException("Organisation context is required.");
        }
        return principal.organisationId();
    }

    public record CreateOrderRequest(
            @NotBlank String planCode,
            String billingGstin,
            String billingAddress,
            String placeOfSupply
    ) {
        public CreateOrderRequest(String planCode) {
            this(planCode, null, null, null);
        }
    }

    public record RecordPaymentRequest(
            @NotNull UUID invoiceId,
            @NotBlank String paymentMode,
            @NotBlank String paymentState,
            String transactionReference,
            String idempotencyKey
    ) {
        public RecordPaymentRequest(
                UUID invoiceId,
                String paymentMode,
                String paymentState,
                String transactionReference
        ) {
            this(invoiceId, paymentMode, paymentState, transactionReference, null);
        }
    }

    public record BillingUsageSummary(
            long currentUsers,
            int maxUsers,
            long currentDevices,
            int maxDevices,
            String entitlementStatus
    ) {
    }
}
