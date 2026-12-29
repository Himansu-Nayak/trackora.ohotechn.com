# TRACKORA — PHASE 15.1 INVOICE & TAX REPORT

**Status:** `PASS`

- **Minor Units:** `subtotal_paise`, `gst_paise`, `total_paise`, `cgst_paise`, `sgst_paise`, `igst_paise` computed via integer arithmetic in `BillingService.calculateGst`.
- **GST Treatment:** Configurable `gst_rate_pct` from `subscription_plans`; `CGST_SGST` for intra-state Odisha, `IGST` otherwise.
- **GSTIN Validation:** Validates 15-character Indian GSTIN format (`^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$`) when supplied.
- **Immutability:** Plan code, plan name, tax type, and amounts are snapshotted onto `invoices` at order creation.
