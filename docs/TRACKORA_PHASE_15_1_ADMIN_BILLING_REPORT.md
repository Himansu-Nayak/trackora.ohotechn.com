# TRACKORA — PHASE 15.1 ADMIN BILLING REPORT

**Status:** `PASS`

- **Role Guard:** All `/api/v1/admin/billing/*` endpoints require `PLATFORM_SUPER_ADMIN`.
- **Endpoints:** `GET /subscriptions`, `GET /payments`, `GET /trials`, `GET /revenue`, `POST /trials/{id}/extend`, `POST /subscriptions/{id}/suspend`, `POST /payments/{id}/refund`.
- **Metrics:** Derived from persisted `payment_records` (`VERIFIED` vs `FAILED` vs `refunded_paise`) and `organisation_subscriptions` counts.
- **Frontend UI:** `/admin/revenue`, `/admin/subscriptions` (with status & org ID filters), `/admin/trials`, `/admin/payments`.
