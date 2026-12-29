package com.ohotech.trackora.trackora_api.store.controller;

import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareAuditEvent;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareDistributionAuthorization;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareInstaller;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseDelivery;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareOrder;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareProduct;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareProductVariant;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareSubscriptionPlan;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareAuditEventRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareInstallerRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseDeliveryRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseKeyRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareOrderRepository;
import com.ohotech.trackora.trackora_api.store.service.SoftwareCatalogueService;
import com.ohotech.trackora.trackora_api.store.service.SoftwareInstallerService;
import com.ohotech.trackora.trackora_api.store.service.SoftwareLicenseImportService;
import com.ohotech.trackora.trackora_api.store.service.SoftwareStoreOrderService;
import com.ohotech.trackora.trackora_api.store.service.SoftwareStoreReadinessService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/software")
public class AdminSoftwareStoreController {

    private final SoftwareCatalogueService catalogueService;
    private final SoftwareLicenseImportService importService;
    private final SoftwareStoreOrderService orderService;
    private final SoftwareInstallerService installerService;
    private final SoftwareLicenseKeyRepository keyRepository;
    private final SoftwareOrderRepository orderRepository;
    private final SoftwareLicenseDeliveryRepository deliveryRepository;
    private final SoftwareInstallerRepository installerRepository;
    private final SoftwareAuditEventRepository auditRepository;
    private SoftwareStoreReadinessService readinessService;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    public void setReadinessService(SoftwareStoreReadinessService readinessService) {
        this.readinessService = readinessService;
    }

    public AdminSoftwareStoreController(
            SoftwareCatalogueService catalogueService,
            SoftwareLicenseImportService importService,
            SoftwareStoreOrderService orderService,
            SoftwareInstallerService installerService,
            SoftwareLicenseKeyRepository keyRepository,
            SoftwareOrderRepository orderRepository,
            SoftwareLicenseDeliveryRepository deliveryRepository,
            SoftwareInstallerRepository installerRepository,
            SoftwareAuditEventRepository auditRepository
    ) {
        this.catalogueService = catalogueService;
        this.importService = importService;
        this.orderService = orderService;
        this.installerService = installerService;
        this.keyRepository = keyRepository;
        this.orderRepository = orderRepository;
        this.deliveryRepository = deliveryRepository;
        this.installerRepository = installerRepository;
        this.auditRepository = auditRepository;
    }

    @GetMapping("/summary")
    public StoreAdminSummary getSummary(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requirePlatformAdmin(principal);
        return new StoreAdminSummary(
                catalogueService.countProducts(),
                catalogueService.countPublishedProducts(),
                keyRepository.countByStatus("AVAILABLE"),
                keyRepository.countByStatus("ASSIGNED"),
                keyRepository.countByStatus("QUARANTINED"),
                keyRepository.countByStatus("REVOKED"),
                orderRepository.count(),
                orderRepository.countByStatus("FULFILLED"),
                orderRepository.countByStatus("OUT_OF_STOCK"),
                deliveryRepository.countByStatus("FAILED")
        );
    }

    @GetMapping("/authorizations")
    public List<SoftwareDistributionAuthorization> listAuthorizations(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requirePlatformAdmin(principal);
        return catalogueService.listAuthorizations();
    }

    @PostMapping("/authorizations")
    public SoftwareDistributionAuthorization createAuthorization(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody CreateAuthRequest req
    ) {
        requirePlatformAdmin(principal);
        return catalogueService.createAuthorization(
                req.vendorName(), req.distributorName(), req.documentReference(),
                req.permittedProducts(), req.territory(), principal
        );
    }

    @PostMapping("/authorizations/{id}/approve")
    public SoftwareDistributionAuthorization approveAuthorization(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID id,
            @RequestBody(required = false) ApproveAuthRequest req
    ) {
        requirePlatformAdmin(principal);
        return catalogueService.approveAuthorization(
                id,
                req != null ? req.validFrom() : Instant.now(),
                req != null ? req.validUntil() : null,
                req != null ? req.notes() : "Approved by platform administrator",
                principal
        );
    }

