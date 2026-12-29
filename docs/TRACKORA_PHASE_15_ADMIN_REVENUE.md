# TRACKORA — PHASE 15 ADMIN REVENUE & MANAGEMENT

**Status:** `PASS` (Backend `AdminBillingControllerTest` 2/2 passed; Frontend pages built)

- **Backend (`AdminBillingController` `/api/v1/admin/billing/*`):**
  - `GET /subscriptions`, `GET /payments`, `GET /trials`, `GET /revenue`
  - `POST /trials/{organisationId}/extend`
  - `POST /subscriptions/{subscriptionId}/suspend`
  - `POST /payments/{paymentId}/refund`
  - Strictly guarded by `PLATFORM_SUPER_ADMIN`.
- **Frontend:** `/admin/revenue`, `/admin/subscriptions`, `/admin/trials`, `/admin/payments`.
