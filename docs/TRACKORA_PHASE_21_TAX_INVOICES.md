# TRACKORA — PHASE 21 TAX INVOICES
- **Implementation:** `FinancialDocumentNumberService` computes Indian Financial Year (`YYYY-YY` in `Asia/Kolkata`) and allocates concurrency-safe sequential numbers (`TRK-INV-YYYY-YY-00001`) via `DocumentSequenceRepository` (`PESSIMISTIC_WRITE`).
- **Tests:** `FinancialOperationsServiceTest.shouldResolveIndianFinancialYearAndAllocateSequentialNumbers` passed.
