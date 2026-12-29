# TRACKORA — PHASE 15.1 BASELINE AUDIT

**Date:** 2026-12-29  
**Branch:** `feature/saas-foundation`

---

## 1. Environment & External Credentials Check

| Variable | Status | Impact |
|---|---|---|
| `DB_PASSWORD` | `False` (Unset) | Live PostgreSQL 17 integration (`TrackoraPostgresIntegrationTest`) & `V1–V10` live execution `BLOCKED` |
| `CASHFREE_APP_ID` / `CASHFREE_SECRET_KEY` | `False` (Unset) | Live Cashfree sandbox API calls `BLOCKED`; adapter + contract fixture tests will be implemented and verified |
| `RESEND_API_KEY` | `False` (Unset) | Live email delivery `BLOCKED`; outbox persistence verified |

## 2. Phase 15 Gaps Identified for Remediation

1. **Fixed-Day Subscription Arithmetic:** `BillingService` used `startsAt.plus(durationDays, ChronoUnit.DAYS)` (`365` / `2190` days) instead of calendar years (`ZonedDateTime.plusYears(...)`), causing drift on leap years.
2. **Missing 3-Day Read-Only Grace Period:** `SubscriptionEntitlementService` transitioned directly from `TRIAL`/`ACTIVE` to `EXPIRED` without a 3-day `GRACE_READ_ONLY` window, and `GET` endpoints on paid modules did not enforce post-grace read restrictions.
3. **Remaining Write Controllers:** `OrganisationManagementController` (`createStaff` quota + entitlement), `LeadManagementController` (tenant-scoped writes), and `DirectoryController` (`maxUsers` / `maxDevices` quota) need central entitlement & quota checks.
4. **Cashfree Adapter:** `PaymentGatewayAdapter` currently only has `UnconfiguredPaymentGatewayAdapter`. Needs real `CashfreePaymentGatewayAdapter` implementing Cashfree PG API (`x-api-version: 2023-08-01`, `x-client-id`, `x-client-secret`) and Cashfree webhook signature verification (`x-webhook-timestamp` + `x-webhook-signature`).
5. **Playwright Port Collision:** `playwright.config.ts` used `reuseExistingServer: true` on port `3000`, colliding with a pre-existing server process and causing 2 failures (`homepage` timeout & `login` stale-chunk error).
