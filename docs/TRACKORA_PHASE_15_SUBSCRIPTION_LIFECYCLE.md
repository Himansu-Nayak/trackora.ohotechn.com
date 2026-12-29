# TRACKORA — PHASE 15 SUBSCRIPTION LIFECYCLE

**Status:** `PASS` (Unit-tested)

## Validated States (`V10` + `SubscriptionStateTransitionValidator`)

Supported states: `TRIAL`, `PENDING_PAYMENT`, `ACTIVE`, `PAST_DUE`, `EXPIRED`, `SUSPENDED`, `CANCELLED`, `REFUNDED`.

- **Trial-to-Paid:** `BillingService.resolveStackedStartTime(...)` starts a newly paid subscription at `trialEndsAt` when an active `TRIAL` is still running, preserving remaining trial days.
- **Early Renewal:** When an `ACTIVE` paid subscription exists, renewing extends from `expiresAt + durationDays` (`365` or `2,190` days).
- **Audit Trail:** All transitions are logged in `subscription_audit_logs` (`SubscriptionAuditLog`).
