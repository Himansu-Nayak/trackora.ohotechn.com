# TRACKORA — PHASE 21.1 BASELINE
- **Branch:** `feature/saas-foundation`
- **Previous Baseline:** Phase 21 (`113` backend tests, `5` skipped, `47/47` Next.js routes, `5` Playwright passed / `2` skipped, `0` secrets).
- **Identified Defects Addressed in Phase 21.1:**
  1. `TRK-INV-2026-27-00001` (21 chars) exceeded the 16-character GST document number limit.
  2. `DocumentSequence` initial row creation lacked atomic `INSERT ... ON CONFLICT DO NOTHING` protection before `PESSIMISTIC_WRITE`.
  3. `Invoice` lacked `document_nature` (`PROVISIONAL_COMMERCIAL` vs `TAX_INVOICE`).
  4. `FinancialNote` lacked persisted `original_invoice_number` and `original_invoice_issued_at` snapshots.
  5. No downloadable A4 PDF endpoints existed for invoices and credit/debit notes.
