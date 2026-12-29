package com.ohotech.trackora.trackora_api.billing.controller;

import com.ohotech.trackora.trackora_api.billing.entity.PaymentWebhookEvent;
import com.ohotech.trackora.trackora_api.billing.repository.PaymentWebhookEventRepository;
import com.ohotech.trackora.trackora_api.billing.service.BillingService;
import com.ohotech.trackora.trackora_api.billing.service.PaymentGatewayAdapter;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.store.service.SoftwareStoreOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/billing/webhooks")
public class PaymentWebhookController {

    private final PaymentWebhookEventRepository webhookRepository;
    private final ObjectMapper objectMapper;
    private final String webhookSecret;
    private final PaymentGatewayAdapter gatewayAdapter;
    private final BillingService billingService;
    private SoftwareStoreOrderService softwareStoreOrderService;

    @Autowired(required = false)
    public void setSoftwareStoreOrderService(SoftwareStoreOrderService softwareStoreOrderService) {
        this.softwareStoreOrderService = softwareStoreOrderService;
    }

    public PaymentWebhookController(
            PaymentWebhookEventRepository webhookRepository,
            ObjectMapper objectMapper,
            @Value("${trackora.billing.webhook-secret:}") String webhookSecret
    ) {
        this(webhookRepository, objectMapper, webhookSecret, null, null);
    }

    @Autowired
    public PaymentWebhookController(
            PaymentWebhookEventRepository webhookRepository,
            ObjectMapper objectMapper,
            @Value("${trackora.billing.webhook-secret:}") String webhookSecret,
            PaymentGatewayAdapter gatewayAdapter,
            BillingService billingService
    ) {
        this.webhookRepository = webhookRepository;
        this.objectMapper = objectMapper;
        this.webhookSecret = webhookSecret;
        this.gatewayAdapter = gatewayAdapter;
        this.billingService = billingService;
    }

    @PostMapping("/payment")
    public ResponseEntity<Map<String, Object>> handlePaymentWebhook(
            @RequestHeader(value = "X-Trackora-Signature", required = false) String signature,
            @RequestBody String rawPayload
    ) {
        if (webhookSecret == null || webhookSecret.isBlank()) {
            throw new UnauthorizedException("Payment gateway webhook secret is not configured.");
        }
        if (signature == null || !verifyHmacSha256(rawPayload, signature.trim(), webhookSecret)) {
            throw new UnauthorizedException("Invalid payment webhook signature.");
        }

        Map<String, Object> payload = objectMapper.readValue(rawPayload, new TypeReference<>() {});
        String eventId = String.valueOf(payload.getOrDefault("eventId", ""));
        if (eventId.isBlank()) {
            throw new IllegalArgumentException("Missing eventId in webhook payload.");
        }

        if (webhookRepository.existsByEventId(eventId)) {
            return ResponseEntity.ok(Map.of("status", "DUPLICATE_IGNORED", "eventId", eventId));
        }

        String gateway = String.valueOf(payload.getOrDefault("gateway", "UNSPECIFIED"));
        String invoiceNumber = payload.get("invoiceNumber") != null ? String.valueOf(payload.get("invoiceNumber")) : null;
        String eventStatus = String.valueOf(payload.getOrDefault("status", "RECEIVED"));

        webhookRepository.save(new PaymentWebhookEvent(gateway, eventId, invoiceNumber, eventStatus, true));
        return ResponseEntity.ok(Map.of("status", "RECORDED", "eventId", eventId));
    }

    @PostMapping("/cashfree")
    public ResponseEntity<Map<String, Object>> handleCashfreeWebhook(
            @RequestHeader(value = "x-webhook-timestamp", required = false) String timestamp,
            @RequestHeader(value = "x-webhook-signature", required = false) String signature,
            @RequestBody String rawPayload
    ) {
        if (gatewayAdapter == null || !gatewayAdapter.isConfigured()) {
            throw new UnauthorizedException("Cashfree webhook verification is not configured.");
        }
        if (!gatewayAdapter.verifyWebhookSignature(timestamp, rawPayload, signature)) {
            throw new UnauthorizedException("Invalid or replayed Cashfree webhook signature.");
        }

        Map<String, Object> payload = objectMapper.readValue(rawPayload, new TypeReference<>() {});
        String orderIdSuffix = "";
        if (payload.get("data") instanceof Map<?, ?> dataMap
                && dataMap.get("order") instanceof Map<?, ?> orderMap
                && orderMap.get("order_id") != null) {
            orderIdSuffix = ":" + String.valueOf(orderMap.get("order_id")).trim();
        }
        String eventId = String.valueOf(payload.getOrDefault("event_time", timestamp)) + ":"
                + String.valueOf(payload.getOrDefault("type", "CASHFREE_EVENT")) + orderIdSuffix;
        if (webhookRepository.existsByEventId(eventId)) {
            return ResponseEntity.ok(Map.of("status", "DUPLICATE_IGNORED", "eventId", eventId));
        }

        String eventType = String.valueOf(payload.getOrDefault("type", "PAYMENT_EVENT"));
        webhookRepository.save(new PaymentWebhookEvent("CASHFREE", eventId, null, eventType, true));

        if (softwareStoreOrderService != null
                && payload.get("data") instanceof Map<?, ?> dataMap
                && dataMap.get("order") instanceof Map<?, ?> orderMap
                && orderMap.get("order_id") != null
                && String.valueOf(orderMap.get("order_id")).trim().startsWith("sto_")) {
            Map<String, Object> result = softwareStoreOrderService.processCashfreeWebhook(payload);
            return ResponseEntity.ok(Map.of(
                    "status", result.getOrDefault("status", "RECORDED"),
                    "eventId", eventId,
                    "orderId", result.getOrDefault("orderId", "")
            ));
        }

        if (billingService != null) {
            Map<String, Object> result = billingService.processCashfreeWebhook(payload);
            return ResponseEntity.ok(Map.of(
                    "status", result.getOrDefault("status", "RECORDED"),
                    "eventId", eventId,
                    "orderId", result.getOrDefault("orderId", "")
            ));
        }
        return ResponseEntity.ok(Map.of("status", "RECORDED", "eventId", eventId));
    }

    public static boolean verifyHmacSha256(String payload, String signatureHex, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String expectedHex = HexFormat.of().formatHex(digest);
            return MessageDigest.isEqual(
                    expectedHex.getBytes(StandardCharsets.UTF_8),
                    signatureHex.toLowerCase().getBytes(StandardCharsets.UTF_8)
            );
        } catch (Exception ex) {
            return false;
        }
    }
}
