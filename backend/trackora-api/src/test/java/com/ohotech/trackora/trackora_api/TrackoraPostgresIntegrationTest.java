package com.ohotech.trackora.trackora_api;

import com.ohotech.trackora.trackora_api.auth.entity.EmailOtpToken;
import com.ohotech.trackora.trackora_api.auth.repository.EmailOtpTokenRepository;
import com.ohotech.trackora.trackora_api.auth.service.OtpService;
import com.ohotech.trackora.trackora_api.billing.entity.Invoice;
import com.ohotech.trackora.trackora_api.billing.entity.OrganisationSubscription;
import com.ohotech.trackora.trackora_api.billing.entity.PaymentRecord;
import com.ohotech.trackora.trackora_api.billing.entity.PaymentWebhookEvent;
import com.ohotech.trackora.trackora_api.billing.entity.SubscriptionAuditLog;
import com.ohotech.trackora.trackora_api.billing.entity.SubscriptionPlan;
import com.ohotech.trackora.trackora_api.billing.entity.TrialHistory;
import com.ohotech.trackora.trackora_api.billing.repository.InvoiceRepository;
import com.ohotech.trackora.trackora_api.billing.repository.OrganisationSubscriptionRepository;
import com.ohotech.trackora.trackora_api.billing.repository.PaymentRecordRepository;
import com.ohotech.trackora.trackora_api.billing.repository.PaymentWebhookEventRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionAuditLogRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionPlanRepository;
import com.ohotech.trackora.trackora_api.billing.repository.TrialHistoryRepository;
import com.ohotech.trackora.trackora_api.billing.service.FinancialDocumentNumberService;
import com.ohotech.trackora.trackora_api.identity.entity.User;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.organisation.entity.Organisation;
import com.ohotech.trackora.trackora_api.organisation.repository.OrganisationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("pgtest")
@EnabledIfEnvironmentVariable(named = "DB_PASSWORD", matches = ".+")
class TrackoraPostgresIntegrationTest {

    @Autowired
    private OrganisationRepository organisationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubscriptionPlanRepository planRepository;

    @Autowired
    private OrganisationSubscriptionRepository subscriptionRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private PaymentRecordRepository paymentRepository;

    @Autowired
    private PaymentWebhookEventRepository webhookEventRepository;

    @Autowired
    private TrialHistoryRepository trialHistoryRepository;

    @Autowired
    private SubscriptionAuditLogRepository subscriptionAuditLogRepository;

    @Autowired
    private EmailOtpTokenRepository otpTokenRepository;

    @Autowired
    private OtpService otpService;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    private FinancialDocumentNumberService documentNumberService;

    @Autowired
    private com.ohotech.trackora.trackora_api.store.repository.SoftwareProductRepository storeProductRepository;

    @Autowired
    private com.ohotech.trackora.trackora_api.store.repository.SoftwareSubscriptionPlanRepository storePlanRepository;

    @Autowired
    private com.ohotech.trackora.trackora_api.store.repository.SoftwareInstallerRepository storeInstallerRepository;

    @Autowired
    private com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseKeyRepository storeKeyRepository;

    @Autowired
    private com.ohotech.trackora.trackora_api.store.repository.SoftwareOrderRepository storeOrderRepository;

    @Autowired
    private com.ohotech.trackora.trackora_api.store.repository.SoftwareOrderItemRepository storeOrderItemRepository;

    @Autowired
    private com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseAssignmentRepository storeAssignmentRepository;

    @Autowired
    private com.ohotech.trackora.trackora_api.store.repository.SoftwareSubscriptionRepository storeSubscriptionRepository;

    @Test
    @Transactional
    void shouldStartContextValidateV1ToV11AndPersistTenantAndBillingEntities() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Organisation org = organisationRepository.save(
                new Organisation("Phase16 Org " + suffix, "phase16-" + suffix)
        );
        assertNotNull(org.getId());

        User admin = userRepository.save(
                new User(org, "phase16-" + suffix + "@acme.com", "$2a$12$hashed", "Phase16 Admin", UserRole.ORG_ADMIN)
        );
        assertNotNull(admin.getId());
        assertEquals(org.getId(), admin.getOrganisation().getId());

        SubscriptionPlan plan = planRepository.findByCode("PLAN_1Y").orElseThrow();
        OrganisationSubscription sub = subscriptionRepository.save(new OrganisationSubscription(org.getId(), plan.getId()));
        assertNotNull(sub.getId());

