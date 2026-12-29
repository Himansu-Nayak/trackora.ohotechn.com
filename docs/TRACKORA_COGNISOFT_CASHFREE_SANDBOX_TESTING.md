# TRACKORA — COGNISOFTOHO CASHFREE SANDBOX TESTING REPORT

**Status:** `PARTIAL` (Unit/Mocked Contract Tests `PASS`; Live Cashfree Sandbox API calls `BLOCKED` because only Production keys were supplied in screenshot and Sandbox keys `cfsk_ma_test_...` are not set in env vars)

## Test Evidence

- **Backend (`.\mvnw.cmd test -o`):** `91` run, `0` failures, `0` errors, `2` skipped (`TrackoraApiApplicationTests`, `TrackoraPostgresIntegrationTest` — `DB_PASSWORD` unset).
  - `CashfreePaymentGatewayAdapterTest` (`4/4` passed): unconfigured fallback, `cfsk_ma_prod_` / `cfsk_ma_test_` mismatch rejection, INR currency guard, Base64 HMAC-SHA256 webhook signature & 300s replay rejection.
  - `BillingServiceTest` (`5/5` passed): exact minor-unit GST (`PLAN_1Y` / `PLAN_5Y_1Y_FREE`), duplicate payment rejection, unknown order / wrong currency / wrong amount rejection, server-side `fetchOrderStatus` verification & single-activation idempotency.
  - `PaymentWebhookControllerTest` (`2/2` passed).
- **Frontend (`tsc`, `eslint`, `next build`):** `0` errors, `47/47` static routes built.
- **Playwright (`npx playwright test --reporter=list`):** `5 passed (25.1s), 0 failed, 1 skipped` (`backend-journey.spec.ts`).
- **Secret Scan (`.\scripts\scan_secrets.ps1`):** `SECRET SCAN PASSED: 0 secrets detected.`
