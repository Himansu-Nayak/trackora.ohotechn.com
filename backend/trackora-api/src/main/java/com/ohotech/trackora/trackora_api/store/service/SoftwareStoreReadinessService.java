package com.ohotech.trackora.trackora_api.store.service;

import com.ohotech.trackora.trackora_api.billing.service.PaymentGatewayAdapter;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareInstaller;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareInstallerRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseKeyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reports safe, secret-free operational readiness for each Software Store dependency.
 * Never exposes secret values and never reports unconfigured dependencies as healthy.
 */
@Service
public class SoftwareStoreReadinessService {

    public enum DependencyState {
        CONFIGURED,
        UNCONFIGURED,
        UNAVAILABLE,
        INVALID,
        PENDING_VERIFICATION
    }

    public record DependencyCheck(DependencyState state, String detail) {
    }

    private final LicenseKeyCryptoService cryptoService;
    private final PaymentGatewayAdapter paymentGatewayAdapter;
    private final InstallerSecurityScanner installerSecurityScanner;
    private final LicenseActivationProvider activationProvider;
    private final boolean liveCheckoutEnabled;
    private final boolean emailConfigured;
    private final Path installerStorageDir;

    private DataSource dataSource;
    private SoftwareInstallerRepository installerRepository;
    private SoftwareLicenseKeyRepository licenseKeyRepository;

    @Autowired(required = false)
    public void setDataSource(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Autowired(required = false)
    public void setInstallerRepository(SoftwareInstallerRepository installerRepository) {
        this.installerRepository = installerRepository;
    }

    @Autowired(required = false)
    public void setLicenseKeyRepository(SoftwareLicenseKeyRepository licenseKeyRepository) {
        this.licenseKeyRepository = licenseKeyRepository;
    }

    @Autowired
    public SoftwareStoreReadinessService(
            LicenseKeyCryptoService cryptoService,
            PaymentGatewayAdapter paymentGatewayAdapter,
            InstallerSecurityScanner installerSecurityScanner,
            LicenseActivationProvider activationProvider,
            @Value("${trackora.payment.cashfree.live-checkout-enabled:false}") boolean liveCheckoutEnabled,
            @Value("${trackora.mail.resend-api-key:}") String resendApiKey,
            @Value("${spring.mail.host:}") String mailHost,
            @Value("${trackora.store.installer-storage-dir:}") String configuredStorageDir
    ) {
        this.cryptoService = cryptoService;
        this.paymentGatewayAdapter = paymentGatewayAdapter;
        this.installerSecurityScanner = installerSecurityScanner;
        this.activationProvider = activationProvider;
        this.liveCheckoutEnabled = liveCheckoutEnabled;
        this.emailConfigured = (resendApiKey != null && !resendApiKey.isBlank())
                || (mailHost != null && !mailHost.isBlank());
        Path rawDir = (configuredStorageDir != null && !configuredStorageDir.isBlank())
                ? Path.of(configuredStorageDir.trim())
                : Path.of(System.getProperty("user.home"), ".trackora-private-installers");
        this.installerStorageDir = rawDir.toAbsolutePath().normalize();
    }

    public StoreReadinessStatus getReadiness() {
        Map<String, DependencyCheck> checks = new LinkedHashMap<>();

        DependencyCheck encCheck = checkEncryption();
        DependencyCheck hmacCheck = checkHmac();
        DependencyCheck dbCheck = checkDatabase();
        DependencyCheck cashfreeCheck = checkCashfree();
        DependencyCheck emailCheck = emailConfigured
                ? new DependencyCheck(DependencyState.PENDING_VERIFICATION, "Credentials present; live provider send unverified")
                : new DependencyCheck(DependencyState.UNCONFIGURED, "RESEND_API_KEY and MAIL_HOST unset");
        DependencyCheck scannerCheck = (installerSecurityScanner != null
                && !(installerSecurityScanner instanceof UnconfiguredFailClosedInstallerScanner))
                ? new DependencyCheck(DependencyState.CONFIGURED, "External malware scanner active")
                : new DependencyCheck(DependencyState.UNAVAILABLE, "No malware scanner binary configured; fail-closed");
        DependencyCheck storageCheck = checkPrivateStorage();
        DependencyCheck installerCheck = checkInstallers();
        DependencyCheck vendorCheck = (activationProvider != null && activationProvider.supportsRemoteRevocation())
                ? new DependencyCheck(DependencyState.CONFIGURED, "Vendor activation/revocation API configured")
                : new DependencyCheck(DependencyState.UNCONFIGURED, "Vendor activation API not configured");
        DependencyCheck inventoryCheck = checkInventory();

        checks.put("encryption", encCheck);
        checks.put("hmac", hmacCheck);
        checks.put("database", dbCheck);
        checks.put("paymentSandbox", cashfreeCheck);
        checks.put("emailProvider", emailCheck);
        checks.put("malwareScanner", scannerCheck);
        checks.put("privateStorage", storageCheck);
        checks.put("installerApproval", installerCheck);
        checks.put("vendorActivation", vendorCheck);
        checks.put("licenseInventory", inventoryCheck);

        boolean encReady = encCheck.state() == DependencyState.CONFIGURED;
        boolean hmacReady = hmacCheck.state() == DependencyState.CONFIGURED;
        boolean cashfreeReady = cashfreeCheck.state() == DependencyState.CONFIGURED || cashfreeCheck.state() == DependencyState.PENDING_VERIFICATION;
        boolean scannerReady = scannerCheck.state() == DependencyState.CONFIGURED;
        boolean storageReady = storageCheck.state() == DependencyState.CONFIGURED || storageCheck.state() == DependencyState.PENDING_VERIFICATION;
        boolean vendorRevocationSupported = vendorCheck.state() == DependencyState.CONFIGURED;

        return new StoreReadinessStatus(
                encReady,
                hmacReady,
                cashfreeReady,
                !liveCheckoutEnabled,
                emailConfigured,
                scannerReady,
                storageReady,
                vendorRevocationSupported,
                encReady && hmacReady && cashfreeReady && emailConfigured && scannerReady && storageReady,
                checks
        );
    }

    private DependencyCheck checkEncryption() {
        if (cryptoService == null || !cryptoService.isConfigured()) {
            return new DependencyCheck(DependencyState.UNCONFIGURED, "STORE_LICENSE_ENC_KEY unset");
        }
        try {
            String probe = "TRACKORA-READINESS-PROBE";
            String decrypted = cryptoService.decrypt(cryptoService.encrypt(probe));
            if (probe.equals(decrypted)) {
                return new DependencyCheck(DependencyState.CONFIGURED, "AES-256-GCM key version v" + cryptoService.getKeyVersion());
            }
            return new DependencyCheck(DependencyState.INVALID, "AES-256-GCM round-trip mismatch");
        } catch (RuntimeException ex) {
            return new DependencyCheck(DependencyState.INVALID, "AES-256-GCM self-test failed");
        }
    }

    private DependencyCheck checkHmac() {
        if (cryptoService == null || !cryptoService.isHmacConfigured()) {
            return new DependencyCheck(DependencyState.UNCONFIGURED, "STORE_LICENSE_HMAC_KEY unset");
        }
        try {
            String fp = cryptoService.fingerprint("TRACKORA-READINESS-PROBE");
            if (fp != null && fp.matches("^v\\d+:[0-9a-f]{64}$")) {
                return new DependencyCheck(DependencyState.CONFIGURED, "Versioned HMAC-SHA256 v" + cryptoService.getHmacKeyVersion());
            }
            return new DependencyCheck(DependencyState.INVALID, "HMAC fingerprint format invalid");
        } catch (RuntimeException ex) {
            return new DependencyCheck(DependencyState.INVALID, "HMAC self-test failed");
        }
    }

    private DependencyCheck checkDatabase() {
        if (dataSource == null) {
            return new DependencyCheck(DependencyState.UNCONFIGURED, "DataSource not wired");
        }
        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("SELECT 1");
            return new DependencyCheck(DependencyState.CONFIGURED, "PostgreSQL connection verified");
        } catch (Exception ex) {
            return new DependencyCheck(DependencyState.UNAVAILABLE, "Database connection failed");
        }
    }

