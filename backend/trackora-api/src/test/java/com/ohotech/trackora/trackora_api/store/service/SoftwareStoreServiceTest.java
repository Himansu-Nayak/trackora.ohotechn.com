package com.ohotech.trackora.trackora_api.store.service;

import com.ohotech.trackora.trackora_api.auth.service.EmailDeliveryService;
import com.ohotech.trackora.trackora_api.notifications.entity.EmailOutbox;
import com.ohotech.trackora.trackora_api.notifications.repository.EmailOutboxRepository;
import com.ohotech.trackora.trackora_api.billing.repository.InvoiceRepository;
import com.ohotech.trackora.trackora_api.billing.repository.PaymentRecordRepository;
import com.ohotech.trackora.trackora_api.billing.service.BillingService;
import com.ohotech.trackora.trackora_api.billing.service.FinancialDocumentNumberService;
import com.ohotech.trackora.trackora_api.billing.service.PaymentGatewayAdapter;
import com.ohotech.trackora.trackora_api.billing.service.SupplierTaxProfileService;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.User;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.identity.entity.UserStatus;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.organisation.entity.Organisation;
import com.ohotech.trackora.trackora_api.organisation.entity.OrganisationStatus;
import com.ohotech.trackora.trackora_api.organisation.repository.OrganisationRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import com.ohotech.trackora.trackora_api.store.controller.AdminSoftwareStoreController;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareDistributionAuthorization;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareDownloadToken;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareInstaller;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseAssignment;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseDelivery;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseImportBatch;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseKey;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareOrder;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareOrderItem;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareProduct;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareSubscription;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareSubscriptionPlan;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareAuditEventRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareDistributionAuthorizationRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareDownloadTokenRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareInstallerRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseActivationRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseAssignmentRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseDeliveryRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseImportBatchRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseKeyRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareOrderItemRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareOrderRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareProductRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareProductVariantRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareSubscriptionPlanRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareSubscriptionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import tools.jackson.databind.ObjectMapper;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SoftwareStoreServiceTest {

    private final LicenseKeyCryptoService crypto = new LicenseKeyCryptoService(
            "test-aes-256-encryption-key-material-32b",
            "test-hmac-sha256-fingerprint-key-material"
    );

    @Test
    void shouldEncryptDecryptFingerprintAndFailClosedWhenUnconfigured() {
        String plain = "TRK-SW-9988-7766-ABCD";
        String enc = crypto.encrypt(plain);
        assertNotEquals(plain, enc);
        assertTrue(enc.startsWith("v1:"));
        assertEquals(plain, crypto.decrypt(enc));
        assertEquals("****-****-ABCD", LicenseKeyCryptoService.maskKey(plain));
        assertEquals(crypto.fingerprint(plain), crypto.fingerprint(plain.toLowerCase()));

        LicenseKeyCryptoService unconfigured = new LicenseKeyCryptoService("", "");
        assertFalse(unconfigured.isConfigured());
        assertThrows(IllegalStateException.class, () -> unconfigured.encrypt(plain));
    }

    @Test
    void shouldBlockPublishingProductWithoutApprovedAuthorizationPlanAndInstaller() {
        var authRepo = mock(SoftwareDistributionAuthorizationRepository.class);
        var prodRepo = mock(SoftwareProductRepository.class);
        var varRepo = mock(SoftwareProductVariantRepository.class);
        var planRepo = mock(SoftwareSubscriptionPlanRepository.class);
        var instRepo = mock(SoftwareInstallerRepository.class);
        var auditRepo = mock(SoftwareAuditEventRepository.class);

        var service = new SoftwareCatalogueService(authRepo, prodRepo, varRepo, planRepo, instRepo, auditRepo);
        UUID prodId = UUID.randomUUID();
        UUID authId = UUID.randomUUID();
        SoftwareProduct product = new SoftwareProduct("SW-MAIN", "Main Installable", "Suite", "VendorCo", "Windows", "PER_SEAT", null, null, null, authId);
        SoftwareDistributionAuthorization pendingAuth = new SoftwareDistributionAuthorization("VendorCo", "Cognisoftoho", "DOC-1", "SW-MAIN", "IN");

        when(prodRepo.findById(prodId)).thenReturn(Optional.of(product));
        when(authRepo.findById(authId)).thenReturn(Optional.of(pendingAuth));

        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "admin@ohotech.com", "Admin", UserRole.PLATFORM_SUPER_ADMIN);
        assertThrows(IllegalStateException.class, () -> service.publishProduct(prodId, admin));
    }

    @Test
    void shouldPreviewAndCommitCsvImportWithDuplicateAndFormulaRejection() {
        var keyRepo = mock(SoftwareLicenseKeyRepository.class);
        var batchRepo = mock(SoftwareLicenseImportBatchRepository.class);
        var prodRepo = mock(SoftwareProductRepository.class);
        var planRepo = mock(SoftwareSubscriptionPlanRepository.class);
        var auditRepo = mock(SoftwareAuditEventRepository.class);

        var importService = new SoftwareLicenseImportService(keyRepo, batchRepo, prodRepo, planRepo, crypto, auditRepo);
        SoftwareProduct product = new SoftwareProduct("SW-MAIN", "Main", "Suite", "Vendor", "Windows", "SEAT", null, null, null, null);
        SoftwareSubscriptionPlan plan = new SoftwareSubscriptionPlan(UUID.randomUUID(), null, "SW-1Y", "1 Year", "PREPAID_TERM", 365, "FROM_PURCHASE", 100000L, new BigDecimal("18.00"));
        try {
            var pId = SoftwareProduct.class.getDeclaredField("id");
            pId.setAccessible(true);
            pId.set(product, UUID.randomUUID());
            var plId = SoftwareSubscriptionPlan.class.getDeclaredField("id");
            plId.setAccessible(true);
            plId.set(plan, UUID.randomUUID());
        } catch (ReflectiveOperationException ignored) {}

        when(prodRepo.findByCode("SW-MAIN")).thenReturn(Optional.of(product));
        when(planRepo.findByCode("SW-1Y")).thenReturn(Optional.of(plan));
        when(keyRepo.existsByHmacFingerprint(any())).thenReturn(false);
        when(batchRepo.save(any())).thenAnswer(i -> {
            SoftwareLicenseImportBatch b = i.getArgument(0);
            try {
                var idField = SoftwareLicenseImportBatch.class.getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(b, UUID.randomUUID());
            } catch (ReflectiveOperationException ignored) {}
            return b;
        });

        String csv = "productCode,planCode,licenseKey\n"
                + "SW-MAIN,SW-1Y,KEY-1111-2222-3333\n"
                + "SW-MAIN,SW-1Y,KEY-1111-2222-3333\n"
                + "SW-MAIN,SW-1Y,=CMD|calc\n"
                + "UNKNOWN,SW-1Y,KEY-4444-5555-6666\n";

        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "admin@ohotech.com", "Admin", UserRole.PLATFORM_SUPER_ADMIN);
        var result = importService.importCsvRows("keys.csv", csv, true, admin);

        assertEquals(4, result.batch().getTotalRows());
        assertEquals(1, result.batch().getImportedCount());
        assertEquals(1, result.batch().getDuplicateCount());
        assertEquals(1, result.batch().getInvalidCount());
        assertEquals(1, result.batch().getQuarantinedCount());
        verify(keyRepo).saveAll(any());
    }

    @Test
    void shouldHandleOutOfStockPaidOrderAndRejectCrossTenantReveal() {
        var orderRepo = mock(SoftwareOrderRepository.class);
        var itemRepo = mock(SoftwareOrderItemRepository.class);
        var planRepo = mock(SoftwareSubscriptionPlanRepository.class);
        var keyRepo = mock(SoftwareLicenseKeyRepository.class);
        var assignRepo = mock(SoftwareLicenseAssignmentRepository.class);
        var subRepo = mock(SoftwareSubscriptionRepository.class);
        var actRepo = mock(SoftwareLicenseActivationRepository.class);
        var delRepo = mock(SoftwareLicenseDeliveryRepository.class);
        var auditRepo = mock(SoftwareAuditEventRepository.class);
        var orgRepo = mock(OrganisationRepository.class);
        var userRepo = mock(UserRepository.class);

        var service = new SoftwareStoreOrderService(
                mock(SoftwareCatalogueService.class),
                mock(SoftwareProductRepository.class),
                planRepo, orderRepo, itemRepo, keyRepo, assignRepo, subRepo, actRepo, delRepo, auditRepo,
                crypto, new UnsupportedVendorActivationProvider(),
                mock(PaymentGatewayAdapter.class), mock(InvoiceRepository.class), mock(PaymentRecordRepository.class),
                mock(OrganisationRepository.class), userRepo, mock(EmailDeliveryService.class),
                mock(BillingService.class), new FinancialDocumentNumberService(null),
                mock(SupplierTaxProfileService.class)
        );

        UUID orgA = UUID.randomUUID();
        UUID orgB = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();
        UUID planId = UUID.randomUUID();

        SoftwareOrder order = new SoftwareOrder("SWO/26-27/001", orgA, UUID.randomUUID(), null, "sto_1", 100000L, 18000L, 118000L);
        try {
            var f = SoftwareOrder.class.getDeclaredField("id");
            f.setAccessible(true);
            f.set(order, orderId);
        } catch (ReflectiveOperationException ignored) {}

        SoftwareOrderItem item = new SoftwareOrderItem(orderId, prodId, null, planId, 1, 100000L, new BigDecimal("18.00"), 118000L);
        SoftwareSubscriptionPlan plan = new SoftwareSubscriptionPlan(prodId, null, "SW-1Y", "1 Year", "PREPAID_TERM", 365, "FROM_PURCHASE", 100000L, new BigDecimal("18.00"));

        when(orderRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(itemRepo.findAllByOrderId(orderId)).thenReturn(List.of(item));
        when(planRepo.findById(planId)).thenReturn(Optional.of(plan));
        when(keyRepo.lockNextAvailableKey(prodId, null, planId)).thenReturn(Optional.empty());
        when(userRepo.findAllByRole(UserRole.PLATFORM_SUPER_ADMIN)).thenReturn(List.<User>of());

        var res = service.fulfillPaidOrder(order, "cf_pay_99");
        assertEquals("OUT_OF_STOCK", res.get("status"));
        assertEquals("OUT_OF_STOCK", order.getStatus());

        UUID assignId = UUID.randomUUID();
        SoftwareLicenseAssignment assignOfOrgA = new SoftwareLicenseAssignment(orderId, UUID.randomUUID(), orgA, prodId, null, UUID.randomUUID());
        when(assignRepo.findById(assignId)).thenReturn(Optional.of(assignOfOrgA));
        TrackoraPrincipal orgBUser = new TrackoraPrincipal(UUID.randomUUID(), orgB, "b@orgb.com", "User B", UserRole.ORG_ADMIN);

        assertThrows(UnauthorizedException.class, () -> service.revealLicenseKey(assignId, orgBUser));
    }

    @Test
    void shouldValidateMsiBinaryHeaderAndEnforceDownloadEntitlement(@TempDir Path tempDir) {
        var instRepo = mock(SoftwareInstallerRepository.class);
        var prodRepo = mock(SoftwareProductRepository.class);
        var assignRepo = mock(SoftwareLicenseAssignmentRepository.class);
        var tokenRepo = mock(SoftwareDownloadTokenRepository.class);
        var auditRepo = mock(SoftwareAuditEventRepository.class);

        var service = new SoftwareInstallerService(instRepo, prodRepo, assignRepo, tokenRepo, auditRepo, tempDir.toString());
        UUID prodId = UUID.randomUUID();
        when(prodRepo.findById(prodId)).thenReturn(Optional.of(
                new SoftwareProduct("SW-MAIN", "Main", "Suite", "Vendor", "Windows", "SEAT", null, null, null, null)
        ));

        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "admin@ohotech.com", "Admin", UserRole.PLATFORM_SUPER_ADMIN);
        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerInstallerBytes(prodId, null, "1.0", "fake.msi", new byte[]{0x01, 0x02, 0x03, 0x04}, "Vendor", admin)
        );
    }

    @Test
    void shouldParseXlsxWorkbookMaskPreviewRejectMacrosAndCommitSafely() throws Exception {
        var keyRepo = mock(SoftwareLicenseKeyRepository.class);
        var batchRepo = mock(SoftwareLicenseImportBatchRepository.class);
        var prodRepo = mock(SoftwareProductRepository.class);
        var planRepo = mock(SoftwareSubscriptionPlanRepository.class);
        var auditRepo = mock(SoftwareAuditEventRepository.class);

        var importService = new SoftwareLicenseImportService(keyRepo, batchRepo, prodRepo, planRepo, crypto, auditRepo);
        SoftwareProduct product = new SoftwareProduct("SW-MAIN", "Main", "Suite", "Vendor", "Windows", "SEAT", null, null, null, null);
        SoftwareSubscriptionPlan plan = new SoftwareSubscriptionPlan(UUID.randomUUID(), null, "SW-1Y", "1 Year", "PREPAID_TERM", 365, "FROM_PURCHASE", 100000L, new BigDecimal("18.00"));
        try {
            var pId = SoftwareProduct.class.getDeclaredField("id");
            pId.setAccessible(true);
            pId.set(product, UUID.randomUUID());
            var plId = SoftwareSubscriptionPlan.class.getDeclaredField("id");
            plId.setAccessible(true);
            plId.set(plan, UUID.randomUUID());
        } catch (ReflectiveOperationException ignored) {}

        when(prodRepo.findByCode("SW-MAIN")).thenReturn(Optional.of(product));
        when(planRepo.findByCode("SW-1Y")).thenReturn(Optional.of(plan));
        when(keyRepo.existsByHmacFingerprint(any())).thenReturn(false);
        when(batchRepo.save(any())).thenAnswer(i -> {
            SoftwareLicenseImportBatch b = i.getArgument(0);
            try {
                var idField = SoftwareLicenseImportBatch.class.getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(b, UUID.randomUUID());
            } catch (ReflectiveOperationException ignored) {}
            return b;
        });

        byte[] validXlsx = buildMinimalXlsx(false);
        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "admin@ohotech.com", "Admin", UserRole.PLATFORM_SUPER_ADMIN);
        var preview = importService.importXlsxBytes("Trackora 1150 License Keys.xlsx", validXlsx, 0, 1, 2, false, admin);
        assertEquals(1, preview.batch().getImportedCount());
        assertEquals("****-****-9999", preview.rows().get(0).maskedKey());

        byte[] macroXlsx = buildMinimalXlsx(true);
        assertThrows(
                IllegalArgumentException.class,
                () -> importService.importXlsxBytes("macro.xlsx", macroXlsx, 0, 1, 2, false, admin)
        );
    }

    @Test
    void shouldDeliverDecryptedKeyAndMaskOutboxAndFailClosedWhenUnconfigured() {
        var orderRepo = mock(SoftwareOrderRepository.class);
        var itemRepo = mock(SoftwareOrderItemRepository.class);
        var planRepo = mock(SoftwareSubscriptionPlanRepository.class);
        var keyRepo = mock(SoftwareLicenseKeyRepository.class);
        var assignRepo = mock(SoftwareLicenseAssignmentRepository.class);
        var subRepo = mock(SoftwareSubscriptionRepository.class);
        var actRepo = mock(SoftwareLicenseActivationRepository.class);
        var delRepo = mock(SoftwareLicenseDeliveryRepository.class);
        var auditRepo = mock(SoftwareAuditEventRepository.class);
        var orgRepo = mock(OrganisationRepository.class);
        var userRepo = mock(UserRepository.class);
        var emailService = mock(EmailDeliveryService.class);

        var service = new SoftwareStoreOrderService(
                mock(SoftwareCatalogueService.class),
                mock(SoftwareProductRepository.class),
                planRepo, orderRepo, itemRepo, keyRepo, assignRepo, subRepo, actRepo, delRepo, auditRepo,
                crypto, new UnsupportedVendorActivationProvider(),
                mock(PaymentGatewayAdapter.class), mock(InvoiceRepository.class), mock(PaymentRecordRepository.class),
                mock(OrganisationRepository.class), userRepo, emailService,
                mock(BillingService.class), new FinancialDocumentNumberService(null),
                mock(SupplierTaxProfileService.class)
        );

        UUID orgId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID prodId = UUID.randomUUID();
        UUID planId = UUID.randomUUID();
        UUID keyId = UUID.randomUUID();
        String fullKey = "FULL-KEY-1234-5678-9012";
        SoftwareLicenseKey key = new SoftwareLicenseKey(prodId, null, planId, null, crypto.encrypt(fullKey), 1, crypto.fingerprint(fullKey), "****-****-9012", "9012", "AVAILABLE");
        try {
            var kf = SoftwareLicenseKey.class.getDeclaredField("id");
            kf.setAccessible(true);
            kf.set(key, keyId);
        } catch (ReflectiveOperationException ignored) {}

        SoftwareOrder order = new SoftwareOrder("SWO/26-27/002", orgId, UUID.randomUUID(), null, "sto_2", 100000L, 18000L, 118000L);
        try {
            var of = SoftwareOrder.class.getDeclaredField("id");
            of.setAccessible(true);
            of.set(order, orderId);
        } catch (ReflectiveOperationException ignored) {}

        SoftwareOrderItem item = new SoftwareOrderItem(orderId, prodId, null, planId, 1, 100000L, new BigDecimal("18.00"), 118000L);
        SoftwareSubscriptionPlan plan = new SoftwareSubscriptionPlan(prodId, null, "SW-1Y", "1 Year", "PREPAID_TERM", 365, "FROM_PURCHASE", 100000L, new BigDecimal("18.00"));

        when(orderRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(itemRepo.findAllByOrderId(orderId)).thenReturn(List.of(item));
        when(planRepo.findById(planId)).thenReturn(Optional.of(plan));
        when(keyRepo.lockNextAvailableKey(prodId, null, planId)).thenReturn(Optional.of(key));
        when(assignRepo.save(any())).thenAnswer(i -> {
            SoftwareLicenseAssignment a = i.getArgument(0);
            try {
                var af = SoftwareLicenseAssignment.class.getDeclaredField("id");
                af.setAccessible(true);
                af.set(a, UUID.randomUUID());
            } catch (ReflectiveOperationException ignored) {}
            return a;
        });
        when(assignRepo.findAllByOrderId(orderId)).thenReturn(List.of(new SoftwareLicenseAssignment(orderId, UUID.randomUUID(), orgId, prodId, null, keyId)));
        when(keyRepo.findById(keyId)).thenReturn(Optional.of(key));
        when(delRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(emailService.sendMaskedOutboxEmail(any(), any(), any(), any(), any())).thenReturn(true);

        var res = service.fulfillPaidOrder(order, "cf_pay_ok");
        assertEquals("FULFILLED", res.get("status"));
        verify(emailService).sendMaskedOutboxEmail(
                any(),
                any(),
                argThat(raw -> raw.contains(fullKey)),
                argThat(masked -> !masked.contains(fullKey) && masked.contains("keys masked")),
                eq("SOFTWARE_LICENSE_DELIVERY")
        );
    }

    @Test
    void shouldFailClosedWhenScannerUnconfiguredAndEnforceSingleUseDownloadToken(@TempDir Path tempDir) {
        var instRepo = mock(SoftwareInstallerRepository.class);
        var prodRepo = mock(SoftwareProductRepository.class);
        var assignRepo = mock(SoftwareLicenseAssignmentRepository.class);
        var tokenRepo = mock(SoftwareDownloadTokenRepository.class);
        var auditRepo = mock(SoftwareAuditEventRepository.class);
        var subRepo = mock(SoftwareSubscriptionRepository.class);

        var service = new SoftwareInstallerService(instRepo, prodRepo, assignRepo, tokenRepo, auditRepo, tempDir.toString());
        service.setSubscriptionRepository(subRepo);

        UUID prodId = UUID.randomUUID();
        UUID orgId = UUID.randomUUID();
        UUID instId = UUID.randomUUID();
        when(prodRepo.findById(prodId)).thenReturn(Optional.of(
                new SoftwareProduct("SW-MAIN", "Main", "Suite", "Vendor", "Windows", "SEAT", null, null, null, null)
        ));
        when(instRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        byte[] ole2Msi = new byte[]{(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0, 0x01, 0x02};
        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "admin@ohotech.com", "Admin", UserRole.PLATFORM_SUPER_ADMIN);
        SoftwareInstaller uploaded = service.registerInstallerBytes(prodId, null, "1.0", "setup.msi", ole2Msi, "Vendor", admin);
        assertEquals("SCAN_PENDING", uploaded.getMalwareScanStatus());

        when(instRepo.findById(instId)).thenReturn(Optional.of(uploaded));
        // Fail closed: cannot publish while SCAN_PENDING
        assertThrows(IllegalStateException.class, () -> service.approveAndPublishInstaller(instId, "VERIFIED", "CLEAN", admin));

        // Now simulate CLEAN scanner outcome + active subscription -> token works once then rejects reuse
        uploaded.recordScanOutcome("CLAMAV", "CLEAN", "VERIFIED", "CN=Vendor");
        service.approveAndPublishInstaller(instId, "VERIFIED", "CLEAN", admin);
        when(assignRepo.existsByOrganisationIdAndProductIdAndRevokedAtIsNull(orgId, prodId)).thenReturn(true);
        when(subRepo.findAllByOrganisationIdOrderByCreatedAtDesc(orgId)).thenReturn(List.of(
                new SoftwareSubscription(orgId, prodId, null, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "ACTIVE", Instant.now().minusSeconds(60), Instant.now().plusSeconds(3600))
        ));
        when(tokenRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        TrackoraPrincipal customer = new TrackoraPrincipal(UUID.randomUUID(), orgId, "buyer@acme.com", "Buyer", UserRole.ORG_ADMIN);
        SoftwareDownloadToken token = service.issueDownloadToken(instId, customer);
        when(tokenRepo.findByToken(token.getToken())).thenReturn(Optional.of(token));

        var payload = service.consumeTokenAndReadBytes(token.getToken(), customer);
        assertEquals("setup.msi", payload.filename());
        assertThrows(UnauthorizedException.class, () -> service.consumeTokenAndReadBytes(token.getToken(), customer));
    }

    @Test
    void shouldSupportMultiVersionKeyRotationWithoutLosingExistingInventory() {
        LicenseKeyCryptoService v1 = new LicenseKeyCryptoService("v1-key-material-32-bytes-minimum", 1, "", "hmac-key-16-bytes-min");
        String plain = "ROTATE-KEY-1234-5678";
        String v1Cipher = v1.encrypt(plain);
        assertTrue(v1Cipher.startsWith("v1:"));

        LicenseKeyCryptoService v2 = new LicenseKeyCryptoService(
                "v2-new-key-material-32-bytes-min",
                2,
                "1:v1-key-material-32-bytes-minimum",
                "hmac-key-16-bytes-min"
        );
        assertEquals(plain, v2.decrypt(v1Cipher));
        String v2Cipher = v2.reEncryptToCurrentVersion(v1Cipher);
        assertTrue(v2Cipher.startsWith("v2:"));
        assertEquals(plain, v2.decrypt(v2Cipher));
    }

    @Test
    void shouldRetryFailedDeliveryWithoutDoubleSendingAndRejectWebhookMismatches() {
        var orderRepo = mock(SoftwareOrderRepository.class);
        var itemRepo = mock(SoftwareOrderItemRepository.class);
        var planRepo = mock(SoftwareSubscriptionPlanRepository.class);
        var keyRepo = mock(SoftwareLicenseKeyRepository.class);
        var assignRepo = mock(SoftwareLicenseAssignmentRepository.class);
        var subRepo = mock(SoftwareSubscriptionRepository.class);
        var actRepo = mock(SoftwareLicenseActivationRepository.class);
        var delRepo = mock(SoftwareLicenseDeliveryRepository.class);
        var auditRepo = mock(SoftwareAuditEventRepository.class);
        var orgRepo = mock(OrganisationRepository.class);
        var userRepo = mock(UserRepository.class);
        var emailService = mock(EmailDeliveryService.class);

        var service = new SoftwareStoreOrderService(
                mock(SoftwareCatalogueService.class),
                mock(SoftwareProductRepository.class),
                planRepo, orderRepo, itemRepo, keyRepo, assignRepo, subRepo, actRepo, delRepo, auditRepo,
                crypto, new UnsupportedVendorActivationProvider(),
                mock(PaymentGatewayAdapter.class), mock(InvoiceRepository.class), mock(PaymentRecordRepository.class),
                mock(OrganisationRepository.class), userRepo, emailService,
                mock(BillingService.class), new FinancialDocumentNumberService(null),
                mock(SupplierTaxProfileService.class)
        );

        UUID orgId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID deliveryId = UUID.randomUUID();
        UUID keyId = UUID.randomUUID();
        String fullKey = "RETRY-KEY-1111-2222-3333";
        SoftwareLicenseKey key = new SoftwareLicenseKey(UUID.randomUUID(), null, UUID.randomUUID(), null, crypto.encrypt(fullKey), 1, crypto.fingerprint(fullKey), "****-****-3333", "3333", "ASSIGNED");
        SoftwareOrder order = new SoftwareOrder("SWO/26-27/003", orgId, UUID.randomUUID(), null, "sto_3", 100000L, 18000L, 118000L);
        try {
            var oid = SoftwareOrder.class.getDeclaredField("id");
            oid.setAccessible(true);
            oid.set(order, orderId);
        } catch (ReflectiveOperationException ignored) {}
        SoftwareLicenseDelivery delivery = new SoftwareLicenseDelivery(orderId, orgId, "buyer@acme.com");

        when(delRepo.findById(deliveryId)).thenReturn(Optional.of(delivery));
        when(orderRepo.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepo.findByGatewayOrderId("sto_3")).thenReturn(Optional.of(order));
        when(assignRepo.findAllByOrderId(orderId)).thenReturn(List.of(new SoftwareLicenseAssignment(orderId, UUID.randomUUID(), orgId, UUID.randomUUID(), null, keyId)));
        when(keyRepo.findById(keyId)).thenReturn(Optional.of(key));
        when(delRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(emailService.sendMaskedOutboxEmail(any(), any(), any(), any(), any()))
                .thenReturn(false)
                .thenReturn(true);

        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "admin@ohotech.com", "Admin", UserRole.PLATFORM_SUPER_ADMIN);

        // First attempt fails -> RETRY_PENDING
        var first = service.retryDelivery(deliveryId, admin);
        assertEquals("RETRY_PENDING", first.getStatus());
        assertEquals(1, first.getAttemptCount());

        // Second attempt succeeds -> SENT
        var second = service.retryDelivery(deliveryId, admin);
        assertEquals("SENT", second.getStatus());
        assertEquals(2, second.getAttemptCount());

        // Third call when already SENT must be idempotent (no third email)
        var third = service.retryDelivery(deliveryId, admin);
        assertEquals("SENT", third.getStatus());
        verify(emailService, times(2)).sendMaskedOutboxEmail(any(), any(), any(), any(), any());

        // Webhook currency & amount mismatch checks
        assertThrows(
                IllegalArgumentException.class,
                () -> service.processCashfreeWebhook(Map.of(
                        "type", "PAYMENT_SUCCESS_WEBHOOK",
                        "data", Map.of("order", Map.of("order_id", "sto_3", "order_currency", "INR", "order_amount", 10.00))
                ))
        );
        verify(keyRepo, never()).lockNextAvailableKey(any(), any(), any());
    }

    @Test
    void shouldUseUniqueNoncePerEncryptionAndRejectCorruptedOrWrongKeyCiphertext() {
        String plain = "TRK-223-UNIQUE-NONCE-KEY";
        String enc1 = crypto.encrypt(plain);
        String enc2 = crypto.encrypt(plain);
        assertNotEquals(enc1, enc2);
        assertEquals(plain, crypto.decrypt(enc1));
        assertEquals(plain, crypto.decrypt(enc2));

        String corrupted = enc1.substring(0, enc1.length() - 4) + "AAAA";
        assertThrows(IllegalStateException.class, () -> crypto.decrypt(corrupted));

        LicenseKeyCryptoService wrongKey = new LicenseKeyCryptoService(
                "completely-different-aes-256-key-material-32b",
                "test-hmac-sha256-fingerprint-key-material"
        );
        assertThrows(IllegalStateException.class, () -> wrongKey.decrypt(enc1));
    }

    @Test
    void shouldPreserveDuplicateDetectionAcrossHmacKeyRotation() {
        String v1Key = "hmac-key-v1-secret-material";
        String v2Key = "hmac-key-v2-secret-material";
        LicenseKeyCryptoService v1Crypto = new LicenseKeyCryptoService(
                "test-aes-256-encryption-key-material-32b", 1, "", v1Key, 1, ""
        );
        LicenseKeyCryptoService v2Crypto = new LicenseKeyCryptoService(
                "test-aes-256-encryption-key-material-32b", 1, "", v2Key, 2, "1:" + v1Key
        );

        String plain = "TRK-HMAC-ROTATE-7788";
        String v1Fp = v1Crypto.fingerprint(plain);
        String v2Fp = v2Crypto.fingerprint(plain);
        assertTrue(v1Fp.startsWith("v1:"));
        assertTrue(v2Fp.startsWith("v2:"));
        assertNotEquals(v1Fp, v2Fp);

        List<String> candidates = v2Crypto.allCandidateFingerprints(plain);
        assertTrue(candidates.contains(v2Fp));
        assertTrue(candidates.contains(v1Fp));
        assertTrue(candidates.contains(v1Fp.substring(3)));

        var keyRepo = mock(SoftwareLicenseKeyRepository.class);
        var batchRepo = mock(SoftwareLicenseImportBatchRepository.class);
        var prodRepo = mock(SoftwareProductRepository.class);
        var planRepo = mock(SoftwareSubscriptionPlanRepository.class);
        var auditRepo = mock(SoftwareAuditEventRepository.class);
        var importService = new SoftwareLicenseImportService(keyRepo, batchRepo, prodRepo, planRepo, v2Crypto, auditRepo);

        SoftwareProduct product = new SoftwareProduct("SW-MAIN", "Main", "Suite", "Vendor", "Windows", "SEAT", null, null, null, null);
        SoftwareSubscriptionPlan plan = new SoftwareSubscriptionPlan(UUID.randomUUID(), null, "SW-1Y", "1 Year", "PREPAID_TERM", 365, "FROM_PURCHASE", 100000L, new BigDecimal("18.00"));
        when(prodRepo.findByCode("SW-MAIN")).thenReturn(Optional.of(product));
        when(planRepo.findByCode("SW-1Y")).thenReturn(Optional.of(plan));
        when(keyRepo.existsByHmacFingerprint(v2Fp)).thenReturn(false);
        when(keyRepo.existsByHmacFingerprintIn(any())).thenReturn(true);
        when(batchRepo.save(any())).thenAnswer(i -> {
            SoftwareLicenseImportBatch b = i.getArgument(0);
            try {
                var idField = SoftwareLicenseImportBatch.class.getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(b, UUID.randomUUID());
            } catch (ReflectiveOperationException ignored) {}
            return b;
        });

        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "admin@ohotech.com", "Admin", UserRole.PLATFORM_SUPER_ADMIN);
        var result = importService.importCsvRows("rotated.csv", "productCode,planCode,licenseKey\nSW-MAIN,SW-1Y," + plain, true, admin);
        assertEquals(1, result.batch().getDuplicateCount());
        assertEquals(0, result.batch().getImportedCount());
    }

    @Test
    void shouldReportAccurateStoreReadinessWithoutExposingSecrets(@TempDir Path tempDir) {
        LicenseKeyCryptoService unconfiguredCrypto = new LicenseKeyCryptoService("", "");
        PaymentGatewayAdapter unconfiguredGateway = mock(PaymentGatewayAdapter.class);
        when(unconfiguredGateway.isConfigured()).thenReturn(false);
        InstallerSecurityScanner unconfiguredScanner = new UnconfiguredFailClosedInstallerScanner();
        LicenseActivationProvider activationProvider = mock(LicenseActivationProvider.class);
        when(activationProvider.supportsRemoteRevocation()).thenReturn(false);

        var unready = new SoftwareStoreReadinessService(
                unconfiguredCrypto, unconfiguredGateway, unconfiguredScanner, activationProvider,
                false, "", "", tempDir.resolve("missing-installers").toString()
        ).getReadiness();

        assertFalse(unready.licenseEncryptionConfigured());
        assertFalse(unready.hmacFingerprintConfigured());
        assertFalse(unready.cashfreeGatewayConfigured());
        assertTrue(unready.liveCheckoutSafetyGateActive());
        assertFalse(unready.emailProviderConfigured());
        assertFalse(unready.malwareScannerConfigured());
        assertFalse(unready.privateInstallerStorageConfigured());
        assertFalse(unready.vendorActivationApiSupported());
        assertFalse(unready.overallStoreProductionReady());
        assertEquals(SoftwareStoreReadinessService.DependencyState.UNCONFIGURED, unready.dependencies().get("encryption").state());
        assertEquals(SoftwareStoreReadinessService.DependencyState.UNAVAILABLE, unready.dependencies().get("malwareScanner").state());
        assertEquals(SoftwareStoreReadinessService.DependencyState.UNAVAILABLE, unready.dependencies().get("privateStorage").state());

        when(unconfiguredGateway.isConfigured()).thenReturn(true);
        InstallerSecurityScanner configuredScanner = mock(InstallerSecurityScanner.class);
        var ready = new SoftwareStoreReadinessService(
                crypto, unconfiguredGateway, configuredScanner, activationProvider,
                false, "dummy-resend-test-key", "", tempDir.toString()
        ).getReadiness();
        assertTrue(ready.licenseEncryptionConfigured());
        assertTrue(ready.hmacFingerprintConfigured());
        assertTrue(ready.cashfreeGatewayConfigured());
        assertTrue(ready.emailProviderConfigured());
        assertTrue(ready.malwareScannerConfigured());
        assertTrue(ready.privateInstallerStorageConfigured());
        assertTrue(ready.overallStoreProductionReady());
        assertEquals(SoftwareStoreReadinessService.DependencyState.CONFIGURED, ready.dependencies().get("encryption").state());
        assertEquals(SoftwareStoreReadinessService.DependencyState.CONFIGURED, ready.dependencies().get("hmac").state());
        assertEquals(SoftwareStoreReadinessService.DependencyState.PENDING_VERIFICATION, ready.dependencies().get("emailProvider").state());
        assertEquals(SoftwareStoreReadinessService.DependencyState.PENDING_VERIFICATION, ready.dependencies().get("paymentSandbox").state());
        assertEquals(SoftwareStoreReadinessService.DependencyState.PENDING_VERIFICATION, ready.dependencies().get("privateStorage").state());
    }

    @Test
    void shouldPersistFailedDeliveryWhenDecryptionFailsOnWrongKey() {
        var orderRepo = mock(SoftwareOrderRepository.class);
        var itemRepo = mock(SoftwareOrderItemRepository.class);
        var planRepo = mock(SoftwareSubscriptionPlanRepository.class);
        var keyRepo = mock(SoftwareLicenseKeyRepository.class);
        var assignRepo = mock(SoftwareLicenseAssignmentRepository.class);
        var subRepo = mock(SoftwareSubscriptionRepository.class);
        var delivRepo = mock(SoftwareLicenseDeliveryRepository.class);
        var actRepo = mock(SoftwareLicenseActivationRepository.class);
        var auditRepo = mock(SoftwareAuditEventRepository.class);
        var orgRepo = mock(OrganisationRepository.class);
        var userRepo = mock(UserRepository.class);
        var emailService = mock(EmailDeliveryService.class);

        LicenseKeyCryptoService wrongCrypto = new LicenseKeyCryptoService(
                "completely-different-aes-256-key-material-32b",
                "test-hmac-sha256-fingerprint-key-material"
        );
        var service = new SoftwareStoreOrderService(
                mock(SoftwareCatalogueService.class),
                mock(SoftwareProductRepository.class),
                planRepo, orderRepo, itemRepo, keyRepo, assignRepo, subRepo, actRepo, delivRepo, auditRepo,
                wrongCrypto, new UnsupportedVendorActivationProvider(),
                mock(PaymentGatewayAdapter.class), mock(InvoiceRepository.class), mock(PaymentRecordRepository.class),
                mock(OrganisationRepository.class), userRepo, emailService,
                mock(BillingService.class), new FinancialDocumentNumberService(null),
                mock(SupplierTaxProfileService.class)
        );

        UUID orgId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID keyId = UUID.randomUUID();
        UUID delivId = UUID.randomUUID();
        SoftwareOrder order = new SoftwareOrder("SWO/26-27/FAIL", orgId, UUID.randomUUID(), null, "sto_fail", 100000L, 18000L, 118000L);
        SoftwareLicenseKey key = new SoftwareLicenseKey(UUID.randomUUID(), null, UUID.randomUUID(), null,
                crypto.encrypt("TRK-REAL-SECRET-KEY"), 1, crypto.fingerprint("TRK-REAL-SECRET-KEY"),
                "****-****-KEY", "KEY", "ASSIGNED");
        SoftwareLicenseAssignment assignment = new SoftwareLicenseAssignment(orderId, UUID.randomUUID(), orgId, UUID.randomUUID(), null, keyId);
        SoftwareLicenseDelivery delivery = new SoftwareLicenseDelivery(orderId, orgId, "buyer@acme.com");

        when(delivRepo.findById(delivId)).thenReturn(Optional.of(delivery));
        when(orderRepo.findById(orderId)).thenReturn(Optional.of(order));
        when(assignRepo.findAllByOrderId(orderId)).thenReturn(List.of(assignment));
        when(keyRepo.findById(keyId)).thenReturn(Optional.of(key));
        when(delivRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "admin@ohotech.com", "Admin", UserRole.PLATFORM_SUPER_ADMIN);
        SoftwareLicenseDelivery updated = service.retryDelivery(delivId, admin);

        assertEquals("RETRY_PENDING", updated.getStatus());
        assertEquals(1, updated.getAttemptCount());
        verify(emailService, never()).sendMaskedOutboxEmail(any(), any(), any(), any(), any());
        verify(delivRepo).save(delivery);
    }

    @Test
    void shouldEnforcePlatformSuperAdminAuthorizationOnReadinessEndpoint() {
        AdminSoftwareStoreController controller = new AdminSoftwareStoreController(
                mock(SoftwareCatalogueService.class),
                mock(SoftwareLicenseImportService.class),
                mock(SoftwareStoreOrderService.class),
                mock(SoftwareInstallerService.class),
                mock(SoftwareLicenseKeyRepository.class),
                mock(SoftwareOrderRepository.class),
                mock(SoftwareLicenseDeliveryRepository.class),
                mock(SoftwareInstallerRepository.class),
                mock(SoftwareAuditEventRepository.class)
        );
        SoftwareStoreReadinessService readinessService = new SoftwareStoreReadinessService(
                new LicenseKeyCryptoService("", ""),
                mock(PaymentGatewayAdapter.class),
                new UnconfiguredFailClosedInstallerScanner(),
                mock(LicenseActivationProvider.class),
                false, "", "", ""
        );
        controller.setReadinessService(readinessService);

        assertThrows(UnauthorizedException.class, () -> controller.getReadiness(null));
        TrackoraPrincipal orgAdmin = new TrackoraPrincipal(UUID.randomUUID(), UUID.randomUUID(), "owner@acme.com", "Owner", UserRole.ORG_ADMIN);
        assertThrows(UnauthorizedException.class, () -> controller.getReadiness(orgAdmin));

        TrackoraPrincipal superAdmin = new TrackoraPrincipal(UUID.randomUUID(), null, "admin@ohotech.com", "Super Admin", UserRole.PLATFORM_SUPER_ADMIN);
        var status = controller.getReadiness(superAdmin);
        assertFalse(status.overallStoreProductionReady());
        assertEquals(SoftwareStoreReadinessService.DependencyState.UNCONFIGURED, status.dependencies().get("encryption").state());
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldDeliverFullDecryptedKeyViaCapturingMailAdapterWithoutPersistingPlaintextInOutbox() {
        var orderRepo = mock(SoftwareOrderRepository.class);
        var itemRepo = mock(SoftwareOrderItemRepository.class);
        var planRepo = mock(SoftwareSubscriptionPlanRepository.class);
        var keyRepo = mock(SoftwareLicenseKeyRepository.class);
        var assignRepo = mock(SoftwareLicenseAssignmentRepository.class);
        var subRepo = mock(SoftwareSubscriptionRepository.class);
        var delRepo = mock(SoftwareLicenseDeliveryRepository.class);
        var actRepo = mock(SoftwareLicenseActivationRepository.class);
        var auditRepo = mock(SoftwareAuditEventRepository.class);
        var orgRepo = mock(OrganisationRepository.class);
        var userRepo = mock(UserRepository.class);

        ObjectProvider<JavaMailSender> mailProvider = mock(ObjectProvider.class);
        ObjectProvider<EmailOutboxRepository> outboxProvider = mock(ObjectProvider.class);
        JavaMailSender capturingSender = mock(JavaMailSender.class);
        EmailOutboxRepository outboxRepo = mock(EmailOutboxRepository.class);
        java.util.List<SimpleMailMessage> capturedMessages = new java.util.ArrayList<>();
        java.util.List<EmailOutbox> capturedOutbox = new java.util.ArrayList<>();

        when(mailProvider.getIfAvailable()).thenReturn(capturingSender);
        when(outboxProvider.getIfAvailable()).thenReturn(outboxRepo);
        org.mockito.Mockito.doAnswer(inv -> {
            capturedMessages.add(inv.getArgument(0));
            return null;
        }).when(capturingSender).send(any(SimpleMailMessage.class));
        when(outboxRepo.save(any())).thenAnswer(inv -> {
            EmailOutbox ob = inv.getArgument(0);
            capturedOutbox.add(ob);
            return ob;
        });

        EmailDeliveryService realEmailService = new EmailDeliveryService(
                mailProvider, outboxProvider, new ObjectMapper(),
                "smtp.example.test", "Trackora <noreply@trackora.ohotechn.com>", ""
        );

        var service = new SoftwareStoreOrderService(
                mock(SoftwareCatalogueService.class),
                mock(SoftwareProductRepository.class),
                planRepo, orderRepo, itemRepo, keyRepo, assignRepo, subRepo, actRepo, delRepo, auditRepo,
                crypto, new UnsupportedVendorActivationProvider(),
                mock(PaymentGatewayAdapter.class), mock(InvoiceRepository.class), mock(PaymentRecordRepository.class),
                orgRepo, userRepo, realEmailService,
                mock(BillingService.class), new FinancialDocumentNumberService(null),
                mock(SupplierTaxProfileService.class)
        );

        UUID orgId = UUID.randomUUID();
        UUID buyerId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID keyId = UUID.randomUUID();
        UUID deliveryId = UUID.randomUUID();
        String fullKey = "TRK-FULL-PROOF-9988-7766";
        String maskedKey = LicenseKeyCryptoService.maskKey(fullKey);

        Organisation org = mock(Organisation.class);
        when(org.getStatus()).thenReturn(OrganisationStatus.ACTIVE);
        when(orgRepo.findById(orgId)).thenReturn(Optional.of(org));

        User buyer = mock(User.class);
        when(buyer.getEmail()).thenReturn("buyer@acme.com");
        when(buyer.getStatus()).thenReturn(UserStatus.ACTIVE);
        when(userRepo.findById(buyerId)).thenReturn(Optional.of(buyer));

        SoftwareOrder order = new SoftwareOrder("SWO/26-27/PROOF", orgId, buyerId, null, "sto_proof", 100000L, 18000L, 118000L);
        try {
            var oid = SoftwareOrder.class.getDeclaredField("id");
            oid.setAccessible(true);
            oid.set(order, orderId);
        } catch (ReflectiveOperationException ignored) {}

        SoftwareLicenseKey key = new SoftwareLicenseKey(UUID.randomUUID(), null, UUID.randomUUID(), null,
                crypto.encrypt(fullKey), 1, crypto.fingerprint(fullKey), maskedKey, "7766", "ASSIGNED");
        SoftwareLicenseAssignment assignment = new SoftwareLicenseAssignment(orderId, UUID.randomUUID(), orgId, UUID.randomUUID(), null, keyId);
        SoftwareLicenseDelivery delivery = new SoftwareLicenseDelivery(orderId, orgId, "buyer@acme.com");

        when(delRepo.findById(deliveryId)).thenReturn(Optional.of(delivery));
        when(orderRepo.findById(orderId)).thenReturn(Optional.of(order));
        when(assignRepo.findAllByOrderId(orderId)).thenReturn(List.of(assignment));
        when(keyRepo.findById(keyId)).thenReturn(Optional.of(key));
        when(delRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "admin@ohotech.com", "Admin", UserRole.PLATFORM_SUPER_ADMIN);
        SoftwareLicenseDelivery sent = service.retryDelivery(deliveryId, admin);

        assertEquals("SENT", sent.getStatus());
        assertEquals(1, capturedMessages.size());
        String emailText = capturedMessages.get(0).getText();
        assertTrue(emailText != null && emailText.contains(fullKey));
        assertFalse(emailText.contains(maskedKey));
        assertFalse(capturedOutbox.isEmpty());
        for (EmailOutbox ob : capturedOutbox) {
            assertFalse(ob.getBody().contains(fullKey));
        }

        // Wrong recipient must be rejected and never sent
        SoftwareLicenseDelivery wrongRecipient = new SoftwareLicenseDelivery(orderId, orgId, "attacker@evil.com");
        UUID wrongId = UUID.randomUUID();
        when(delRepo.findById(wrongId)).thenReturn(Optional.of(wrongRecipient));
        SoftwareLicenseDelivery rejected = service.retryDelivery(wrongId, admin);
        assertEquals("RETRY_PENDING", rejected.getStatus());
        assertEquals(1, capturedMessages.size());

        // Unverified or inactive buyer must be rejected and never sent
        when(buyer.getStatus()).thenReturn(UserStatus.PENDING_VERIFICATION);
        SoftwareLicenseDelivery unverifiedDelivery = new SoftwareLicenseDelivery(orderId, orgId, "buyer@acme.com");
        UUID unverifiedId = UUID.randomUUID();
        when(delRepo.findById(unverifiedId)).thenReturn(Optional.of(unverifiedDelivery));
        SoftwareLicenseDelivery blockedUnverified = service.retryDelivery(unverifiedId, admin);
        assertEquals("RETRY_PENDING", blockedUnverified.getStatus());
        assertEquals(1, capturedMessages.size());

        // Restore active buyer; test unapproved/suspended organisation rejection
        when(buyer.getStatus()).thenReturn(UserStatus.ACTIVE);
        when(org.getStatus()).thenReturn(OrganisationStatus.PENDING_APPROVAL);
        SoftwareLicenseDelivery unapprovedOrgDelivery = new SoftwareLicenseDelivery(orderId, orgId, "buyer@acme.com");
        UUID unapprovedOrgId = UUID.randomUUID();
        when(delRepo.findById(unapprovedOrgId)).thenReturn(Optional.of(unapprovedOrgDelivery));
        SoftwareLicenseDelivery blockedOrg = service.retryDelivery(unapprovedOrgId, admin);
        assertEquals("RETRY_PENDING", blockedOrg.getStatus());
        assertEquals(1, capturedMessages.size());

        // Restore active org; test revoked assignment rejection
        when(org.getStatus()).thenReturn(OrganisationStatus.ACTIVE);
        SoftwareLicenseAssignment revokedAssignment = new SoftwareLicenseAssignment(orderId, UUID.randomUUID(), orgId, UUID.randomUUID(), null, keyId);
        revokedAssignment.markRevoked();
        when(assignRepo.findAllByOrderId(orderId)).thenReturn(List.of(revokedAssignment));
        SoftwareLicenseDelivery revokedDelivery = new SoftwareLicenseDelivery(orderId, orgId, "buyer@acme.com");
        UUID revokedDeliveryId = UUID.randomUUID();
        when(delRepo.findById(revokedDeliveryId)).thenReturn(Optional.of(revokedDelivery));
        SoftwareLicenseDelivery blockedRevoked = service.retryDelivery(revokedDeliveryId, admin);
        assertEquals("RETRY_PENDING", blockedRevoked.getStatus());
        assertEquals(1, capturedMessages.size());

        // Test assignment order mismatch rejection
        SoftwareLicenseAssignment wrongOrderAssignment = new SoftwareLicenseAssignment(UUID.randomUUID(), UUID.randomUUID(), orgId, UUID.randomUUID(), null, keyId);
        when(assignRepo.findAllByOrderId(orderId)).thenReturn(List.of(wrongOrderAssignment));
        SoftwareLicenseDelivery wrongOrderDelivery = new SoftwareLicenseDelivery(orderId, orgId, "buyer@acme.com");
        UUID wrongOrderDeliveryId = UUID.randomUUID();
        when(delRepo.findById(wrongOrderDeliveryId)).thenReturn(Optional.of(wrongOrderDelivery));
        SoftwareLicenseDelivery blockedWrongOrder = service.retryDelivery(wrongOrderDeliveryId, admin);
        assertEquals("RETRY_PENDING", blockedWrongOrder.getStatus());
        assertEquals(1, capturedMessages.size());

        // Test non-deliverable key status (REVOKED) rejection
        when(assignRepo.findAllByOrderId(orderId)).thenReturn(List.of(assignment));
        SoftwareLicenseKey revokedKey = new SoftwareLicenseKey(UUID.randomUUID(), null, UUID.randomUUID(), null,
                crypto.encrypt(fullKey), 1, crypto.fingerprint(fullKey), maskedKey, "7766", "REVOKED");
        when(keyRepo.findById(keyId)).thenReturn(Optional.of(revokedKey));
        SoftwareLicenseDelivery revokedKeyDelivery = new SoftwareLicenseDelivery(orderId, orgId, "buyer@acme.com");
        UUID revokedKeyDeliveryId = UUID.randomUUID();
        when(delRepo.findById(revokedKeyDeliveryId)).thenReturn(Optional.of(revokedKeyDelivery));
        SoftwareLicenseDelivery blockedRevokedKey = service.retryDelivery(revokedKeyDeliveryId, admin);
        assertEquals("RETRY_PENDING", blockedRevokedKey.getStatus());
        assertEquals(1, capturedMessages.size());

        verify(keyRepo, never()).lockNextAvailableKey(any(), any(), any());
    }

    @Test
    void shouldDeduplicateIdenticalMsiBinariesPreserveAliasesAndKeepManualReviewWhenNotSigned(@TempDir Path tempDir) throws Exception {
        var instRepo = mock(SoftwareInstallerRepository.class);
        var prodRepo = mock(SoftwareProductRepository.class);
        var assignRepo = mock(SoftwareLicenseAssignmentRepository.class);
        var tokenRepo = mock(SoftwareDownloadTokenRepository.class);
        var auditRepo = mock(SoftwareAuditEventRepository.class);
        var keyRepo = mock(SoftwareLicenseKeyRepository.class);
        var batchRepo = mock(SoftwareLicenseImportBatchRepository.class);
        var planRepo = mock(SoftwareSubscriptionPlanRepository.class);

        var installerService = new SoftwareInstallerService(
                instRepo, prodRepo, assignRepo, tokenRepo, auditRepo, tempDir.toString()
        );
        var importService = new SoftwareLicenseImportService(
                keyRepo, batchRepo, prodRepo, planRepo, crypto, auditRepo
        );
        var intakeService = new SupplierAssetIntakeService(prodRepo, installerService, importService);

        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "admin@ohotech.com", "Admin", UserRole.PLATFORM_SUPER_ADMIN);
        UUID draftProductId = UUID.randomUUID();

        when(prodRepo.findByCode(SupplierAssetIntakeService.TRACKORA_DRAFT_CODE)).thenReturn(Optional.empty());
        when(prodRepo.save(any())).thenAnswer(inv -> {
            SoftwareProduct p = inv.getArgument(0);
            try {
                var f = SoftwareProduct.class.getDeclaredField("id");
                f.setAccessible(true);
                f.set(p, draftProductId);
            } catch (ReflectiveOperationException ignored) {}
            return p;
        });

        SoftwareProduct draft = intakeService.ensureTrackoraDraftProduct(admin);
        assertEquals("DRAFT", draft.getSalesStatus());
        assertEquals(SupplierAssetIntakeService.TRACKORA_DRAFT_CODE, draft.getCode());

        byte[] msiHeaderBytes = new byte[]{(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0, (byte) 0xA1, (byte) 0xB1, 0x1A, (byte) 0xE1, 0x01, 0x02};
        java.util.concurrent.atomic.AtomicReference<SoftwareInstaller> stored = new java.util.concurrent.atomic.AtomicReference<>();
        UUID installerId = UUID.randomUUID();

        when(prodRepo.findById(draftProductId)).thenReturn(Optional.of(draft));
        when(instRepo.findFirstByProductIdAndSha256Checksum(eq(draftProductId), any()))
                .thenAnswer(inv -> Optional.ofNullable(stored.get()));
        when(instRepo.findById(installerId)).thenAnswer(inv -> Optional.ofNullable(stored.get()));
        when(instRepo.save(any())).thenAnswer(inv -> {
            SoftwareInstaller inst = inv.getArgument(0);
            if (inst.getId() == null) {
                try {
                    var f = SoftwareInstaller.class.getDeclaredField("id");
                    f.setAccessible(true);
                    f.set(inst, installerId);
                } catch (ReflectiveOperationException ignored) {}
            }
            stored.set(inst);
            return inst;
        });

        SoftwareInstaller canonical = intakeService.registerVerifiedSupplierMsiSet(
                draft,
                List.of(
                        new SupplierAssetIntakeService.NamedMsiPayload("TRACKORA_Main_Installable.msi", msiHeaderBytes),
                        new SupplierAssetIntakeService.NamedMsiPayload("TRACKORA_for_Transfer.msi", msiHeaderBytes),
                        new SupplierAssetIntakeService.NamedMsiPayload("TRACKORA_for_Sharing.msi", msiHeaderBytes),
                        new SupplierAssetIntakeService.NamedMsiPayload("TRACKORA_ for_Uploading.msi", msiHeaderBytes)
                ),
                "Windows Defender MpCmdRun",
                "NO_THREATS_DETECTED",
                "NotSigned",
                admin
        );

        assertEquals("NotSigned", canonical.getSignatureStatus());
        assertEquals("NO_THREATS_DETECTED", canonical.getMalwareScanStatus());
        assertEquals("MANUAL_REVIEW", canonical.getApprovalStatus());
        assertTrue(canonical.getFilenameAliases().contains("TRACKORA_Main_Installable.msi"));
        assertTrue(canonical.getFilenameAliases().contains("TRACKORA_for_Transfer.msi"));
        assertTrue(canonical.getFilenameAliases().contains("TRACKORA_for_Sharing.msi"));
        assertTrue(canonical.getFilenameAliases().contains("TRACKORA_ for_Uploading.msi"));

        long storedBinaryCount;
        try (var stream = java.nio.file.Files.walk(tempDir)) {
            storedBinaryCount = stream.filter(java.nio.file.Files::isRegularFile).count();
        }
        assertEquals(1L, storedBinaryCount);

        assertThrows(IllegalStateException.class,
                () -> installerService.approveAndPublishInstaller(installerId, "NotSigned", "NO_THREATS_DETECTED", admin));

        // Unmapped license workbook must require explicit owner confirmation
        byte[] xlsx = buildMinimalXlsx(false);
        assertThrows(IllegalStateException.class,
                () -> intakeService.importUnmappedKeysQuarantined("Trackora 1150 License Keys.xlsx", xlsx, false, admin));

        // When confirmed without product/plan match, rows must be quarantined (0 AVAILABLE)
        when(prodRepo.findByCode("SW-MAIN")).thenReturn(Optional.empty());
        when(planRepo.findByCode("SW-1Y")).thenReturn(Optional.empty());
        when(batchRepo.save(any())).thenAnswer(inv -> {
            SoftwareLicenseImportBatch b = inv.getArgument(0);
            try {
                var f = SoftwareLicenseImportBatch.class.getDeclaredField("id");
                f.setAccessible(true);
                f.set(b, UUID.randomUUID());
            } catch (ReflectiveOperationException ignored) {}
            return b;
        });
        var unmappedResult = intakeService.importUnmappedKeysQuarantined("Trackora 1150 License Keys.xlsx", xlsx, true, admin);
        assertEquals(0, unmappedResult.batch().getImportedCount());
        assertEquals(1, unmappedResult.batch().getQuarantinedCount());
    }

    @Test
    void shouldRejectExpiredReusedCrossTenantAndRevokedSubscriptionDownloadTokens(@TempDir Path tempDir) throws Exception {
        var instRepo = mock(SoftwareInstallerRepository.class);
        var prodRepo = mock(SoftwareProductRepository.class);
        var assignRepo = mock(SoftwareLicenseAssignmentRepository.class);
        var tokenRepo = mock(SoftwareDownloadTokenRepository.class);
        var auditRepo = mock(SoftwareAuditEventRepository.class);
        var subRepo = mock(SoftwareSubscriptionRepository.class);

        var installerService = new SoftwareInstallerService(
                instRepo, prodRepo, assignRepo, tokenRepo, auditRepo, tempDir.toString()
        );
        installerService.setSubscriptionRepository(subRepo);

        UUID orgId = UUID.randomUUID();
        UUID otherOrgId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        UUID installerId = UUID.randomUUID();
        TrackoraPrincipal customer = new TrackoraPrincipal(UUID.randomUUID(), orgId, "buyer@acme.com", "Buyer", UserRole.ORG_ADMIN);
        TrackoraPrincipal otherCustomer = new TrackoraPrincipal(UUID.randomUUID(), otherOrgId, "other@evil.com", "Other", UserRole.ORG_ADMIN);

        java.nio.file.Path bin = tempDir.resolve("test.msi");
        java.nio.file.Files.write(bin, new byte[]{(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0});
        SoftwareInstaller published = new SoftwareInstaller(productId, null, "1.0.0", "test.msi", 4, "application/x-msi", "abc", "test.msi", "Publisher");
        published.markApprovedAndPublished(UUID.randomUUID(), "VERIFIED", "CLEAN");

        when(instRepo.findById(installerId)).thenReturn(Optional.of(published));
        when(assignRepo.existsByOrganisationIdAndProductIdAndRevokedAtIsNull(orgId, productId)).thenReturn(true);

        // Expired token
        SoftwareDownloadToken expired = new SoftwareDownloadToken("tok-exp", installerId, orgId, customer.userId(), Instant.now().minusSeconds(60));
        when(tokenRepo.findByToken("tok-exp")).thenReturn(Optional.of(expired));
        assertThrows(UnauthorizedException.class, () -> installerService.consumeTokenAndReadBytes("tok-exp", customer));

        // Reused token
        SoftwareDownloadToken reused = new SoftwareDownloadToken("tok-used", installerId, orgId, customer.userId(), Instant.now().plusSeconds(300));
        reused.markUsed();
        when(tokenRepo.findByToken("tok-used")).thenReturn(Optional.of(reused));
        assertThrows(UnauthorizedException.class, () -> installerService.consumeTokenAndReadBytes("tok-used", customer));

        // Cross-tenant token
        SoftwareDownloadToken cross = new SoftwareDownloadToken("tok-cross", installerId, orgId, customer.userId(), Instant.now().plusSeconds(300));
        when(tokenRepo.findByToken("tok-cross")).thenReturn(Optional.of(cross));
        assertThrows(UnauthorizedException.class, () -> installerService.consumeTokenAndReadBytes("tok-cross", otherCustomer));

        // Revoked / expired subscription at download redemption time
        SoftwareSubscription revokedSub = new SoftwareSubscription(orgId, productId, null, UUID.randomUUID(), null, UUID.randomUUID(), "REVOKED", Instant.now().minusSeconds(10), Instant.now().plusSeconds(1000));
        when(subRepo.findAllByOrganisationIdOrderByCreatedAtDesc(orgId)).thenReturn(List.of(revokedSub));
        SoftwareDownloadToken subRevokedTok = new SoftwareDownloadToken("tok-revsub", installerId, orgId, customer.userId(), Instant.now().plusSeconds(300));
        when(tokenRepo.findByToken("tok-revsub")).thenReturn(Optional.of(subRevokedTok));
        assertThrows(UnauthorizedException.class, () -> installerService.consumeTokenAndReadBytes("tok-revsub", customer));
    }

    @Test
    void shouldUseSqlCountsAndBoundedPaginationInAdminStoreController() {
        var catService = mock(SoftwareCatalogueService.class);
        var keyRepo = mock(SoftwareLicenseKeyRepository.class);
        var orderRepo = mock(SoftwareOrderRepository.class);
        var delivRepo = mock(SoftwareLicenseDeliveryRepository.class);
        var controller = new AdminSoftwareStoreController(
                catService,
                mock(SoftwareLicenseImportService.class),
                mock(SoftwareStoreOrderService.class),
                mock(SoftwareInstallerService.class),
                keyRepo,
                orderRepo,
                delivRepo,
                mock(SoftwareInstallerRepository.class),
                mock(SoftwareAuditEventRepository.class)
        );
        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "admin@ohotech.com", "Admin", UserRole.PLATFORM_SUPER_ADMIN);

        when(catService.countProducts()).thenReturn(2L);
        when(catService.countPublishedProducts()).thenReturn(1L);
        when(orderRepo.count()).thenReturn(5L);
        when(orderRepo.countByStatus("FULFILLED")).thenReturn(4L);
        when(delivRepo.countByStatus("FAILED")).thenReturn(0L);

        var summary = controller.getSummary(admin);
        assertEquals(2L, summary.totalProducts());
        assertEquals(1L, summary.publishedProducts());
        assertEquals(5L, summary.totalOrders());
        verify(catService, never()).listAllProductsAdmin();
        verify(orderRepo, never()).findAllByOrderByCreatedAtDesc();
        verify(delivRepo, never()).findAllByOrderByCreatedAtDesc();

        when(keyRepo.findAllByOrderByCreatedAtDesc(any(org.springframework.data.domain.Pageable.class))).thenReturn(List.of());
        controller.listLicensesMasked(admin, 0, 5000);
        verify(keyRepo).findAllByOrderByCreatedAtDesc(org.springframework.data.domain.PageRequest.of(0, 500));
    }

    @Test
    void shouldHandleCleanInfectedAndUnavailableClamAvScans(@TempDir Path tempDir) throws Exception {
        // Blank command -> fail closed (SCAN_PENDING)
        var blankScanner = new ClamAvInstallerSecurityScanner("", 10);
        var blankOut = blankScanner.scanInstaller("test.msi", new byte[]{1, 2, 3, 4});
        assertEquals("SCAN_PENDING", blankOut.malwareScanStatus());

        // Missing binary -> fail closed (SCAN_FAILED)
        var missingScanner = new ClamAvInstallerSecurityScanner(tempDir.resolve("missing-clamscan.exe").toString(), 10);
        var missingOut = missingScanner.scanInstaller("test.msi", new byte[]{1, 2, 3, 4});
        assertEquals("SCAN_FAILED", missingOut.malwareScanStatus());

        // Clean exit (0) and Infected exit (1) via safe test fixture script
        boolean isWin = System.getProperty("os.name").toLowerCase().contains("win");
        Path cleanScript = tempDir.resolve(isWin ? "clean.bat" : "clean.sh");
        Path infectedScript = tempDir.resolve(isWin ? "infected.bat" : "infected.sh");
        java.nio.file.Files.writeString(cleanScript, isWin ? "@echo off\r\nexit /b 0\r\n" : "#!/bin/sh\nexit 0\n");
        java.nio.file.Files.writeString(infectedScript, isWin ? "@echo off\r\nexit /b 1\r\n" : "#!/bin/sh\nexit 1\n");
        if (!isWin) {
            cleanScript.toFile().setExecutable(true);
            infectedScript.toFile().setExecutable(true);
        }

        var cleanOut = new ClamAvInstallerSecurityScanner(cleanScript.toString(), 10).scanInstaller("clean.msi", new byte[]{1, 2, 3, 4});
        assertEquals("CLEAN", cleanOut.malwareScanStatus());

        var infectedOut = new ClamAvInstallerSecurityScanner(infectedScript.toString(), 10).scanInstaller("eicar.msi", new byte[]{1, 2, 3, 4});
        assertEquals("INFECTED", infectedOut.malwareScanStatus());

        // Invalid scanner exit code (2) -> SCAN_FAILED
        Path errorScript = tempDir.resolve(isWin ? "error.bat" : "error.sh");
        java.nio.file.Files.writeString(errorScript, isWin ? "@echo off\r\nexit /b 2\r\n" : "#!/bin/sh\nexit 2\n");
        if (!isWin) {
            errorScript.toFile().setExecutable(true);
        }
        var errOut = new ClamAvInstallerSecurityScanner(errorScript.toString(), 10).scanInstaller("err.msi", new byte[]{1, 2, 3, 4});
        assertEquals("SCAN_FAILED", errOut.malwareScanStatus());

        // Timeout -> SCAN_FAILED (5s minimum timeout)
        Path slowScript = tempDir.resolve(isWin ? "slow.bat" : "slow.sh");
        java.nio.file.Files.writeString(slowScript, isWin ? "@echo off\r\nping -n 10 127.0.0.1 >nul\r\n" : "#!/bin/sh\nsleep 10\n");
        if (!isWin) {
            slowScript.toFile().setExecutable(true);
        }
        var timeoutOut = new ClamAvInstallerSecurityScanner(slowScript.toString(), 1).scanInstaller("slow.msi", new byte[]{1, 2, 3, 4});
        assertEquals("SCAN_FAILED", timeoutOut.malwareScanStatus());

        // Publishing must be rejected when scan status is SCAN_FAILED or INFECTED
        var instRepo = mock(SoftwareInstallerRepository.class);
        var installerService = new SoftwareInstallerService(
                instRepo, mock(SoftwareProductRepository.class), mock(SoftwareLicenseAssignmentRepository.class),
                mock(SoftwareDownloadTokenRepository.class), mock(SoftwareAuditEventRepository.class), tempDir.toString()
        );
        UUID instId = UUID.randomUUID();
        SoftwareInstaller failedInst = new SoftwareInstaller(UUID.randomUUID(), null, "1.0.0", "bad.msi", 4, "application/x-msi", "abc", "bad.msi", null);
        failedInst.recordScanOutcome("CLAMAV", "SCAN_FAILED", "UNVERIFIED", null);
        assertEquals("QUARANTINED", failedInst.getApprovalStatus());
        when(instRepo.findById(instId)).thenReturn(Optional.of(failedInst));
        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "admin@ohotech.com", "Admin", UserRole.PLATFORM_SUPER_ADMIN);
        assertThrows(IllegalStateException.class, () -> installerService.approveAndPublishInstaller(instId, "VERIFIED", "CLEAN", admin));
    }

    private byte[] buildMinimalXlsx(boolean includeMacro) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            zos.putNextEntry(new ZipEntry("xl/sharedStrings.xml"));
            zos.write("<sst><si><t>SW-MAIN</t></si><si><t>SW-1Y</t></si><si><t>XLSX-KEY-1111-9999</t></si></sst>".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();

            zos.putNextEntry(new ZipEntry("xl/worksheets/sheet1.xml"));
            zos.write("<worksheet><sheetData><row r=\"1\"><c r=\"A1\" t=\"inlineStr\"><is><t>productCode</t></is></c><c r=\"B1\" t=\"inlineStr\"><is><t>planCode</t></is></c><c r=\"C1\" t=\"inlineStr\"><is><t>licenseKey</t></is></c></row><row r=\"2\"><c r=\"A2\" t=\"s\"><v>0</v></c><c r=\"B2\" t=\"s\"><v>1</v></c><c r=\"C2\" t=\"s\"><v>2</v></c></row></sheetData></worksheet>".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();

            if (includeMacro) {
                zos.putNextEntry(new ZipEntry("xl/vbaProject.bin"));
                zos.write("macro".getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
            }
        }
        return baos.toByteArray();
    }
}
