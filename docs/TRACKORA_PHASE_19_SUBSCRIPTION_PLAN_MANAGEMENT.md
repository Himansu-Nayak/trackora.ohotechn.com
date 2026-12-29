# TRACKORA — PHASE 19 SUBSCRIPTION PLAN MANAGEMENT

**Status:** `PASS`

- Preserved `TRIAL_10D`, `PLAN_1Y` (`₹2,000 + applicable GST`, 12 calendar months), and `PLAN_5Y_1Y_FREE` (`₹10,000 + applicable GST`, 5+1=6 calendar years).
- Added `AdminBillingController.listAllPlans` & `updatePlanLimits` (`PATCH /api/v1/admin/billing/plans/{planId}`) to configure `maxUsers`, `maxDevices`, `gstRatePct`, `trialDays`, and `active` with `AuditLogService` logging, without altering historical `invoices`.
