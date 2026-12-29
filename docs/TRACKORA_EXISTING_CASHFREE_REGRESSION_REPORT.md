# TRACKORA — EXISTING CASHFREE REGRESSION REPORT

**Status:** `PASS` (Offline & Mocked Suites; Live DB/Cashfree `SKIPPED`/`BLOCKED`)

## Exact Test Results

- **Backend (`.\mvnw.cmd test -o`):** `Tests run: 92, Failures: 0, Errors: 0, Skipped: 2` (`BUILD SUCCESS`)
  - Skipped: `TrackoraApiApplicationTests`, `TrackoraPostgresIntegrationTest` (`DB_PASSWORD` unset).
  - Includes `CashfreePaymentGatewayAdapterTest` (`5/5` passed, verifying `BLOCKED_LIVE_CHECKOUT_DISABLED` safety gate), `BillingServiceTest` (`5/5` passed), `PaymentWebhookControllerTest` (`2/2` passed), `SubscriptionDateCalculatorTest` (`4/4` passed), `SubscriptionEntitlementServiceTest` (`3/3` passed), `TrialServiceTest` (`4/4` passed).
- **Frontend (`npx tsc --noEmit`, `npm run lint`, `npm run build`):** `0` TypeScript errors, `0` ESLint errors, `47/47` static routes built.
- **Playwright (`npx playwright test --reporter=list`):** `5 passed (16.3s), 0 failed, 1 skipped` (`e2e/backend-journey.spec.ts` skipped without `E2E_LIVE_BACKEND=1`).
- **Secret Scan (`.\scripts\scan_secrets.ps1`):** `SECRET SCAN PASSED: 0 secrets detected.`
- **Frontend Bundle Scan (`frontend\.next\static`):** `0` Cashfree secret hits.
