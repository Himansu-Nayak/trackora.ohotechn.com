package com.ohotech.trackora.trackora_api.store.service;

import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareAuditEvent;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareDistributionAuthorization;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareProduct;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareProductVariant;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareSubscriptionPlan;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareAuditEventRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareDistributionAuthorizationRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareInstallerRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareProductRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareProductVariantRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareSubscriptionPlanRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class SoftwareCatalogueService {

    private final SoftwareDistributionAuthorizationRepository authRepository;
    private final SoftwareProductRepository productRepository;
    private final SoftwareProductVariantRepository variantRepository;
    private final SoftwareSubscriptionPlanRepository planRepository;
    private final SoftwareInstallerRepository installerRepository;
    private final SoftwareAuditEventRepository auditRepository;

    public SoftwareCatalogueService(
            SoftwareDistributionAuthorizationRepository authRepository,
            SoftwareProductRepository productRepository,
            SoftwareProductVariantRepository variantRepository,
            SoftwareSubscriptionPlanRepository planRepository,
            SoftwareInstallerRepository installerRepository,
            SoftwareAuditEventRepository auditRepository
    ) {
        this.authRepository = authRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.planRepository = planRepository;
        this.installerRepository = installerRepository;
        this.auditRepository = auditRepository;
    }

    @Cacheable("storeCatalogue")
    public List<ProductCatalogueItem> listPublicPublishedProducts() {
        Instant now = Instant.now();
        return productRepository.findAllBySalesStatusOrderByCreatedAtDesc("PUBLISHED").stream()
                .filter(p -> isDistributionApproved(p, now))
                .map(p -> new ProductCatalogueItem(
                        p,
                        variantRepository.findAllByProductIdOrderByCreatedAtAsc(p.getId()),
                        planRepository.findAllByProductIdAndActiveTrueOrderByBasePricePaiseAsc(p.getId())
                ))
                .toList();
    }

    public List<SoftwareProduct> listAllProductsAdmin() {
        return productRepository.findAllByOrderByCreatedAtDesc();
    }

    public long countProducts() {
        return productRepository.count();
    }

    public long countPublishedProducts() {
        return productRepository.countBySalesStatus("PUBLISHED");
    }

    public List<SoftwareDistributionAuthorization> listAuthorizations() {
        return authRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public SoftwareDistributionAuthorization createAuthorization(
            String vendorName,
            String distributorName,
            String documentReference,
            String permittedProducts,
            String territory,
            TrackoraPrincipal actor
    ) {
        SoftwareDistributionAuthorization saved = authRepository.save(
                new SoftwareDistributionAuthorization(vendorName, distributorName, documentReference, permittedProducts, territory)
        );
        recordAudit(null, actor, "DISTRIBUTION_AUTH_CREATED", "AUTHORIZATION", saved.getId().toString(),
                "Vendor=" + vendorName + ", Ref=" + documentReference);
        return saved;
    }

    @Transactional
    @CacheEvict(value = "storeCatalogue", allEntries = true)
    public SoftwareDistributionAuthorization approveAuthorization(
            UUID authId,
            Instant validFrom,
            Instant validUntil,
            String notes,
            TrackoraPrincipal actor
    ) {
        SoftwareDistributionAuthorization auth = authRepository.findById(authId)
                .orElseThrow(() -> new ResourceNotFoundException("Distribution authorization not found."));
        if (auth.getDocumentReference() == null || auth.getDocumentReference().isBlank()) {
            throw new IllegalStateException("Cannot approve distribution rights without a documentary authorization reference.");
        }
        auth.approve(actor.userId(), validFrom, validUntil, notes);
        SoftwareDistributionAuthorization saved = authRepository.save(auth);
        recordAudit(null, actor, "DISTRIBUTION_AUTH_APPROVED", "AUTHORIZATION", authId.toString(),
                "Approved with document ref " + auth.getDocumentReference());
        return saved;
    }

    @Transactional
    public SoftwareProduct createProduct(
            String code,
            String name,
            String productFamily,
            String vendorName,
            String operatingSystem,
            String licenseType,
            String description,
            String installGuide,
            String supportPolicy,
            UUID authorizationId,
            TrackoraPrincipal actor
    ) {
        SoftwareProduct product = new SoftwareProduct(
                code.trim().toUpperCase(Locale.ROOT),
                name.trim(),
                productFamily,
                vendorName.trim(),
                operatingSystem,
                licenseType,
                description,
                installGuide,
                supportPolicy,
                authorizationId
        );
        SoftwareProduct saved = productRepository.save(product);
        recordAudit(null, actor, "SOFTWARE_PRODUCT_CREATED", "PRODUCT", saved.getId().toString(), "Code=" + saved.getCode());
        return saved;
    }

    @Transactional
    public SoftwareProductVariant addVariant(
            UUID productId,
            String code,
            String name,
            String version,
            String edition,
            String operatingSystem,
            TrackoraPrincipal actor
    ) {
        productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Software product not found."));
        SoftwareProductVariant saved = variantRepository.save(new SoftwareProductVariant(
                productId, code.trim().toUpperCase(Locale.ROOT), name.trim(), version, edition, operatingSystem
        ));
        recordAudit(null, actor, "SOFTWARE_VARIANT_CREATED", "VARIANT", saved.getId().toString(), "Name=" + name);
        return saved;
    }

    @Transactional
    @CacheEvict(value = "storeCatalogue", allEntries = true)
    public SoftwareSubscriptionPlan createPlan(
            UUID productId,
            UUID variantId,
            String code,
            String name,
            String billingModel,
            int durationDays,
            String startPolicy,
            long basePricePaise,
            BigDecimal gstRatePct,
            TrackoraPrincipal actor
    ) {
        productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Software product not found."));
        if (durationDays <= 0 || basePricePaise < 0) {
            throw new IllegalArgumentException("Duration must be positive and price cannot be negative.");
        }
        SoftwareSubscriptionPlan saved = planRepository.save(new SoftwareSubscriptionPlan(
                productId, variantId, code.trim().toUpperCase(Locale.ROOT), name.trim(),
                billingModel, durationDays, startPolicy, basePricePaise, gstRatePct
        ));
        recordAudit(null, actor, "SOFTWARE_PLAN_CREATED", "PLAN", saved.getId().toString(),
                "Code=" + saved.getCode() + ", PricePaise=" + basePricePaise + ", Days=" + durationDays);
        return saved;
    }

    @Transactional
    @CacheEvict(value = "storeCatalogue", allEntries = true)
    public SoftwareProduct publishProduct(UUID productId, TrackoraPrincipal actor) {
        SoftwareProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Software product not found."));
        if (!isDistributionApproved(product, Instant.now())) {
            throw new IllegalStateException("Cannot publish product without an APPROVED, active distribution authorization.");
        }
        var plans = planRepository.findAllByProductIdAndActiveTrueOrderByBasePricePaiseAsc(productId);
        if (plans.isEmpty()) {
            throw new IllegalStateException("Cannot publish product without at least one active software subscription plan.");
        }
        var publishedInstallers = installerRepository.findAllByProductIdAndApprovalStatusOrderByCreatedAtDesc(productId, "PUBLISHED");
        if (publishedInstallers.isEmpty()) {
            throw new IllegalStateException("Cannot publish product without at least one PUBLISHED, verified installer.");
        }
        product.setSalesStatus("PUBLISHED");
        SoftwareProduct saved = productRepository.save(product);
        recordAudit(null, actor, "SOFTWARE_PRODUCT_PUBLISHED", "PRODUCT", productId.toString(), "Code=" + product.getCode());
        return saved;
    }

    public boolean isDistributionApproved(SoftwareProduct product, Instant now) {
        if (product.getAuthorizationId() == null) return false;
        return authRepository.findById(product.getAuthorizationId())
                .map(a -> a.isCurrentlyApproved(now))
                .orElse(false);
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

    public record ProductCatalogueItem(
            SoftwareProduct product,
            List<SoftwareProductVariant> variants,
            List<SoftwareSubscriptionPlan> plans
    ) {
    }
}
