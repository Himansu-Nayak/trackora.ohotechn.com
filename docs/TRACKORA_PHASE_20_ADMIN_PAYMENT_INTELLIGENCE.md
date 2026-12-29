# TRACKORA — PHASE 20 ADMIN PAYMENT INTELLIGENCE

- **Backend (`AdminBillingController`):**
  - `GET /api/v1/admin/billing/payments`, `/subscriptions`, `/trials`, `/plans`, `/revenue`, `/audit-logs/{organisationId}`
  - `PATCH /api/v1/admin/billing/plans/{planId}`
  - `POST /api/v1/admin/billing/payments/{paymentId}/refund`
  - `POST /api/v1/admin/billing/reconcile` and `POST /api/v1/admin/billing/payments/{paymentId}/reconcile`
  - All endpoints enforce `PLATFORM_SUPER_ADMIN` role.
- **Frontend (`frontend/src/app/admin/payments/page.tsx` & `frontend/src/lib/api.ts`):**
  - Search by Invoice / Organisation / Cashfree reference and filter by state (`VERIFIED`, `CREATED`, `PENDING`, `FAILED`, `EXPIRED`, `REFUNDED`, `PARTIALLY_REFUNDED`).
  - Added **"Reconcile Pending"** batch button, per-row **"Reconcile"** button for `CREATED`/`PENDING` rows, and **"Refund"** button for `VERIFIED`/`PARTIALLY_REFUNDED` rows.
