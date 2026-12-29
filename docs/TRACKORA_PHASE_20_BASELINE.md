# TRACKORA — PHASE 20 BASELINE

- **Branch:** `feature/saas-foundation`
- **Local PostgreSQL Service:** `postgresql-x64-17` Running (`psql` 17 found).
- **Environment Presence Check:** `DB_PASSWORD`, `TEST_DB_USERNAME`, `CASHFREE_ENV`, `CASHFREE_APP_ID`, `CASHFREE_SECRET_KEY`, `CASHFREE_API_VERSION`, `CASHFREE_LIVE_CHECKOUT_ENABLED`, `RESEND_API_KEY`, `MAIL_HOST`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `E2E_LIVE_BACKEND` all `UNSET` in the current shell.
- **Stage B Cashfree Audit Findings:**
  1. `BillingService.recordPayment` allowed any tenant user to pass `paymentState = "VERIFIED"` and self-activate a subscription without gateway or admin verification (remediated).
  2. `PaymentWebhookController.handleCashfreeWebhook` derived `eventId` without `order_id` (remediated to include `order_id`).
  3. `AdminBillingController.refundPayment` only updated local state without calling `PaymentGatewayAdapter.initiateRefund` (remediated via `BillingService.initiateAdminRefund`).
  4. No admin reconciliation service/endpoints existed for `CREATED`/`PENDING` Cashfree orders (implemented `PaymentReconciliationService` + admin endpoints + UI).
