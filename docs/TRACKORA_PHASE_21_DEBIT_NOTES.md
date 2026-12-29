# TRACKORA — PHASE 21 DEBIT NOTES
- **Implementation:** `FinancialNote` (`DEBIT_NOTE`), `FinancialOperationsService.issueDebitNote`, `AdminBillingController` (`POST /api/v1/admin/billing/invoices/{invoiceId}/debit-notes`), sequential `TRK-DN-...` numbering, and `AuditLogService` audit trail (`DEBIT_NOTE_ISSUED`).
