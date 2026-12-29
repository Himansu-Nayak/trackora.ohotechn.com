# TRACKORA — PHASE 21.1 POSTGRESQL REPORT
- **Status:** `BLOCKED` (`DB_PASSWORD` remains `UNSET` in the current shell; `trackora_app` role authentication failed).
- **Forward-Only Migration Added:** Flyway `V13` (`document_nature` and `financial_notes` original invoice snapshots).
- **Skipped DB Tests:** `TrackoraApiApplicationTests` (`1` skipped) and `TrackoraPostgresIntegrationTest` (`5` skipped, including `shouldAllocateUniqueSequentialDocumentNumbersUnder20ConcurrentThreads`).
