# TRACKORA — PHASE 21 REVENUE REPORTING
- **Implementation:** `FinancialOperationsService.getFinancialSummary(financialYear)` and `GET /api/v1/admin/billing/financial-summary`.
- **Separated Metrics:** `invoicedPaise`, `taxablePaise`, `cgstPaise`, `sgstPaise`, `igstPaise`, `totalTaxPaise`, `collectedPaise`, `pendingPaise`, `failedPaise`, `refundedPaise`, `netCollectionsPaise`, `creditNotesPaise`, `debitNotesPaise`, `invoiceCount`, `creditNoteCount`, `debitNoteCount`.
- **Policy:** Cash collections are never mislabeled as recognized accounting revenue.
- **Test:** `FinancialOperationsServiceTest.shouldSeparateInvoicedCollectedRefundedAndGstInFinancialSummary` passed.
