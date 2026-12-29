# TRACKORA — PHASE 20 PAYMENT RECONCILIATION

- **Status:** `PARTIAL` (Service, admin endpoints, UI & unit tests `PASS`; live Cashfree Sandbox reconciliation `BLOCKED` pending `CASHFREE_APP_ID` / `CASHFREE_SECRET_KEY`).
- **Service & Endpoints:** `PaymentReconciliationService`, `POST /api/v1/admin/billing/reconcile`, `POST /api/v1/admin/billing/payments/{paymentId}/reconcile`.
- **Verified Behaviours (`PaymentReconciliationServiceTest`, `2/2` passed):**
  - `PAID` order with `INR` and matching amount -> verified & activated once.
  - `AMOUNT_MISMATCH` (`DISCREPANCY_AMOUNT`) and `CURRENCY_MISMATCH` (`DISCREPANCY_CURRENCY`) -> audited without activating subscription.
  - `EXPIRED` -> `EXPIRED`, `TERMINATED` -> `CANCELLED`.
  - Final states (`VERIFIED`, `REFUNDED`) -> `ALREADY_FINAL` (never overwritten or re-activated).
