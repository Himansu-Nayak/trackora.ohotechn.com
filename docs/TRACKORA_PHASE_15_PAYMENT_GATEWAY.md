# TRACKORA — PHASE 15 PAYMENT GATEWAY INTEGRATION

**Status:** `PARTIAL` (Abstraction & webhook HMAC verified; Live gateway `BLOCKED` pending merchant API keys)

- **Gateway Abstraction:** `PaymentGatewayAdapter` + `UnconfiguredPaymentGatewayAdapter`.
- **Unconfigured Behaviour:** When `trackora.payment.gateway.key-id` is empty, `createOrder(...)` returns `configured: false` and `status: "BLOCKED_GATEWAY_UNCONFIGURED"`, saving the order/invoice as `CREATED`/`ISSUED` without fabricating a `VERIFIED` payment.
- **Webhook Security:** `PaymentWebhookController` verifies `X-Trackora-Signature` HMAC-SHA256 and records `payment_webhook_events` idempotently (`PaymentWebhookControllerTest` 2/2 passed).
- **Idempotency:** `payment_records.idempotency_key` unique index prevents duplicate payment creation.