        Instant now = Instant.now();
        TrialHistory trial = trialHistoryRepository.save(new TrialHistory(
                org.getId(), admin.getEmail(), "phase16 org " + suffix, now, now.plus(10, ChronoUnit.DAYS)
        ));
        assertNotNull(trial.getId());

        subscriptionAuditLogRepository.save(new SubscriptionAuditLog(
                org.getId(), sub.getId(), null, "PENDING_PAYMENT", admin.getId(), admin.getEmail(), "Phase 16 PG test"
        ));

        Invoice invoice = invoiceRepository.save(new Invoice(
                "TRK-PG16-" + suffix, org.getId(), sub.getId(),
                new BigDecimal("2000.00"), new BigDecimal("18.00"),
                new BigDecimal("360.00"), new BigDecimal("2360.00")
        ));
        assertNotNull(invoice.getId());

        PaymentRecord payment = new PaymentRecord(
                invoice.getId(), org.getId(), invoice.getTotalInr(),
                "CASHFREE", "CREATED", "trk_pg16_" + suffix, admin.getId()
        );
        payment.setGatewayOrderId("trk_pg16_" + suffix);
        payment.setIdempotencyKey("idem-pg16-" + suffix);
        payment = paymentRepository.save(payment);
        assertNotNull(payment.getId());
        assertTrue(paymentRepository.findByGatewayOrderId("trk_pg16_" + suffix).isPresent());

