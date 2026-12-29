# TRACKORA — COGNISOFTOHO CASHFREE BASELINE AUDIT

**Date:** 2026-12-29  
**Legal Entity:** COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED  
**Domain:** `https://trackora.ohotechn.com`  
**Branch:** `feature/saas-foundation`

---

## 1. Existing Implementation Status

| Component | Current State | Gap for Cognisoftoho Production Integration |
|---|---|---|
| `CashfreePaymentGatewayAdapter` | Supports `createOrder` (`2023-08-01`) & `verifyWebhookSignature` | Missing key-prefix vs environment mismatch guard (`cfsk_ma_prod_` vs `cfsk_ma_test_`), `fetchOrderStatus`, `fetchOrderPayments`, `initiateRefund`, and `2025-01-01` default |
| `BillingService` | Creates `Invoice` + `OrganisationSubscription`; calls `createOrder` | Does not persist `PaymentRecord(CREATED)` with `gatewayOrderId` at order creation; does not process Cashfree webhook payload end-to-end with server-side `GET /pg/orders/{id}` verification |
| `PaymentWebhookController` | Verifies Cashfree HMAC signature and saves `PaymentWebhookEvent` | Does not delegate verified webhook to `BillingService` for server-side order verification and subscription activation |
| `BillingController` | Exposes `/plans`, `/entitlement`, `/subscriptions`, `/invoices`, `/payments` | Missing `GET /orders/{orderId}/status` authoritative poll endpoint and legal entity metadata on invoice responses |
| `/dashboard/billing` | Creates order & invoice, prints receipt | Missing official Cashfree JS v3 SDK checkout launch (`payment_session_id`), pending/success/failed/cancelled states, and retry UI |
| Environment Variables | `CASHFREE_APP_ID=False`, `CASHFREE_SECRET_KEY=False` | Supplied screenshot contains **Production** credentials (`cfsk_ma_prod_...`); Sandbox credentials (`cfsk_ma_test_...`) are not set locally |
