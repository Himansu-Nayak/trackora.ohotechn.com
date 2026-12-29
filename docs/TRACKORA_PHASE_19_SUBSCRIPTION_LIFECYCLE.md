# TRACKORA — PHASE 19 SUBSCRIPTION LIFECYCLE

**Status:** `PASS`

- Validated states (`SubscriptionStateTransitionValidator`): `TRIAL`, `PENDING_PAYMENT`, `ACTIVE`, `PAST_DUE`, `EXPIRED`, `SUSPENDED`, `CANCELLED`, `REFUNDED`.
- Calendar-year arithmetic (`SubscriptionDateCalculator`) + trial-to-paid and early-renewal stacking (`BillingService.resolveStackedStartTime`) + immutable `subscription_audit_logs`.
