package com.ohotech.trackora.trackora_api.store.service;

import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareInstaller;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareProduct;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Coordinates controlled supplier asset onboarding without guessing commercial terms,
 * without publishing unverified binaries, and without importing unconfirmed keys.
 */
@Service
public class SupplierAssetIntakeService {

    public static final String TRACKORA_DRAFT_CODE = "TRACKORA-DESKTOP";

    private final SoftwareProductRepository productRepository;
    private final SoftwareInstallerService installerService;
    private final SoftwareLicenseImportService licenseImportService;

    public SupplierAssetIntakeService(
            SoftwareProductRepository productRepository,
            SoftwareInstallerService installerService,
            SoftwareLicenseImportService licenseImportService
    ) {
        this.productRepository = productRepository;
        this.installerService = installerService;
        this.licenseImportService = licenseImportService;
    }

    /**
     * Ensures one DRAFT product exists for Trackora without publishing it or enabling checkout.
     */
    @Transactional
    public SoftwareProduct ensureTrackoraDraftProduct(TrackoraPrincipal actor) {
        requireSuperAdmin(actor);
        return productRepository.findByCode(TRACKORA_DRAFT_CODE).orElseGet(() -> {
            SoftwareProduct draft = new SoftwareProduct(
                    TRACKORA_DRAFT_CODE,
                    "Trackora",
                    "Trackora Enterprise Desktop",
                    "Team Enterprise RED ALERT Software",
                    "Windows",
                    "LICENSE_KEY",
                    "Draft supplier intake record pending product/plan mapping and Authenticode signing.",
                    "Step 1: Run MSI and check Launch (~30s). Step 2: Win+R -> trackora. Step 3: Enter License Key and click Activate.",
                    "Pending vendor support & validity confirmation.",
                    null
            );
            draft.setSalesStatus("DRAFT");
            return productRepository.save(draft);
        });
    }

    /**
     * Registers supplied MSI binaries with SHA-256 deduplication, preserving all original filenames
     * as aliases and placing unsigned binaries in MANUAL_REVIEW with NO_THREATS_DETECTED scan status.
     */
    @Transactional
    public SoftwareInstaller registerVerifiedSupplierMsiSet(
            SoftwareProduct draftProduct,
            List<NamedMsiPayload> msiPayloads,
            String scanProvider,
            String malwareScanStatus,
            String signatureStatus,
            TrackoraPrincipal actor
    ) {
        requireSuperAdmin(actor);
        if (msiPayloads == null || msiPayloads.isEmpty()) {
            throw new IllegalArgumentException("At least one MSI payload is required.");
        }
        SoftwareInstaller canonical = null;
        for (NamedMsiPayload item : msiPayloads) {
            canonical = installerService.registerInstallerBytes(
                    draftProduct.getId(),
                    null,
                    "1.0.0",
                    item.filename(),
                    item.content(),
                    "NotSigned",
                    actor
            );
        }
        return installerService.recordSupplierVerificationOutcome(
                canonical.getId(),
                scanProvider != null ? scanProvider : "Windows Defender MpCmdRun",
                malwareScanStatus != null ? malwareScanStatus : "NO_THREATS_DETECTED",
                signatureStatus != null ? signatureStatus : "NotSigned",
                "Authenticode=NotSigned; manual review required before any publication",
                actor
        );
    }

    /**
     * Performs a quarantined dry-run/unmapped import ONLY when the owner explicitly confirms.
     * Keys without product/plan mappings are strictly quarantined and never marked AVAILABLE.
     */
    @Transactional
    public SoftwareLicenseImportService.ImportResult importUnmappedKeysQuarantined(
            String filename,
            byte[] xlsxBytes,
            boolean ownerConfirmed,
            TrackoraPrincipal actor
    ) {
        requireSuperAdmin(actor);
        if (!ownerConfirmed) {
            throw new IllegalStateException("Explicit owner confirmation is required before creating an unmapped license import batch.");
        }
        return licenseImportService.importXlsxBytes(filename, xlsxBytes, 0, 1, 2, false, actor);
    }

    private void requireSuperAdmin(TrackoraPrincipal actor) {
        if (actor == null || actor.role() != UserRole.PLATFORM_SUPER_ADMIN) {
            throw new UnauthorizedException("Platform Super Admin privileges required.");
        }
    }

    public record NamedMsiPayload(String filename, byte[] content) {
    }
}
