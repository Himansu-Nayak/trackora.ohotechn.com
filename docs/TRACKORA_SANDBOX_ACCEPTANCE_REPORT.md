# TRACKORA — SANDBOX ACCEPTANCE REPORT

**Date:** 2026-12-29  
**Branch:** `feature/saas-foundation`  
**Company:** COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED  
**Domain:** `https://trackora.ohotechn.com`

---

## 1. Acceptance Matrix

| Workflow / Requirement | Classification | Evidence & Notes |
|---|---|---|
| Trackora SaaS Live Backend Registration, Auth, RBAC & Tenant Isolation | `PASS` | `e2e/backend-journey.spec.ts` (`2/2` `PASS` with `E2E_LIVE_BACKEND=1`), `e2e/trackora.spec.ts` (`5/5` `PASS`), `TenantIsolationSecurityTest` (`5/5` `PASS`) |
| Credential Audit (`.env`, Windows User/Machine/Process env vars) | `PARTIAL` | Git-ignored root `.env` configured with `RESEND_API_KEY`, `MAIL_FROM`, `CASHFREE_ENV=PRODUCTION`, `CASHFREE_APP_ID`, `CASHFREE_SECRET_KEY` (`cfsk_ma_prod_*` production key), `CASHFREE_API_VERSION=2025-01-01`, `CASHFREE_LIVE_CHECKOUT_ENABLED=false`, and persistent 32-byte base64 `STORE_LICENSE_ENC_KEY` / `STORE_LICENSE_HMAC_KEY`; `application.properties` imports `.env` via `spring.config.import`; Cashfree sandbox (`cfsk_ma_test_*`) and `CLAMAV_COMMAND` remain `NOT CONFIGURED` |
| Software Store Unit & Integration Acceptance | `PASS` | `SoftwareStoreServiceTest` (`20/20` `PASS`) + `TrackoraPostgresIntegrationTest` (`6/6` `PASS`, `SoftwareOrderItem` FK, out-of-stock & revocation verified) + `TrackoraApiApplicationTests` (`1/1` `PASS`); total backend suite `147/147` (`0` skipped) |
| Cashfree Payment Adapter, Webhook Signature & Reconciliation Logic | `PASS` | `BillingServiceTest` (`11/11`), `CashfreePaymentGatewayAdapterTest` (`5/5`), `PaymentWebhookControllerTest` (`2/2`), `TrackoraPostgresIntegrationTest` (`6/6`) |
| Live Cashfree Sandbox Checkout & Webhook Delivery | `BLOCKED` | Supplied key is a production key (`cfsk_ma_prod_*`); sandbox credentials (`CASHFREE_ENV=SANDBOX` + `cfsk_ma_test_*`) are `NOT CONFIGURED`, and `CASHFREE_LIVE_CHECKOUT_ENABLED=false` blocks live payment requests |
| Live Transactional Email Delivery (Resend / SMTP) | `BLOCKED` | `RESEND_API_KEY` is configured in `.env`; `GET /domains` returned `HTTP 401` (send-only scope or unverified domain access) and `EmailDeliveryService` live `POST /emails` during `TrackoraPostgresIntegrationTest` returned `HTTP 403` (`onboarding@resend.dev` cannot send to unverified external recipients until sending domain is verified in Resend) |
| Real 1,150-Key Import & MSI Publication | `BLOCKED` | `Trackora 1150 License Keys.xlsx` lacks product/plan mapping columns & distribution authorization; all 4 MSI binaries (`106,937,316` bytes, identical SHA-256) are `NotSigned` |

## 2. External Requirements Needing Owner / Supplier Action

1. Supply persistent `STORE_LICENSE_ENC_KEY` and `STORE_LICENSE_HMAC_KEY` in secure local/VPS environment.
2. Provide Cashfree Sandbox credentials (`CASHFREE_ENV=SANDBOX`, `CASHFREE_APP_ID`, `CASHFREE_SECRET_KEY`) and `RESEND_API_KEY` / SMTP credentials to run live external sandbox checkout and email delivery.
3. Confirm product & subscription plan mapping for the `1,150` keys and provide Authenticode-signed MSI (`TRACKORA_Main_Installable.msi`) + vendor activation/distribution documentation.
4. Install `clamscan` (or configure `CLAMAV_COMMAND`) on the target host.
