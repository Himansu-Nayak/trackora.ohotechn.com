# TRACKORA — PHASE 15.1 NOTIFICATIONS & SCHEDULERS REPORT

**Status:** `PASS` (Code & outbox persistence verified; Live SMTP/Resend `BLOCKED` pending `RESEND_API_KEY`)

- **Idempotency:** `TrialAndExpiryScheduler` records `billing_notifications_sent` (`notification_key = subId:type:daysLeft`) to prevent duplicate reminders across repeated scheduler runs.
- **Events Covered:** Trial started (`TRIAL_STARTED`), trial extended (`TRIAL_EXTENDED`), trial/paid reminders (`7/3/1/0` and `30/15/7/1/0` days), expiry (`TRIAL_EXPIRED` / `SUBSCRIPTION_EXPIRED`), customer payment confirmation (`PAYMENT_CONFIRMED`), and admin payment alert (`ADMIN_PAYMENT_RECEIVED`).
