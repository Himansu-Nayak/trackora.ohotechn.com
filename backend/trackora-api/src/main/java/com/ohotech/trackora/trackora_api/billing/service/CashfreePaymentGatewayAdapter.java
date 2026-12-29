package com.ohotech.trackora.trackora_api.billing.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

/**
 * Cashfree Payments PG API v2025-01-01 adapter.
 *
 * <p>Uses server-side credentials only ({@code CASHFREE_APP_ID} / {@code CASHFREE_SECRET_KEY}).
 * Enforces strict environment-to-key-prefix separation so production secrets cannot be used in sandbox
 * and sandbox secrets cannot be used in production.
 */
@Component
@Primary
public class CashfreePaymentGatewayAdapter implements PaymentGatewayAdapter {

    private static final String SANDBOX_BASE = "https://sandbox.cashfree.com/pg";
    private static final String PRODUCTION_BASE = "https://api.cashfree.com/pg";
    private static final long WEBHOOK_REPLAY_WINDOW_SECONDS = 300L;

    private final String appId;
    private final String secretKey;
    private final String environment;
    private final String apiVersion;
    private final String returnUrlBase;
    private final boolean liveCheckoutEnabled;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @org.springframework.beans.factory.annotation.Autowired
    public CashfreePaymentGatewayAdapter(
            @Value("${trackora.payment.cashfree.app-id:}") String appId,
            @Value("${trackora.payment.cashfree.secret-key:}") String secretKey,
            @Value("${trackora.payment.cashfree.environment:SANDBOX}") String environment,
            @Value("${trackora.payment.cashfree.api-version:2025-01-01}") String apiVersion,
            @Value("${trackora.payment.cashfree.live-checkout-enabled:false}") boolean liveCheckoutEnabled,
            ObjectMapper objectMapper
    ) {
        this(appId, secretKey, environment, apiVersion, "https://trackora.ohotechn.com/dashboard/billing", liveCheckoutEnabled, objectMapper);
    }

    public CashfreePaymentGatewayAdapter(
            String appId,
            String secretKey,
            String environment,
            String apiVersion,
            ObjectMapper objectMapper
    ) {
        this(appId, secretKey, environment, apiVersion, "https://trackora.ohotechn.com/dashboard/billing", false, objectMapper);
    }

    public CashfreePaymentGatewayAdapter(
            String appId,
            String secretKey,
            String environment,
            String apiVersion,
            String returnUrlBase,
            ObjectMapper objectMapper
    ) {
        this(appId, secretKey, environment, apiVersion, returnUrlBase, false, objectMapper);
    }

    public CashfreePaymentGatewayAdapter(
            String appId,
            String secretKey,
            String environment,
            String apiVersion,
            String returnUrlBase,
            boolean liveCheckoutEnabled,
            ObjectMapper objectMapper
    ) {
        this.appId = appId != null ? appId.trim() : "";
        this.secretKey = secretKey != null ? secretKey.trim() : "";
        this.environment = environment != null ? environment.trim().toUpperCase() : "SANDBOX";
        this.apiVersion = apiVersion != null && !apiVersion.isBlank() ? apiVersion.trim() : "2025-01-01";
        this.returnUrlBase = returnUrlBase != null && !returnUrlBase.isBlank()
                ? returnUrlBase.trim()
                : "https://trackora.ohotechn.com/dashboard/billing";
        this.liveCheckoutEnabled = liveCheckoutEnabled;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        validateConfiguration();
    }

    private void validateConfiguration() {
        if (!"SANDBOX".equals(environment) && !"PRODUCTION".equals(environment)) {
            throw new IllegalStateException("Unsupported CASHFREE_ENV: " + environment + ". Allowed: SANDBOX, PRODUCTION.");
        }
        if (!secretKey.isBlank()) {
            if ("SANDBOX".equals(environment) && secretKey.startsWith("cfsk_ma_prod_")) {
                throw new IllegalStateException(
                        "Cashfree configuration error: production secret key prefix cannot be used when CASHFREE_ENV=SANDBOX."
                );
            }
            if ("PRODUCTION".equals(environment) && secretKey.startsWith("cfsk_ma_test_")) {
                throw new IllegalStateException(
                        "Cashfree configuration error: sandbox secret key prefix cannot be used when CASHFREE_ENV=PRODUCTION."
                );
            }
        }
    }

