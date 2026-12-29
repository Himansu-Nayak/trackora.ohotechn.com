# TRACKORA — COGNISOFTOHO CASHFREE WEBHOOK SECURITY

**Status:** `PASS`

- Endpoint: `POST /api/v1/billing/webhooks/cashfree`
- **Raw Body Verification:** Reads `@RequestBody String rawPayload` directly before JSON deserialization.
- **Signature & Replay:** Validates `x-webhook-timestamp` within a 300-second replay window and compares `Base64(HMAC-SHA256(timestamp + rawPayload, secretKey))` against `x-webhook-signature` using `MessageDigest.isEqual`.
- **Idempotency:** `PaymentWebhookEventRepository.existsByEventId(eventId)` prevents duplicate event processing.
- **Tests:** `CashfreePaymentGatewayAdapterTest` & `PaymentWebhookControllerTest`.
