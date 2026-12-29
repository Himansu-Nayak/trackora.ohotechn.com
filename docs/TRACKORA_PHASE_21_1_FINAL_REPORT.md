# TRACKORA — PHASE 21.1 FINAL REPORT

**Project:** Trackora SaaS (`https://trackora.ohotechn.com`)  
**Company:** COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED  
**Branch:** `feature/saas-foundation`

## Summary of Phase 21.1 Deliverables
1. **GST Document Numbering (`<= 16` chars, `PASS`):** Updated `FinancialDocumentNumberService` to `INV/26-27/00001` (`15` chars), `CN/26-27/00001` (`14` chars), and `DN/26-27/00001` (`14` chars) in `Asia/Kolkata` with regex + length validation. Historical documents are preserved untouched.
2. **Concurrency-Safe Sequence Allocation (`PARTIAL`):** Added `DocumentSequenceRepository.ensureSequenceRowExists` (`INSERT ... ON CONFLICT (doc_type, financial_year) DO NOTHING`) before `PESSIMISTIC_WRITE` row lock, plus a 20-thread concurrency test in `TrackoraPostgresIntegrationTest` (`BLOCKED` in this shell because `DB_PASSWORD` remains unset).
3. **Document Nature & Note Snapshots (`V13`, `PASS`):** Added Flyway `V13` migration (`invoices.document_nature` = `PROVISIONAL_COMMERCIAL` vs `TAX_INVOICE`; `financial_notes.original_invoice_number` & `original_invoice_issued_at`), and rejected notes on `CANCELLED`/`VOID` invoices.
4. **A4 PDF Generation & Tenant/Admin Downloads (`PASS`):** Implemented `FinancialPdfService` (pure Java 21 A4 PDF 1.4, `FinancialPdfServiceTest` `2/2` passed), tenant-scoped `/api/v1/billing/invoices/{id}/pdf` and `/notes/{id}/pdf`, admin endpoints, and Download PDF buttons in `frontend/src/app/dashboard/billing/page.tsx`.
5. **Security & Regression:**
   - `.\mvnw.cmd test` (`task-3012`): `117` run, `0` failures, `0` errors, `6` skipped (`DB_PASSWORD` unset).
   - `npx tsc --noEmit`, `npm run lint`, `npm run build` (`task-3013`): `PASS` (`47/47` static routes).
   - `npx playwright test --reporter=list` (`task-3013`): `5 passed`, `2 skipped` (`E2E_LIVE_BACKEND` unset).
   - `.\scripts\scan_secrets.ps1`: `PASS` (`0` secrets detected).
6. **External Blockers (`BLOCKED`):** `DB_PASSWORD` / `trackora_app` PostgreSQL execution, `E2E_LIVE_BACKEND=1` Playwright journeys, Cashfree Sandbox credentials (`cfsk_ma_test_...`), owner confirmation of old production key revocation, `RESEND_API_KEY` / `MAIL_HOST`, and owner/CA tax & Chart of Accounts approvals.
