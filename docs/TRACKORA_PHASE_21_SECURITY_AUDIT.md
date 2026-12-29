# TRACKORA — PHASE 21 SECURITY AUDIT
- **Admin Endpoints:** `GET /api/v1/admin/billing/financial-summary`, `GET /api/v1/admin/billing/notes`, `POST /api/v1/admin/billing/invoices/{invoiceId}/credit-notes`, `POST /api/v1/admin/billing/invoices/{invoiceId}/debit-notes`, and `GET /api/v1/admin/billing/gst-register.csv` all enforce `PLATFORM_SUPER_ADMIN`.
- **Tenant Isolation:** `GET /api/v1/billing/notes` scopes strictly to `requireOrgId(principal)`.
- **Immutability & Safety:** Issued `Invoice` and `FinancialNote` records are never overwritten; `CASHFREE_LIVE_CHECKOUT_ENABLED=false`; `.\scripts\scan_secrets.ps1` passed (`0` secrets).