    @GetMapping("/products")
    public List<SoftwareProduct> listProducts(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requirePlatformAdmin(principal);
        return catalogueService.listAllProductsAdmin();
    }

    @PostMapping("/products")
    public SoftwareProduct createProduct(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody CreateProductRequest req
    ) {
        requirePlatformAdmin(principal);
        return catalogueService.createProduct(
                req.code(), req.name(), req.productFamily(), req.vendorName(),
                req.operatingSystem(), req.licenseType(), req.description(),
                req.installGuide(), req.supportPolicy(), req.authorizationId(), principal
        );
    }

    @PostMapping("/products/{id}/variants")
    public SoftwareProductVariant addVariant(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody CreateVariantRequest req
    ) {
        requirePlatformAdmin(principal);
        return catalogueService.addVariant(
                id, req.code(), req.name(), req.version(), req.edition(), req.operatingSystem(), principal
        );
    }

    @PostMapping("/products/{id}/plans")
    public SoftwareSubscriptionPlan createPlan(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody CreatePlanRequest req
    ) {
        requirePlatformAdmin(principal);
        return catalogueService.createPlan(
                id, req.variantId(), req.code(), req.name(), req.billingModel(),
                req.durationDays(), req.startPolicy(), req.basePricePaise(), req.gstRatePct(), principal
        );
    }

    @PostMapping("/products/{id}/publish")
    public SoftwareProduct publishProduct(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID id
    ) {
        requirePlatformAdmin(principal);
        return catalogueService.publishProduct(id, principal);
    }

