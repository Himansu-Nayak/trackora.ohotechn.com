# TRACKORA — PHASE 20 PREVIOUS PHASE REMEDIATION

## Stage A Results
1. **Task A1 (`trackora_app` PostgreSQL role):** `BLOCKED` — `DB_PASSWORD` is unset in the shell and `trackora_app` authentication failed against `localhost:5432/trackora_phase13_test`. Owner must configure `trackora_app` password / grants locally; superuser is never used as proof of application-role readiness.
2. **Task A2 (Playwright Regression):** `frontend/e2e/trackora.spec.ts` passed (`5/5`); `frontend/e2e/backend-journey.spec.ts` (`2/2`) skipped because `E2E_LIVE_BACKEND` was unset (live Spring Boot + PostgreSQL require `DB_PASSWORD`).
3. **Task A3 (Email Infrastructure):** `EmailOutbox` persistence verified; live Resend/SMTP delivery remains `BLOCKED` (`RESEND_API_KEY` and `MAIL_HOST` unset).
4. **Task A4 (Subscription Regression):** `SubscriptionDateCalculatorTest`, `SubscriptionEntitlementServiceTest`, `TrialServiceTest`, `TrialAndExpirySchedulerTest`, and `BillingServiceTest` verified at unit level; live PostgreSQL integration (`TrackoraPostgresIntegrationTest`, `TrackoraApiApplicationTests`) skipped when `DB_PASSWORD` is unset.