    @Override
    public String gatewayName() {
        return isConfigured() ? "CASHFREE_" + environment : "UNCONFIGURED";
    }

    @Override
    public String environmentMode() {
        return "PRODUCTION".equals(environment) ? "production" : "sandbox";
    }

    @Override
    public boolean isConfigured() {
        return !appId.isBlank() && !secretKey.isBlank();
    }

    public String getBaseUrl() {
        return "PRODUCTION".equals(environment) ? PRODUCTION_BASE : SANDBOX_BASE;
    }

    public String getOrdersEndpoint() {
        return getBaseUrl() + "/orders";
    }

    @Override
    public GatewayOrderResult createOrder(
            UUID organisationId,
            UUID invoiceId,
            long amountPaise,
            String currency,
            String idempotencyKey
    ) {
        if (!"INR".equalsIgnoreCase(currency)) {
            throw new IllegalArgumentException("Only INR currency is supported for Cashfree orders.");
        }
        if (amountPaise <= 0) {
            throw new IllegalArgumentException("Order amount must be positive.");
        }
        String orderId = "trk_" + invoiceId.toString().replace("-", "").substring(0, 20);
        if (!isConfigured()) {
            return new GatewayOrderResult(
                    false,
                    "BLOCKED_GATEWAY_UNCONFIGURED",
                    "UNCONFIGURED",
                    orderId,
                    null,
                    environmentMode(),
                    "Cashfree credentials (CASHFREE_APP_ID / CASHFREE_SECRET_KEY) are not configured. Invoice saved as ISSUED."
            );
        }

        if ("PRODUCTION".equals(environment) && !liveCheckoutEnabled) {
            return new GatewayOrderResult(
                    false,
                    "BLOCKED_LIVE_CHECKOUT_DISABLED",
                    gatewayName(),
                    orderId,
                    null,
                    environmentMode(),
                    "Production live checkout is disabled by safety gate (CASHFREE_LIVE_CHECKOUT_ENABLED=false). Rotate credentials and enable explicitly when approved."
            );
        }

        try {
            BigDecimal orderAmount = BigDecimal.valueOf(amountPaise, 2);
            Map<String, Object> body = Map.of(
                    "order_id", orderId,
                    "order_amount", orderAmount,
                    "order_currency", "INR",
                    "customer_details", Map.of(
                            "customer_id", organisationId.toString(),
                            "customer_phone", "9999999999"
                    ),
                    "order_meta", Map.of(
                            "return_url", returnUrlBase + "?order_id={order_id}"
                    )
            );
            String json = objectMapper.writeValueAsString(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(getOrdersEndpoint()))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json")
                    .header("x-api-version", apiVersion)
                    .header("x-client-id", appId)
                    .header("x-client-secret", secretKey)
                    .header("x-idempotency-key", idempotencyKey != null ? idempotencyKey : orderId)
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                Map<String, Object> parsed = objectMapper.readValue(response.body(), new TypeReference<>() {});
                String resolvedOrderId = String.valueOf(parsed.getOrDefault("order_id", orderId));
                String sessionId = parsed.get("payment_session_id") != null
                        ? String.valueOf(parsed.get("payment_session_id"))
                        : null;
                return new GatewayOrderResult(
                        true,
                        "CREATED",
                        gatewayName(),
                        resolvedOrderId,
                        sessionId,
                        environmentMode(),
                        "Cashfree order created."
                );
            }
            return new GatewayOrderResult(
                    true,
                    "GATEWAY_ERROR_" + response.statusCode(),
                    gatewayName(),
                    orderId,
                    null,
                    environmentMode(),
                    "Cashfree order creation failed with HTTP " + response.statusCode()
            );
        } catch (Exception ex) {
            return new GatewayOrderResult(
                    true,
                    "GATEWAY_ERROR",
                    gatewayName(),
                    orderId,
                    null,
                    environmentMode(),
                    "Cashfree API communication error."
            );
        }
    }

    @Override
    public GatewayOrderStatusResult fetchOrderStatus(String gatewayOrderId) {
        if (!isConfigured() || gatewayOrderId == null || gatewayOrderId.isBlank()) {
            return new GatewayOrderStatusResult(false, gatewayOrderId, "UNCONFIGURED", null, null, null, "Gateway not configured.");
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(getOrdersEndpoint() + "/" + gatewayOrderId.trim()))
                    .timeout(Duration.ofSeconds(15))
                    .header("x-api-version", apiVersion)
                    .header("x-client-id", appId)
                    .header("x-client-secret", secretKey)
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                Map<String, Object> parsed = objectMapper.readValue(response.body(), new TypeReference<>() {});
                String status = String.valueOf(parsed.getOrDefault("order_status", "UNKNOWN"));
                BigDecimal amount = parsed.get("order_amount") != null
                        ? new BigDecimal(String.valueOf(parsed.get("order_amount")))
                        : null;
                String currency = parsed.get("order_currency") != null
                        ? String.valueOf(parsed.get("order_currency"))
                        : null;
                return new GatewayOrderStatusResult(true, gatewayOrderId, status, amount, currency, null, "Order fetched from Cashfree.");
            }
            return new GatewayOrderStatusResult(false, gatewayOrderId, "HTTP_" + response.statusCode(), null, null, null, "Cashfree order lookup failed.");
        } catch (Exception ex) {
            return new GatewayOrderStatusResult(false, gatewayOrderId, "ERROR", null, null, null, "Cashfree order lookup error.");
        }
    }

    @Override
    public GatewayRefundResult initiateRefund(String gatewayOrderId, String refundId, long refundAmountPaise, String refundNote) {
        if (!isConfigured() || gatewayOrderId == null || gatewayOrderId.isBlank()) {
            return new GatewayRefundResult(false, "BLOCKED_GATEWAY_UNCONFIGURED", null, "Gateway not configured.");
        }
        if ("PRODUCTION".equals(environment) && !liveCheckoutEnabled) {
            return new GatewayRefundResult(false, "BLOCKED_LIVE_CHECKOUT_DISABLED", null, "Production live refunds are disabled by safety gate.");
        }
        try {
            Map<String, Object> body = Map.of(
                    "refund_amount", BigDecimal.valueOf(refundAmountPaise, 2),
                    "refund_id", refundId,
                    "refund_note", refundNote != null ? refundNote : "Trackora administrative refund"
            );
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(getOrdersEndpoint() + "/" + gatewayOrderId.trim() + "/refunds"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json")
                    .header("x-api-version", apiVersion)
                    .header("x-client-id", appId)
                    .header("x-client-secret", secretKey)
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                Map<String, Object> parsed = objectMapper.readValue(response.body(), new TypeReference<>() {});
                String cfRefundId = parsed.get("cf_refund_id") != null ? String.valueOf(parsed.get("cf_refund_id")) : refundId;
                String status = String.valueOf(parsed.getOrDefault("refund_status", "PENDING"));
                return new GatewayRefundResult(true, status, cfRefundId, "Cashfree refund initiated.");
            }
            return new GatewayRefundResult(false, "HTTP_" + response.statusCode(), null, "Cashfree refund initiation failed.");
        } catch (Exception ex) {
            return new GatewayRefundResult(false, "ERROR", null, "Cashfree refund communication error.");
        }
    }

    @Override
    public boolean verifyWebhookSignature(String timestamp, String rawBody, String signature) {
        if (!isConfigured() || timestamp == null || timestamp.isBlank() || rawBody == null || signature == null) {
            return false;
        }
        try {
            long tsMillis = Long.parseLong(timestamp.trim());
            long tsSeconds = tsMillis > 1_000_000_000_000L ? tsMillis / 1000L : tsMillis;
            long nowSeconds = Instant.now().getEpochSecond();
            if (Math.abs(nowSeconds - tsSeconds) > WEBHOOK_REPLAY_WINDOW_SECONDS) {
                return false;
            }
            String signedPayload = timestamp.trim() + rawBody;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(signedPayload.getBytes(StandardCharsets.UTF_8));
            String expectedBase64 = Base64.getEncoder().encodeToString(digest);
            return MessageDigest.isEqual(
                    expectedBase64.getBytes(StandardCharsets.UTF_8),
                    signature.trim().getBytes(StandardCharsets.UTF_8)
            );
        } catch (Exception ex) {
            return false;
        }
    }
}
