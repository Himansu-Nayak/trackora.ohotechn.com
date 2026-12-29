# TRACKORA — PHASE 15 INVOICES & NOTIFICATIONS

**Status:** `PASS` (Code & unit-tested; Live SMTP `BLOCKED` pending `RESEND_API_KEY` / `MAIL_HOST`)

- **Immutable Invoice Snapshots (`V10`):** `invoices` stores `subtotal_paise`, `gst_paise`, `total_paise`, `cgst_paise`, `sgst_paise`, `igst_paise`, `tax_type` (`CGST_SGST` for intra-state Odisha, `IGST` otherwise), `plan_code_snapshot`, `plan_name_snapshot`, `billing_org_name`, `billing_gstin`, `billing_address`, and `place_of_supply`.
- **Notifications:** Verified payments trigger `PAYMENT_CONFIRMED` for the customer and `ADMIN_PAYMENT_RECEIVED` for all `PLATFORM_SUPER_ADMIN` users. `TrialAndExpiryScheduler` sends idempotent reminders via `billing_notifications_sent`.
