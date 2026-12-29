# TRACKORA — PHASE 21.1 GST COMPLIANCE AUDIT
- **Status:** `PARTIAL` (Document nature separation, original invoice snapshots, and exact paise calculations `PASS`; owner/CA confirmation of supplier GSTIN, SAC code, and Chart of Accounts remains `BLOCKED`).
- **Distinction Enforced (`Invoice.applySupplierSnapshot`):**
  - `TAX_INVOICE`: only when both `supplierGstin` and `sacCode` are configured.
  - `PROVISIONAL_COMMERCIAL`: default whenever `supplierGstin` or `sacCode` is unconfirmed.
- **Notes (`FinancialNote`):** Snapshots `original_invoice_number` and `original_invoice_issued_at` (`V13`), rejects `CANCELLED`/`VOID` invoices, and caps cumulative credit notes at `invoice.subtotalPaise`.
