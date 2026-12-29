# TRACKORA — COGNISOFTOHO CASHFREE API COMPATIBILITY

**Status:** `PASS`

## Verified Cashfree PG API Contract (`https://www.cashfree.com/docs/`)

- **Base URLs:**
  - Sandbox: `https://sandbox.cashfree.com/pg`
  - Production: `https://api.cashfree.com/pg`
- **Supported `x-api-version`:** `2025-01-01` (default, configurable via `CASHFREE_API_VERSION`; `2023-08-01` also supported).
- **Mandatory Auth Headers:** `x-client-id`, `x-client-secret`, `x-api-version`, `Content-Type: application/json`.
- **Endpoints Used:**
  1. `POST /pg/orders` (Create Order — returns `cf_order_id`, `order_id`, `payment_session_id`, `order_status`)
  2. `GET /pg/orders/{order_id}` (Get Order — authoritative server-side verification of `order_status`, `order_amount`, `order_currency`)
  3. `GET /pg/orders/{order_id}/payments` (Get Payments for an Order — `cf_payment_id`, `payment_status`, `payment_amount`)
  4. `POST /pg/orders/{order_id}/refunds` (Initiate Refund)
- **Webhooks:** `x-webhook-timestamp` + `x-webhook-signature` = `Base64(HMAC-SHA256(timestamp + rawBody, secretKey))` over exact raw request bytes.
- **Web Checkout SDK:** `https://sdk.cashfree.com/js/v3/cashfree.js` (`Cashfree({ mode: "sandbox" | "production" }).checkout({ paymentSessionId, redirectTarget: "_self" | "_modal" })`).
