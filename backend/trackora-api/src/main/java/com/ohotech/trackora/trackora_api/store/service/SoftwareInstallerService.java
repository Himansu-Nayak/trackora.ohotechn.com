package com.ohotech.trackora.trackora_api.store.service;

import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareAuditEvent;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareDownloadToken;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareInstaller;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareAuditEventRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareDownloadTokenRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareInstallerRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseAssignmentRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareProductRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareSubscriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class SoftwareInstallerService {

    private static final long TOKEN_TTL_SECONDS = 900L; // 15 minutes

    private final SoftwareInstallerRepository installerRepository;
    private final SoftwareProductRepository productRepository;
    private final SoftwareLicenseAssignmentRepository assignmentRepository;
    private final SoftwareDownloadTokenRepository tokenRepository;
    private final SoftwareAuditEventRepository auditRepository;
    private final Path storageBaseDir;
    private InstallerSecurityScanner securityScanner = new UnconfiguredFailClosedInstallerScanner();
    private SoftwareSubscriptionRepository subscriptionRepository;

    @Autowired(required = false)
    public void setSecurityScanner(InstallerSecurityScanner securityScanner) {
        if (securityScanner != null) {
            this.securityScanner = securityScanner;
        }
    }

    @Autowired(required = false)
    public void setSubscriptionRepository(SoftwareSubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    @Autowired
    public SoftwareInstallerService(
            SoftwareInstallerRepository installerRepository,
            SoftwareProductRepository productRepository,
            SoftwareLicenseAssignmentRepository assignmentRepository,
            SoftwareDownloadTokenRepository tokenRepository,
            SoftwareAuditEventRepository auditRepository,
            @Value("${trackora.store.installer-storage-dir:}") String configuredStorageDir
    ) {
        this.installerRepository = installerRepository;
        this.productRepository = productRepository;
        this.assignmentRepository = assignmentRepository;
        this.tokenRepository = tokenRepository;
        this.auditRepository = auditRepository;
        Path rawDir = (configuredStorageDir != null && !configuredStorageDir.isBlank())
                ? Path.of(configuredStorageDir.trim())
                : Path.of(System.getProperty("user.home"), ".trackora-private-installers");
        this.storageBaseDir = rawDir.toAbsolutePath().normalize();
    }

    @Transactional
    public SoftwareInstaller registerInstallerBytes(
            UUID productId,
            UUID variantId,
            String version,
            String originalFilename,
            byte[] content,
            String publisherIdentity,
            TrackoraPrincipal actor
    ) {
        productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Software product not found."));
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new IllegalArgumentException("Installer filename is required.");
        }
        String cleanName = Path.of(originalFilename).getFileName().toString();
        String lower = cleanName.toLowerCase(Locale.ROOT);
        if (!lower.endsWith(".msi") && !lower.endsWith(".exe")) {
            throw new IllegalArgumentException("Only .msi and .exe installers are permitted.");
        }
        if (content == null || content.length < 4) {
            throw new IllegalArgumentException("Installer binary is empty or invalid.");
        }
        validateBinarySignature(lower, content);

        String sha256 = sha256Hex(content);
        var existingSameHash = installerRepository.findFirstByProductIdAndSha256Checksum(productId, sha256);
        if (existingSameHash.isPresent()) {
            SoftwareInstaller existing = existingSameHash.get();
            existing.addFilenameAlias(cleanName);
            SoftwareInstaller updated = installerRepository.save(existing);
            recordAudit(null, actor, "INSTALLER_ALIAS_REGISTERED", "INSTALLER",
                    updated.getId() != null ? updated.getId().toString() : cleanName,
                    "Alias=" + cleanName + ", CanonicalSHA256=" + sha256);
            return updated;
        }

        String storageKey = productId + "/" + UUID.randomUUID() + "-" + cleanName;
        Path target = storageBaseDir.resolve(storageKey).normalize();
        if (!target.startsWith(storageBaseDir)) {
            throw new SecurityException("Invalid installer storage path.");
        }
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, content);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to persist installer to private storage.", ex);
        }

        SoftwareInstaller installer = new SoftwareInstaller(
                productId,
                variantId,
                version != null ? version.trim() : "1.0.0",
                cleanName,
                content.length,
                lower.endsWith(".msi") ? "application/x-msi" : "application/vnd.microsoft.portable-executable",
                sha256,
                storageKey,
                publisherIdentity
        );
        installer.addFilenameAlias(cleanName);
        var scanOutcome = securityScanner.scanInstaller(cleanName, content);
        installer.recordScanOutcome(
                scanOutcome.scanProvider(),
                scanOutcome.malwareScanStatus(),
                scanOutcome.signatureStatus(),
                scanOutcome.certificateInfo()
        );
        installer = installerRepository.save(installer);
        recordAudit(null, actor, "INSTALLER_UPLOADED", "INSTALLER",
                installer.getId() != null ? installer.getId().toString() : cleanName,
                "File=" + cleanName + ", SHA256=" + sha256);
        return installer;
    }

    @Transactional
    @CacheEvict(value = "storeCatalogue", allEntries = true)
    public SoftwareInstaller approveAndPublishInstaller(
            UUID installerId,
            String signatureStatus,
            String malwareScanStatus,
            TrackoraPrincipal actor
    ) {
        SoftwareInstaller installer = installerRepository.findById(installerId)
                .orElseThrow(() -> new ResourceNotFoundException("Installer not found."));
        if (!"CLEAN".equalsIgnoreCase(installer.getMalwareScanStatus())) {
            throw new IllegalStateException("Cannot publish installer: actual scanner status is " + installer.getMalwareScanStatus() + " (must be CLEAN).");
        }
        if (!"CLEAN".equalsIgnoreCase(malwareScanStatus)) {
            throw new IllegalStateException("Cannot publish installer unless malware scan status is CLEAN.");
        }
        installer.markApprovedAndPublished(actor.userId(), signatureStatus, "CLEAN");
        SoftwareInstaller saved = installerRepository.save(installer);
        recordAudit(null, actor, "INSTALLER_PUBLISHED", "INSTALLER", installerId.toString(),
                "SHA256=" + installer.getSha256Checksum());
        return saved;
    }

    @Transactional
    public SoftwareInstaller recordSupplierVerificationOutcome(
            UUID installerId,
            String scanProvider,
            String malwareScanStatus,
            String signatureStatus,
            String certificateInfo,
            TrackoraPrincipal actor
    ) {
        SoftwareInstaller installer = installerRepository.findById(installerId)
                .orElseThrow(() -> new ResourceNotFoundException("Installer not found."));
        installer.recordScanOutcome(scanProvider, malwareScanStatus, signatureStatus, certificateInfo);
        SoftwareInstaller saved = installerRepository.save(installer);
        recordAudit(null, actor, "INSTALLER_SCAN_RECORDED", "INSTALLER",
                saved.getId() != null ? saved.getId().toString() : installer.getFilename(),
                "Provider=" + scanProvider + ", Scan=" + malwareScanStatus + ", Sig=" + signatureStatus + ", Approval=" + saved.getApprovalStatus());
        return saved;
    }

    public List<SoftwareInstaller> listPublishedInstallersForCustomer(UUID organisationId, UUID productId) {
        if (!assignmentRepository.existsByOrganisationIdAndProductIdAndRevokedAtIsNull(organisationId, productId)) {
            throw new UnauthorizedException("Active software license assignment required to view installers.");
        }
        return installerRepository.findAllByProductIdAndApprovalStatusOrderByCreatedAtDesc(productId, "PUBLISHED");
    }

    @Transactional
    public SoftwareDownloadToken issueDownloadToken(UUID installerId, TrackoraPrincipal actor) {
        if (actor == null || actor.organisationId() == null) {
            throw new UnauthorizedException("Organisation context required.");
        }
        SoftwareInstaller installer = installerRepository.findById(installerId)
                .orElseThrow(() -> new ResourceNotFoundException("Installer not found."));
        if (!"PUBLISHED".equals(installer.getApprovalStatus())) {
            throw new UnauthorizedException("Installer is not approved/published for customer download.");
        }
        if (!assignmentRepository.existsByOrganisationIdAndProductIdAndRevokedAtIsNull(
                actor.organisationId(), installer.getProductId())) {
            throw new UnauthorizedException("Your organisation does not hold an active license for this software.");
        }
        if (subscriptionRepository != null) {
            Instant now = Instant.now();
            boolean hasEligibleSub = subscriptionRepository.findAllByOrganisationIdOrderByCreatedAtDesc(actor.organisationId()).stream()
                    .filter(s -> s.getProductId().equals(installer.getProductId()))
                    .anyMatch(s -> "ACTIVE".equals(s.getStatus()) && (s.getExpiresAt() == null || !now.isAfter(s.getExpiresAt())));
            if (!hasEligibleSub) {
                throw new UnauthorizedException("Software subscription is expired, refunded, or inactive.");
            }
        }

        String token = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        SoftwareDownloadToken saved = tokenRepository.save(new SoftwareDownloadToken(
                token, installerId, actor.organisationId(), actor.userId(),
                Instant.now().plusSeconds(TOKEN_TTL_SECONDS)
        ));
        recordAudit(actor.organisationId(), actor, "DOWNLOAD_TOKEN_ISSUED", "INSTALLER", installerId.toString(),
                "Token issued with 15m TTL");
        return saved;
    }

    @Transactional
    public InstallerDownloadPayload consumeTokenAndReadBytes(String token, TrackoraPrincipal actor) {
        SoftwareDownloadToken dt = tokenRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid download token."));
        if (actor == null || actor.organisationId() == null || !dt.getOrganisationId().equals(actor.organisationId())) {
            throw new UnauthorizedException("Download token does not belong to your organisation.");
        }
        if (dt.getUsedAt() != null) {
            throw new UnauthorizedException("Download token has already been used.");
        }
        if (Instant.now().isAfter(dt.getExpiresAt())) {
            throw new UnauthorizedException("Download token has expired.");
        }
        SoftwareInstaller installer = installerRepository.findById(dt.getInstallerId())
                .orElseThrow(() -> new ResourceNotFoundException("Installer not found."));
        if (!"PUBLISHED".equals(installer.getApprovalStatus())) {
            throw new UnauthorizedException("Installer is no longer published for customer download.");
        }
        if (!assignmentRepository.existsByOrganisationIdAndProductIdAndRevokedAtIsNull(
                actor.organisationId(), installer.getProductId())) {
            throw new UnauthorizedException("Your organisation no longer holds an active license for this software.");
        }
        if (subscriptionRepository != null) {
            Instant now = Instant.now();
            boolean hasEligibleSub = subscriptionRepository.findAllByOrganisationIdOrderByCreatedAtDesc(actor.organisationId()).stream()
                    .filter(s -> s.getProductId().equals(installer.getProductId()))
                    .anyMatch(s -> "ACTIVE".equals(s.getStatus()) && (s.getExpiresAt() == null || !now.isAfter(s.getExpiresAt())));
            if (!hasEligibleSub) {
                throw new UnauthorizedException("Software subscription is expired, refunded, or revoked.");
            }
        }
        Path resolved = storageBaseDir.resolve(installer.getStorageReference()).normalize();
        if (!resolved.startsWith(storageBaseDir) || !Files.exists(resolved)) {
            throw new ResourceNotFoundException("Installer file unavailable in private storage.");
        }
        dt.markUsed();
        tokenRepository.save(dt);
        try {
            byte[] bytes = Files.readAllBytes(resolved);
            recordAudit(actor.organisationId(), actor, "INSTALLER_DOWNLOADED", "INSTALLER",
                    installer.getId() != null ? installer.getId().toString() : installer.getFilename(),
                    "File=" + installer.getFilename());
            return new InstallerDownloadPayload(installer.getFilename(), installer.getMimeType(), bytes);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read installer binary.", ex);
        }
    }

    private void validateBinarySignature(String lowerFilename, byte[] content) {
        if (lowerFilename.endsWith(".msi")) {
            // OLE2 Compound File magic: D0 CF 11 E0
            boolean isOle2 = (content[0] & 0xFF) == 0xD0 && (content[1] & 0xFF) == 0xCF
                    && (content[2] & 0xFF) == 0x11 && (content[3] & 0xFF) == 0xE0;
            if (!isOle2) {
                throw new IllegalArgumentException("Invalid MSI binary header (expected OLE2 D0 CF 11 E0).");
            }
        } else if (lowerFilename.endsWith(".exe")) {
            boolean isMz = content[0] == 'M' && content[1] == 'Z';
            if (!isMz) {
                throw new IllegalArgumentException("Invalid EXE binary header (expected MZ).");
            }
        }
    }

    private String sha256Hex(byte[] data) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(data);
            return HexFormat.of().formatHex(digest);
        } catch (Exception ex) {
            throw new IllegalStateException("SHA-256 unavailable.", ex);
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

    public record InstallerDownloadPayload(String filename, String mimeType, byte[] bytes) {
    }
}