    @GetMapping("/licenses")
    public List<AdminMaskedLicenseView> listLicensesMasked(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size
    ) {
        requirePlatformAdmin(principal);
        int boundedSize = Math.min(Math.max(size, 1), 500);
        return keyRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(Math.max(page, 0), boundedSize)).stream()
                .map(k -> new AdminMaskedLicenseView(
                        k.getId(), k.getProductId(), k.getVariantId(), k.getPlanId(),
                        k.getMaskedKey(), k.getLast4(), k.getStatus(), k.getCreatedAt()
                ))
                .toList();
    }

    @PostMapping("/imports/csv")
    public SoftwareLicenseImportService.ImportResult importCsv(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody CsvImportRequest req
    ) {
        requirePlatformAdmin(principal);
        return importService.importCsvRows(req.filename(), req.csvContent(), req.confirmCommit(), principal);
    }

    @PostMapping("/imports/xlsx")
    public SoftwareLicenseImportService.ImportResult importXlsx(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody XlsxImportRequest req
    ) {
        requirePlatformAdmin(principal);
        byte[] bytes = Base64.getDecoder().decode(req.base64Content());
        return importService.importXlsxBytes(
                req.filename(),
                bytes,
                req.productCol() != null ? req.productCol() : 0,
                req.planCol() != null ? req.planCol() : 1,
                req.keyCol() != null ? req.keyCol() : 2,
                req.confirmCommit(),
                principal
        );
    }

    @GetMapping("/orders")
    public List<SoftwareOrder> listOrders(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size
    ) {
        requirePlatformAdmin(principal);
        int boundedSize = Math.min(Math.max(size, 1), 500);
        return orderRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(Math.max(page, 0), boundedSize));
    }

    @PostMapping("/orders/{orderId}/refund")
    public Map<String, Object> refundOrder(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID orderId,
            @RequestBody(required = false) RefundOrderRequest req
    ) {
        requirePlatformAdmin(principal);
        return orderService.initiateSoftwareRefund(orderId, req != null ? req.reason() : "Admin refund", principal);
    }

    @GetMapping("/deliveries")
    public List<SoftwareLicenseDelivery> listDeliveries(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size
    ) {
        requirePlatformAdmin(principal);
        int boundedSize = Math.min(Math.max(size, 1), 500);
        return deliveryRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(Math.max(page, 0), boundedSize));
    }

    @PostMapping("/deliveries/{deliveryId}/retry")
    public SoftwareLicenseDelivery retryDelivery(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID deliveryId
    ) {
        requirePlatformAdmin(principal);
        return orderService.retryDelivery(deliveryId, principal);
    }

    @GetMapping("/installers")
    public List<SoftwareInstaller> listInstallers(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requirePlatformAdmin(principal);
        return installerRepository.findAllByOrderByCreatedAtDesc();
    }

    @PostMapping("/installers")
    public SoftwareInstaller uploadInstaller(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody UploadInstallerRequest req
    ) {
        requirePlatformAdmin(principal);
        byte[] bytes = Base64.getDecoder().decode(req.base64Content());
        return installerService.registerInstallerBytes(
                req.productId(), req.variantId(), req.version(), req.filename(), bytes, req.publisherIdentity(), principal
        );
    }

    @PostMapping("/installers/{id}/publish")
    public SoftwareInstaller publishInstaller(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody PublishInstallerRequest req
    ) {
        requirePlatformAdmin(principal);
        return installerService.approveAndPublishInstaller(id, req.signatureStatus(), req.malwareScanStatus(), principal);
    }

    @GetMapping("/audit-events")
    public List<SoftwareAuditEvent> listAuditEvents(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size
    ) {
        requirePlatformAdmin(principal);
        int boundedSize = Math.min(Math.max(size, 1), 500);
        return auditRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(Math.max(page, 0), boundedSize));
    }

    @GetMapping("/readiness")
    public SoftwareStoreReadinessService.StoreReadinessStatus getReadiness(
            @AuthenticationPrincipal TrackoraPrincipal principal
    ) {
        requirePlatformAdmin(principal);
        if (readinessService == null) {
            return new SoftwareStoreReadinessService.StoreReadinessStatus(false, false, false, true, false, false, false, false, false, java.util.Map.of());
        }
        return readinessService.getReadiness();
    }

    private void requirePlatformAdmin(TrackoraPrincipal principal) {
        if (principal == null || principal.role() != UserRole.PLATFORM_SUPER_ADMIN) {
            throw new UnauthorizedException("Platform Super Admin privileges are required.");
        }
    }

    public record CreateAuthRequest(@NotBlank String vendorName, @NotBlank String distributorName, String documentReference, String permittedProducts, String territory) {}
    public record ApproveAuthRequest(Instant validFrom, Instant validUntil, String notes) {}
    public record CreateProductRequest(@NotBlank String code, @NotBlank String name, String productFamily, @NotBlank String vendorName, String operatingSystem, String licenseType, String description, String installGuide, String supportPolicy, UUID authorizationId) {}
    public record CreateVariantRequest(@NotBlank String code, @NotBlank String name, String version, String edition, String operatingSystem) {}
    public record CreatePlanRequest(UUID variantId, @NotBlank String code, @NotBlank String name, String billingModel, @Min(1) int durationDays, String startPolicy, @Min(0) long basePricePaise, BigDecimal gstRatePct) {}
    public record CsvImportRequest(@NotBlank String filename, @NotBlank String csvContent, boolean confirmCommit) {}
    public record XlsxImportRequest(@NotBlank String filename, @NotBlank String base64Content, Integer productCol, Integer planCol, Integer keyCol, boolean confirmCommit) {}
    public record RefundOrderRequest(String reason) {}
    public record UploadInstallerRequest(@NotNull UUID productId, UUID variantId, String version, @NotBlank String filename, @NotBlank String base64Content, String publisherIdentity) {}
    public record PublishInstallerRequest(@NotBlank String signatureStatus, @NotBlank String malwareScanStatus) {}

    public record AdminMaskedLicenseView(UUID id, UUID productId, UUID variantId, UUID planId, String maskedKey, String last4, String status, Instant createdAt) {}

    public record StoreAdminSummary(
            long totalProducts,
            long publishedProducts,
            long availableLicenses,
            long assignedLicenses,
            long quarantinedLicenses,
            long revokedLicenses,
            long totalOrders,
            long fulfilledOrders,
            long outOfStockOrders,
            long failedDeliveries
    ) {}
}
