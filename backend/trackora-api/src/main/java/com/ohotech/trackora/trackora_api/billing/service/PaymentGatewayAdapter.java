package com.ohotech.trackora.trackora_api.billing.service;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentGatewayAdapter {

    String gatewayName();

    String environmentMode();

    boolean isConfigured();

    GatewayOrderResult createOrder(UUID organisationId, UUID invoiceId, long amountPaise, String currency, String idempotencyKey);

    GatewayOrderStatusResult fetchOrderStatus(String gatewayOrderId);

    GatewayRefundResult initiateRefund(String gatewayOrderId, String refundId, long refundAmountPaise, String refundNote);

    boolean verifyWebhookSignature(String timestamp, String rawBody, String signature);

    record GatewayOrderResult(
            boolean configured,
            String status,
            String gatewayName,
            String gatewayOrderId,
            String paymentSessionId,
            String environmentMode,
            String message
    ) {
        public GatewayOrderResult(boolean configured, String status, String gatewayName, String gatewayOrderId, String message) {
            this(configured, status, gatewayName, gatewayOrderId, null, "sandbox", message);
        }

        public GatewayOrderResult(boolean configured, String status, String gatewayName, String gatewayOrderId, String paymentSessionId, String message) {
            this(configured, status, gatewayName, gatewayOrderId, paymentSessionId, "sandbox", message);
        }
    }

    record GatewayOrderStatusResult(
            boolean found,
            String orderId,
            String orderStatus,
            BigDecimal orderAmount,
            String orderCurrency,
            String cfPaymentId,
            String message
    ) {
    }

    record GatewayRefundResult(
            boolean success,
            String refundStatus,
            String cfRefundId,
            String message
    ) {
    }
}
