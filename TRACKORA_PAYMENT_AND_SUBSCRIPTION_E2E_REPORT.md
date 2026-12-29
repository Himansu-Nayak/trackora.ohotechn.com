# TRACKORA — PAYMENT AND SUBSCRIPTION E2E REPORT

**Date:** 2026-12-30  
**Gateway:** Cashfree Payment Gateway (`2025-01-01`)

## 1. Verified Logic
- **Unit & Integration Tests:** `BillingServiceTest` (`11/11`), `CashfreePaymentGatewayAdapterTest` (`5/5`), `PaymentWebhookControllerTest` (`2/2`), `TrackoraPostgresIntegrationTest` (`6/6`), and `SoftwareStoreServiceTest` (`20/20`) all passed (`147/147` total backend suite).
- **Commercial Rules Preserved:** 10-day free trial upon organisation approval, 3-day read-only grace period, calendar-accurate subscription expiry, `₹2,000 + GST` (1-year) and `₹10,000 + GST` (5+1 years) plans.

## 2. External Blockers
- **Cashfree Sandbox:** `.env` currently holds a production secret key (`cfsk_ma_prod_*`) while `CASHFREE_LIVE_CHECKOUT_ENABLED=false`. Live Cashfree sandbox checkout requires `CASHFREE_ENV=SANDBOX` with `cfsk_ma_test_*` sandbox credentials.
- **Resend Live Email:** `EmailDeliveryService` live `POST /emails` from `onboarding@resend.dev` returned `HTTP 403` for external test recipients; requires verifying `ohotechn.com` in Resend.
