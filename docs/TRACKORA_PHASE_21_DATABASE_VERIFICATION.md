# TRACKORA — PHASE 21 DATABASE VERIFICATION
- **Forward-Only Migration Added:** `backend/trackora-api/src/main/resources/db/migration/V12__phase21_financial_ops.sql` (`invoices` supplier snapshot columns, `document_sequences` table, `financial_notes` table + indexes).
- **Live PostgreSQL Status:** `BLOCKED` (`DB_PASSWORD` unset in environment; `TrackoraApiApplicationTests` [1] and `TrackoraPostgresIntegrationTest` [4] skipped; `trackora_app` role auth unresolved).
