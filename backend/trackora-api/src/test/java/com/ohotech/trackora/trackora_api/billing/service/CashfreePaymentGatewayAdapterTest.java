package com.ohotech.trackora.trackora_api.billing.service;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CashfreePaymentGatewayAdapterTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldReturnBlockedWhenCredentialsAreUnset() {
        CashfreePaymentGatewayAdapter adapter = new CashfreePaymentGatewayAdapter(
                "", "", "SANDBOX", "2025-01-01", objectMapper
        );
        assertFalse(adapter.isConfigured());
        assertEquals("UNCONFIGURED", adapter.gatewayName());
        assertEquals("sandbox", adapter.environmentMode());
        assertEquals("https://sandbox.cashfree.com/pg/orders", adapter.getOrdersEndpoint());

        var result = adapter.createOrder(UUID.randomUUID(), UUID.randomUUID(), 236000L, "INR", "idem-1");
        assertFalse(result.configured());
        assertEquals("BLOCKED_GATEWAY_UNCONFIGURED", result.status());
    }

    @Test
    void shouldBlockProductionLiveCheckoutWhenSafetyGateIsDisabled() {
        CashfreePaymentGatewayAdapter adapter = new CashfreePaymentGatewayAdapter(
                "app_prod_placeholder",
                "cfsk_ma_prod_placeholder",
                "PRODUCTION",
                "2025-01-01",
                "https://trackora.ohotechn.com/dashboard/billing",
                false,
                objectMapper
        );
        var order = adapter.createOrder(UUID.randomUUID(), UUID.randomUUID(), 236000L, "INR", "idem-prod-1");
        assertFalse(order.configured());
        assertEquals("BLOCKED_LIVE_CHECKOUT_DISABLED", order.status());

        var refund = adapter.initiateRefund("trk_123", "ref_1", 236000L, "test");
        assertFalse(refund.success());
        assertEquals("BLOCKED_LIVE_CHECKOUT_DISABLED", refund.refundStatus());
    }

    @Test
    void shouldRejectProdKeyInSandboxAndTestKeyInProduction() {
        assertThrows(
                IllegalStateException.class,
                () -> new CashfreePaymentGatewayAdapter(
                        "app_123", "cfsk_ma_prod_dummy_key", "SANDBOX", "2025-01-01", objectMapper
                )
        );
        assertThrows(
                IllegalStateException.class,
                () -> new CashfreePaymentGatewayAdapter(
                        "app_123", "cfsk_ma_test_dummy_key", "PRODUCTION", "2025-01-01", objectMapper
                )
        );
        assertThrows(
                IllegalStateException.class,
                () -> new CashfreePaymentGatewayAdapter(
                        "app_123", "cfsk_ma_test_dummy_key", "STAGING", "2025-01-01", objectMapper
                )
        );
    }

    @Test
    void shouldRejectNonInrCurrency() {
        CashfreePaymentGatewayAdapter adapter = new CashfreePaymentGatewayAdapter(
                "app-id", "cfsk_ma_test_secret", "SANDBOX", "2025-01-01", objectMapper
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> adapter.createOrder(UUID.randomUUID(), UUID.randomUUID(), 236000L, "USD", "idem-2")
        );
    }

    @Test
    void shouldVerifyValidCashfreeWebhookSignatureAndRejectReplays() throws Exception {
        String secret = "cfsk_ma_test_secret_123456";
        CashfreePaymentGatewayAdapter adapter = new CashfreePaymentGatewayAdapter(
                "cf_test_app", secret, "SANDBOX", "2025-01-01", objectMapper
        );
        assertTrue(adapter.isConfigured());
        assertEquals("CASHFREE_SANDBOX", adapter.gatewayName());

        String timestamp = String.valueOf(Instant.now().toEpochMilli());
        String rawBody = "{\"type\":\"PAYMENT_SUCCESS_WEBHOOK\",\"data\":{\"order\":{\"order_id\":\"trk_123\",\"order_amount\":2360.00}}}";
        String signed = timestamp + rawBody;

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String signature = Base64.getEncoder().encodeToString(mac.doFinal(signed.getBytes(StandardCharsets.UTF_8)));

        assertTrue(adapter.verifyWebhookSignature(timestamp, rawBody, signature));
        assertFalse(adapter.verifyWebhookSignature(timestamp, rawBody + " ", signature));

        // Expired replay timestamp (> 5 minutes old) must fail
        String oldTimestamp = String.valueOf(Instant.now().minusSeconds(600).toEpochMilli());
        Mac macOld = Mac.getInstance("HmacSHA256");
        macOld.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String oldSig = Base64.getEncoder().encodeToString(macOld.doFinal((oldTimestamp + rawBody).getBytes(StandardCharsets.UTF_8)));
        assertFalse(adapter.verifyWebhookSignature(oldTimestamp, rawBody, oldSig));
    }
}
