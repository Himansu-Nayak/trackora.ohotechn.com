# TRACKORA — PHASE 21 TRANSACTION INTEGRITY
- **Sequential Document Numbering:** `DocumentSequenceRepository.findForUpdate` uses `@Lock(LockModeType.PESSIMISTIC_WRITE)` inside `@Transactional` to prevent concurrent duplicate `TRK-INV`, `TRK-CN`, and `TRK-DN` numbers.
- **Credit Note Limit:** `FinancialOperationsService.issueCreditNote` enforces cumulative credit notes `<= invoice.subtotalPaise`.
- **Refund Accumulation:** `BillingService.initiateAdminRefund` accumulates `totalRefundedPaise` and aborts on gateway failure.