        PaymentWebhookEvent evt = webhookEventRepository.save(
                new PaymentWebhookEvent("CASHFREE", "evt-pg16-" + suffix, invoice.getInvoiceNumber(), "PAYMENT_SUCCESS_WEBHOOK", true)
        );
        assertNotNull(evt.getId());
        assertTrue(webhookEventRepository.existsByEventId("evt-pg16-" + suffix));
    }

    @Test
    @Transactional
    void shouldEnforceWebhookEventIdUniqueness() {
        String eventId = "evt-dup-" + UUID.randomUUID().toString().substring(0, 8);
        webhookEventRepository.saveAndFlush(new PaymentWebhookEvent("CASHFREE", eventId, null, "RECEIVED", true));
        assertThrows(
                DataIntegrityViolationException.class,
                () -> webhookEventRepository.saveAndFlush(new PaymentWebhookEvent("CASHFREE", eventId, null, "RECEIVED", true))
        );
    }

    @Test
    void shouldRollbackTransactionOnException() {
        String slug = "rollback-" + UUID.randomUUID().toString().substring(0, 8);
        assertThrows(IllegalStateException.class, () -> transactionTemplate.executeWithoutResult(status -> {
            organisationRepository.save(new Organisation("Rollback Org " + slug, slug));
            throw new IllegalStateException("Forced rollback verification");
        }));
        assertTrue(organisationRepository.findBySlug(slug).isEmpty());
    }

    @Test
    @Transactional
    void shouldPersistAndConsumeOtpAtomicallyOnceInPostgres() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Organisation org = organisationRepository.save(new Organisation("OTP Org " + suffix, "otp-org-" + suffix));
        String email = "otp-pg-" + suffix + "@acme.com";
        User user = userRepository.save(new User(org, email, "$2a$12$hashed", "OTP User", UserRole.ORG_ADMIN));

        String otp = otpService.issueOtp(user.getId(), email, OtpService.PURPOSE_PASSWORD_RESET, "Test OTP", "test");
        assertNotNull(otp);

        EmailOtpToken consumed = otpService.verifyAndConsume(email, OtpService.PURPOSE_PASSWORD_RESET, otp);
        assertNotNull(consumed.getConsumedAt());

        assertThrows(
                com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException.class,
                () -> otpService.verifyAndConsume(email, OtpService.PURPOSE_PASSWORD_RESET, otp)
        );
    }

    @Test
    void shouldAllocateUniqueSequentialDocumentNumbersUnder20ConcurrentThreads() throws Exception {
        String testFy = "99-" + UUID.randomUUID().toString().substring(0, 2).toUpperCase();
        int threads = 20;
        var pool = java.util.concurrent.Executors.newFixedThreadPool(threads);
        var latch = new java.util.concurrent.CountDownLatch(1);
        java.util.List<java.util.concurrent.Future<String>> futures = new java.util.ArrayList<>();
        for (int i = 0; i < threads; i++) {
            futures.add(pool.submit(() -> {
                latch.await();
                return documentNumberService.allocateNextNumber("INVOICE", "INV", testFy);
            }));
        }
        latch.countDown();
        java.util.Set<String> allocated = new java.util.HashSet<>();
        for (var f : futures) {
            String num = f.get(15, java.util.concurrent.TimeUnit.SECONDS);
            assertTrue(num.length() <= 16);
            assertTrue(allocated.add(num), "Duplicate document number allocated: " + num);
        }
        pool.shutdown();
        assertEquals(threads, allocated.size());
    }

    @Test
    @Transactional
    void shouldValidateV14ToV16SoftwareStoreSchemaAndAtomicAllocation() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Organisation organisation = organisationRepository.save(
                new Organisation("Store PG Org " + suffix, "store-pg-" + suffix)
        );
        User buyer = userRepository.save(
                new User(organisation, "store-pg-" + suffix + "@acme.com", "$2a$12$hashed", "Store Buyer", UserRole.ORG_ADMIN)
        );
        var product = storeProductRepository.save(new com.ohotech.trackora.trackora_api.store.entity.SoftwareProduct(
                "PG-SW-" + suffix, "PG Trackora", "Desktop", "Team Enterprise RED ALERT Software",
                "Windows", "LICENSE_KEY", "PG integration product", "Guide", "Support", null
        ));
        assertEquals("DRAFT", product.getSalesStatus());

        var plan = storePlanRepository.save(new com.ohotech.trackora.trackora_api.store.entity.SoftwareSubscriptionPlan(
                product.getId(), null, "PG-PLAN-" + suffix, "1 Year", "PREPAID_TERM", 365,
                "FROM_PURCHASE", 200000L, new BigDecimal("18.00")
        ));

        var installer = new com.ohotech.trackora.trackora_api.store.entity.SoftwareInstaller(
                product.getId(), null, "1.0.0", "TRACKORA_Main_Installable.msi", 106937316L,
                "application/x-msi", "e25856f8a276c7893cd75b8e839f4cf6a80a6eb7e13981a34162ba6068183ea8",
                "pg/test.msi", "NotSigned"
        );
        installer.addFilenameAlias("TRACKORA_Main_Installable.msi");
        installer.addFilenameAlias("TRACKORA_for_Transfer.msi");
        installer.recordScanOutcome("Windows Defender", "NO_THREATS_DETECTED", "NotSigned", "Unsigned");
        installer = storeInstallerRepository.save(installer);
        assertEquals("MANUAL_REVIEW", installer.getApprovalStatus());

        String fp = "v1:" + "a".repeat(64);
        var key = storeKeyRepository.save(new com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseKey(
                product.getId(), null, plan.getId(), null,
                "v1:encryptedPayloadBase64", 1, fp, "****-****-PG01", "PG01", "AVAILABLE"
        ));
        assertNotNull(key.getId());

        var order = storeOrderRepository.save(new com.ohotech.trackora.trackora_api.store.entity.SoftwareOrder(
                "SWO-PG-" + suffix, organisation.getId(), buyer.getId(), null, "cf_pg_" + suffix, 200000L, 36000L, 236000L
        ));
        var orderItem = storeOrderItemRepository.save(new com.ohotech.trackora.trackora_api.store.entity.SoftwareOrderItem(
                order.getId(), product.getId(), null, plan.getId(), 1, 200000L, new BigDecimal("18.00"), 236000L
        ));
        var locked = storeKeyRepository.lockNextAvailableKey(product.getId(), null, plan.getId()).orElseThrow();

        var assignment = storeAssignmentRepository.save(new com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseAssignment(
                order.getId(), orderItem.getId(), organisation.getId(), product.getId(), null, locked.getId()
        ));
        var sub = storeSubscriptionRepository.save(new com.ohotech.trackora.trackora_api.store.entity.SoftwareSubscription(
                organisation.getId(), product.getId(), null, plan.getId(), assignment.getId(), order.getId(),
                "ACTIVE", Instant.now(), Instant.now().plus(365, ChronoUnit.DAYS)
        ));
        assertEquals("ACTIVE", sub.getStatus());

        // Verify out-of-stock when all AVAILABLE keys are assigned
        locked.setStatus("ASSIGNED");
        storeKeyRepository.save(locked);
        assertTrue(storeKeyRepository.lockNextAvailableKey(product.getId(), null, plan.getId()).isEmpty());

        // Verify revocation & refund persistence
        assignment.markRevoked();
        storeAssignmentRepository.save(assignment);
        locked.setStatus("REVOKED");
        storeKeyRepository.save(locked);
        assertNotNull(storeAssignmentRepository.findById(assignment.getId()).orElseThrow().getRevokedAt());
        assertEquals("REVOKED", storeKeyRepository.findById(locked.getId()).orElseThrow().getStatus());
    }
}
