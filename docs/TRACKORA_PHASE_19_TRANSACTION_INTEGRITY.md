# TRACKORA — PHASE 19 TRANSACTION INTEGRITY

## Transaction Boundaries Verified
1. **Billing & Checkout (`BillingService`):**
   - Payment creation, webhook idempotency (`PaymentWebhookEvent`), payment status transition, subscription activation, and invoice generation execute within transactional boundaries.
   - Duplicate webhook deliveries are safely deduplicated without double-activating subscriptions or issuing duplicate invoices.
2. **Trial Activation (`TrialService`):**
   - Trial activation requires both verified email and platform-admin approval; state transitions are atomic.
3. **Plan Configuration (`AdminBillingController`):**
   - `PATCH /api/v1/admin/billing/plans/{planId}` updates controlled `SubscriptionPlan` fields (`maxUsers`, `maxDevices`, `gstRatePct`, `trialDays`, `description`, `active`) and records an audit entry via `AuditLogService`.
4. **Expiry & Grace Scheduler (`TrialAndExpiryScheduler`):**
   - Uses an injectable `Clock` (default `Clock.systemUTC()`), sets `graceEndsAt` on expiry, sends `TRIAL_EXPIRED` / `SUBSCRIPTION_EXPIRED` grace-period alerts, and isolates email outbox failures so state persistence is not rolled back by transient mail errors.
