package com.ohotech.trackora.trackora_api.billing.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UnconfiguredPaymentGatewayAdapter implements PaymentGatewayAdapter {

    private final String gatewayKeyId;
    private final String gatewayName;

    public UnconfiguredPaymentGatewayAdapter(
            @Value("${trackora.payment.gateway.key-id:}") String gatewayKeyId,
            @Value("${trackora.payment.gateway.provider:UNCONFIGURED}") String gatewayName
    ) {
        this.gatewayKeyId = gatewayKeyId != null ? gatewayKeyId.trim() : "";
        this.gatewayName = gatewayName != null && !gatewayName.isBlank() ? gatewayName.trim() : "UNCONFIGURED";
    }

    @Override
    public String gatewayName() {
        return isConfigured() ? gatewayName : "UNCONFIGURED";
    }

    @Override
    public String environmentMode() {
        return "sandbox";
    }

    @Override
    public boolean isConfigured() {
        return !gatewayKeyId.isBlank();
    }

    @Override
    public boolean verifyWebhookSignature(String timestamp, String rawBody, String signature) {
        return false;
    }

    @Override
    public GatewayOrderStatusResult fetchOrderStatus(String gatewayOrderId) {
        return new GatewayOrderStatusResult(false, gatewayOrderId, "UNCONFIGURED", null, null, null, "Gateway not configured.");
    }

    @Override
    public GatewayRefundResult initiateRefund(String gatewayOrderId, String refundId, long refundAmountPaise, String refundNote) {
        return new GatewayRefundResult(false, "BLOCKED_GATEWAY_UNCONFIGURED", null, "Gateway not configured.");
    }

    @Override
    public GatewayOrderResult createOrder(
            UUID organisationId,
            UUID invoiceId,
            long amountPaise,
            String currency,
            String idempotencyKey
    ) {
        if (!isConfigured()) {
            return new GatewayOrderResult(
                    false,
                    "BLOCKED_GATEWAY_UNCONFIGURED",
                    "UNCONFIGURED",
                    null,
                    null,
                    "sandbox",
                    "Live payment gateway credentials are not configured. Order saved as CREATED/PENDING for offline or webhook settlement."
            );
        }
        return new GatewayOrderResult(
                true,
                "CREATED",
                gatewayName,
                "ord_" + UUID.randomUUID().toString().replace("-", "").substring(0, 14),
                null,
                "sandbox",
                "Gateway order initialized."
        );
    }
}