    private DependencyCheck checkCashfree() {
        if (paymentGatewayAdapter == null || !paymentGatewayAdapter.isConfigured()) {
            return new DependencyCheck(DependencyState.UNCONFIGURED, "Cashfree credentials unset");
        }
        return new DependencyCheck(DependencyState.PENDING_VERIFICATION,
                liveCheckoutEnabled ? "Cashfree credentials present (live gate open); live order probe unverified"
                        : "Cashfree sandbox credentials present (live gate closed); live order probe unverified");
    }

    private DependencyCheck checkPrivateStorage() {
        if (installerStorageDir == null || installerStorageDir.toString().isBlank()) {
            return new DependencyCheck(DependencyState.UNCONFIGURED, "Installer storage path unset");
        }
        if (Files.isDirectory(installerStorageDir) && Files.isWritable(installerStorageDir)) {
            return new DependencyCheck(DependencyState.PENDING_VERIFICATION, "Local installer directory writable; production private object storage unverified");
        }
        return new DependencyCheck(DependencyState.UNAVAILABLE, "Private installer directory missing or not writable");
    }

    private DependencyCheck checkInstallers() {
        if (installerRepository == null) {
            return new DependencyCheck(DependencyState.UNCONFIGURED, "Installer repository unavailable");
        }
        List<SoftwareInstaller> all = installerRepository.findAllByOrderByCreatedAtDesc();
        if (all.isEmpty()) {
            return new DependencyCheck(DependencyState.UNCONFIGURED, "No installers uploaded");
        }
        long approvedClean = all.stream()
                .filter(i -> "APPROVED".equals(i.getApprovalStatus()) && "CLEAN".equals(i.getMalwareScanStatus()))
                .count();
        if (approvedClean > 0) {
            return new DependencyCheck(DependencyState.CONFIGURED, approvedClean + " approved clean installer(s)");
        }
        return new DependencyCheck(DependencyState.PENDING_VERIFICATION, all.size() + " installer(s) pending scan/approval");
    }

    private DependencyCheck checkInventory() {
        if (licenseKeyRepository == null) {
            return new DependencyCheck(DependencyState.UNCONFIGURED, "License repository unavailable");
        }
        long available = licenseKeyRepository.countByStatus("AVAILABLE");
        if (available > 0) {
            return new DependencyCheck(DependencyState.CONFIGURED, available + " available license key(s)");
        }
        return new DependencyCheck(DependencyState.UNCONFIGURED, "0 available license keys");
    }

    public record StoreReadinessStatus(
            boolean licenseEncryptionConfigured,
            boolean hmacFingerprintConfigured,
            boolean cashfreeGatewayConfigured,
            boolean liveCheckoutSafetyGateActive,
            boolean emailProviderConfigured,
            boolean malwareScannerConfigured,
            boolean privateInstallerStorageConfigured,
            boolean vendorActivationApiSupported,
            boolean overallStoreProductionReady,
            Map<String, DependencyCheck> dependencies
    ) {
    }
}
