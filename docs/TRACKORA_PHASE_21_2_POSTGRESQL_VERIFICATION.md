# TRACKORA — PHASE 21.2 POSTGRESQL VERIFICATION
- **Status:** `BLOCKED` (`DB_PASSWORD` remains unset in the current shell; `trackora_app` role authentication failed).
- **Skipped Tests (`.\mvnw.cmd test`, `task-3076`):** `TrackoraApiApplicationTests` (`1` skipped) and `TrackoraPostgresIntegrationTest` (`5` skipped, including `shouldAllocateUniqueSequentialDocumentNumbersUnder20ConcurrentThreads`).
- **Migrations Ready:** `V1`–`V13` forward-only SQL migrations present in `src/main/resources/db/migration`.
