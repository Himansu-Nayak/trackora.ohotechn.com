# TRACKORA — PHASE 20 SUBSCRIPTION ACTIVATION

- **Commercial Rules Preserved (`BillingService.activateSubscriptionForPaidInvoice`):**
  - `ANNUAL`: `₹2,000 + applicable GST`, 12 calendar months (`SubscriptionDateCalculator.addCalendarYears`).
  - `EXTENDED`: `₹10,000 + applicable GST`, 5 paid calendar years + 1 free calendar year = 6 calendar years total.
  - `TRIAL`: 10 calendar days after verified email + platform admin approval.
  - `GRACE`: 3 calendar days read-only (`SubscriptionDateCalculator.gracePeriodEnd(expiresAt)`).
  - Stacking: `resolveStackedStartTime` extends from the latest active/trial end timestamp when an organisation renews early.
  - Audit & Notifications: writes `SubscriptionAuditLog` and queues customer + `PLATFORM_SUPER_ADMIN` email notifications (isolated from transaction rollback on mail failure).
