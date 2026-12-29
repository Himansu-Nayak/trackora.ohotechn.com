# TRACKORA — COGNISOFTOHO CASHFREE INVOICE VERIFICATION

**Status:** `PASS`

- Invoices snapshot `subtotal_paise`, `gst_paise`, `total_paise`, `cgst_paise`, `sgst_paise`, `igst_paise`, `tax_type`, `plan_code_snapshot`, `plan_name_snapshot`, `billing_gstin` (validated against 15-char Indian GSTIN regex), `billing_address`, and `place_of_supply`.
- Legal issuer details are served via `GET /api/v1/billing/legal-entity` (`COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED` + configured `BILLING_COMPANY_GSTIN` / `BILLING_COMPANY_ADDRESS`, never invented).
