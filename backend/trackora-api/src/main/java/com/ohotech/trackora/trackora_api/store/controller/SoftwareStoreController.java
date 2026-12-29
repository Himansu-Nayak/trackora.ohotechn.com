package com.ohotech.trackora.trackora_api.store.controller;

import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareDownloadToken;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareInstaller;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseKey;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareOrder;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareSubscription;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseAssignmentRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseKeyRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareOrderRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareSubscriptionRepository;
import com.ohotech.trackora.trackora_api.store.service.SoftwareCatalogueService;
import com.ohotech.trackora.trackora_api.store.service.SoftwareInstallerService;
import com.ohotech.trackora.trackora_api.store.service.SoftwareStoreOrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/store")
public class SoftwareStoreController {

    private final SoftwareCatalogueService catalogueService;
    private final SoftwareStoreOrderService orderService;
    private final SoftwareInstallerService installerService;
    private final SoftwareOrderRepository orderRepository;
    private final SoftwareLicenseAssignmentRepository assignmentRepository;
    private final SoftwareLicenseKeyRepository keyRepository;
    private final SoftwareSubscriptionRepository subscriptionRepository;

    public SoftwareStoreController(
            SoftwareCatalogueService catalogueService,
            SoftwareStoreOrderService orderService,
            SoftwareInstallerService installerService,
            SoftwareOrderRepository orderRepository,
            SoftwareLicenseAssignmentRepository assignmentRepository,
            SoftwareLicenseKeyRepository keyRepository,
            SoftwareSubscriptionRepository subscriptionRepository
    ) {
        this.catalogueService = catalogueService;
        this.orderService = orderService;
        this.installerService = installerService;
        this.orderRepository = orderRepository;
        this.assignmentRepository = assignmentRepository;
        this.keyRepository = keyRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @GetMapping("/products")
    public List<SoftwareCatalogueService.ProductCatalogueItem> listPublishedProducts() {
        return catalogueService.listPublicPublishedProducts();
    }

    @PostMapping("/orders")
    public ResponseEntity<SoftwareStoreOrderService.StoreOrderResult> createOrder(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody CreateStoreOrderRequest request
    ) {
        UUID orgId = requireOrgId(principal);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(
                orgId,
                request.planCode(),
                request.quantity() != null ? request.quantity() : 1,
                request.billingGstin(),
                request.billingAddress(),
                request.placeOfSupply(),
                principal
        ));
    }

    @GetMapping("/orders")
    public List<SoftwareOrder> listOrders(@AuthenticationPrincipal TrackoraPrincipal principal) {
        return orderRepository.findAllByOrganisationIdOrderByCreatedAtDesc(requireOrgId(principal));
    }

    @GetMapping("/orders/{orderId}")
    public SoftwareOrder getOrder(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID orderId
    ) {
        return orderRepository.findByIdAndOrganisationId(orderId, requireOrgId(principal))
                .orElseThrow(() -> new ResourceNotFoundException("Software order not found for your organisation."));
    }

    @GetMapping("/licenses")
    public List<CustomerLicenseView> listLicenses(@AuthenticationPrincipal TrackoraPrincipal principal) {
        UUID orgId = requireOrgId(principal);
        return assignmentRepository.findAllByOrganisationIdOrderByAssignedAtDesc(orgId).stream()
                .map(a -> {
                    SoftwareLicenseKey k = keyRepository.findById(a.getLicenseKeyId()).orElse(null);
                    return new CustomerLicenseView(
                            a.getId(),
                            a.getOrderId(),
                            a.getProductId(),
                            a.getVariantId(),
                            k != null ? k.getMaskedKey() : "****",
                            k != null ? k.getStatus() : "UNKNOWN",
                            a.getAssignedAt(),
                            a.getRevokedAt()
                    );
                })
                .toList();
    }

    @PostMapping("/licenses/{assignmentId}/reveal")
    public Map<String, String> revealLicenseKey(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID assignmentId
    ) {
        String key = orderService.revealLicenseKey(assignmentId, principal);
        return Map.of("assignmentId", assignmentId.toString(), "licenseKey", key);
    }

    @GetMapping("/subscriptions")
    public List<SoftwareSubscription> listSubscriptions(@AuthenticationPrincipal TrackoraPrincipal principal) {
        return subscriptionRepository.findAllByOrganisationIdOrderByCreatedAtDesc(requireOrgId(principal));
    }

    @GetMapping("/products/{productId}/installers")
    public List<SoftwareInstaller> listInstallers(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID productId
    ) {
        return installerService.listPublishedInstallersForCustomer(requireOrgId(principal), productId);
    }

    @PostMapping("/installers/{installerId}/download-token")
    public SoftwareDownloadToken issueDownloadToken(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID installerId
    ) {
        return installerService.issueDownloadToken(installerId, principal);
    }

    @GetMapping("/downloads/{token}")
    public ResponseEntity<byte[]> downloadInstaller(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable String token
    ) {
        var payload = installerService.consumeTokenAndReadBytes(token, principal);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + payload.filename() + "\"")
                .contentType(MediaType.parseMediaType(payload.mimeType()))
                .body(payload.bytes());
    }

    private UUID requireOrgId(TrackoraPrincipal principal) {
        if (principal == null || principal.organisationId() == null) {
            throw new UnauthorizedException("Organisation context is required.");
        }
        return principal.organisationId();
    }

    public record CreateStoreOrderRequest(
            @NotBlank String planCode,
            @Min(1) @Max(50) Integer quantity,
            String billingGstin,
            String billingAddress,
            String placeOfSupply
    ) {
    }

    public record CustomerLicenseView(
            UUID assignmentId,
            UUID orderId,
            UUID productId,
            UUID variantId,
            String maskedKey,
            String keyStatus,
            Instant assignedAt,
            Instant revokedAt
    ) {
    }
}
