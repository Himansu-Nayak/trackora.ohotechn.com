# TRACKORA — PHASE 15.1 CASHFREE INTEGRATION REPORT

**Status:** `PARTIAL` (Adapter & official contract/signature tests `PASS`; Live Cashfree Sandbox `BLOCKED` pending `CASHFREE_APP_ID` & `CASHFREE_SECRET_KEY`)

## Implemented Contract (`CashfreePaymentGatewayAdapter`)

- **Endpoints:** Sandbox `https://sandbox.cashfree.com/pg/orders`, Production `https://api.cashfree.com/pg/orders`.
- **Headers:** `x-api-version: 2023-08-01`, `x-client-id`, `x-client-secret`, `x-idempotency-key`, `Content-Type: application/json`.
- **Currency & Amount Validation:** Enforces `INR` and positive minor-unit paise (`amountPaise`).
- **Webhook Verification (`POST /api/v1/billing/webhooks/cashfree`):** Verifies `x-webhook-timestamp` (5-minute replay window) and `x-webhook-signature` (`Base64(HMAC-SHA256(timestamp + rawBody, secretKey))`) using constant-time comparison (`MessageDigest.isEqual`), with `payment_webhook_events` idempotency.
- **Security:** Server-side credentials only; unconfigured environment returns `BLOCKED_GATEWAY_UNCONFIGURED` and never fabricates payment verification.
- **Tests:** `CashfreePaymentGatewayAdapterTest` (3/3 contract & signature tests passed).
