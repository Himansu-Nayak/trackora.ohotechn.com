# TRACKORA — PHASE 21 CREDIT NOTES
- **Implementation:** `FinancialNote` (`CREDIT_NOTE`), `FinancialOperationsService.issueCreditNote`, `AdminBillingController` (`POST /api/v1/admin/billing/invoices/{invoiceId}/credit-notes`), and `BillingController` (`GET /api/v1/billing/notes`).
- **Controls:** Uses original invoice's `gstRatePct` and `taxType` (`CGST_SGST`/`IGST`), snapshots supplier & recipient, allocates sequential `TRK-CN-...` number, and rejects cumulative credit notes exceeding `invoice.getSubtotalPaise()`.
- **Tests:** `FinancialOperationsServiceTest.shouldIssueCreditNoteWithinLimitAndPreventCumulativeOverCredit` passed.
