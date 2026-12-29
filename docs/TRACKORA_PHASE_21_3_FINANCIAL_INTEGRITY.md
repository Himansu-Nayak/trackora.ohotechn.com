# TRACKORA — PHASE 21.3 FINANCIAL INTEGRITY
- **Status:** `PASS` (`FinancialOperationsServiceTest` `4/4`, `BillingServiceTest` `11/11`, `PaymentReconciliationServiceTest` `2/2`, `TenantIsolationSecurityTest` `5/5` passed in `task-3108`).
- **Verified Rules:**
  - Credit notes cannot exceed `invoice.subtotalPaise` and cannot be issued against `CANCELLED`/`VOID` invoices.
  - Debit notes preserve `originalInvoiceNumber` and `originalInvoiceIssuedAt`.
  - Failed and pending payments are excluded from `collectedPaise` and `netCollectionsPaise`.
  - Refunds accumulate via `totalRefundedPaise`, are never added as positive collections, and are subtracted in `netCollectionsPaise`.
  - Cross-tenant invoice/note PDF downloads and unauthorized admin financial requests are rejected.
