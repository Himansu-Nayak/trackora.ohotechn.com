# TRACKORA — PHASE 21.1 CONCURRENCY REPORT
- **Status:** `PARTIAL` (Atomic SQL upsert + `PESSIMISTIC_WRITE` implemented and unit-verified; 20-thread live PostgreSQL concurrency test `TrackoraPostgresIntegrationTest.shouldAllocateUniqueSequentialDocumentNumbersUnder20ConcurrentThreads` added and ready, `BLOCKED` in this shell because `DB_PASSWORD` is unset).
- **Strategy (`DocumentSequenceRepository`):**
  1. `ensureSequenceRowExists(docType, fy)` runs `INSERT INTO document_sequences ... ON CONFLICT (doc_type, financial_year) DO NOTHING`.
  2. `findForUpdate(docType, fy)` acquires `@Lock(LockModeType.PESSIMISTIC_WRITE)` inside `@Transactional`.
  3. Increments `last_seq` and saves within the transaction.
