# TRACKORA — COGNISOFTOHO CASHFREE SUBSCRIPTION ACTIVATION

**Status:** `PASS`

- Activated via `BillingService.processCashfreeWebhook` or `getOrderStatusForOrganisation` after authoritative server-side `PAID` confirmation.
- Uses `SubscriptionDateCalculator` (`+1` calendar year for `PLAN_1Y`, `+5 + 1 = 6` calendar years for `PLAN_5Y_1Y_FREE`, UTC), stacking onto active trials or active paid subscriptions, and setting `graceEndsAt = expiresAt + 3 calendar days`.
- Writes `SubscriptionAuditLog` and dispatches `PAYMENT_CONFIRMED` (customer) and `ADMIN_PAYMENT_RECEIVED` (`PLATFORM_SUPER_ADMIN`).
