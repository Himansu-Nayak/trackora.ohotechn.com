# TRACKORA — PHASE 20 WEBHOOK SECURITY

- **Endpoint:** `POST /api/v1/billing/webhooks/cashfree` (`PaymentWebhookController.handleCashfreeWebhook`)
- **Cryptographic Verification (`CashfreePaymentGatewayAdapter.verifyWebhookSignature`):**
  - Enforces 300-second replay window on `x-webhook-timestamp`.
  - Computes Base64 `HmacSHA256` over `timestamp.trim() + rawBody` (unparsed raw body) using `MessageDigest.isEqual` constant-time comparison against `x-webhook-signature`.
- **Idempotency Hardening (Phase 20):**
  - `eventId` now includes `order_id` (`event_time:type:order_id`) so concurrent webhooks for different orders in the same second never collide, while duplicate deliveries for the same event return `DUPLICATE_IGNORED`.
- **Test Coverage:** `PaymentWebhookControllerTest` (`2/2`) and `CashfreePaymentGatewayAdapterTest` (`5/5`).
