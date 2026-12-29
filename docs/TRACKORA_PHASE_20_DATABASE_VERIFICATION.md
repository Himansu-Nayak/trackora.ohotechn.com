# TRACKORA — PHASE 20 DATABASE VERIFICATION

- **PostgreSQL 17 Service:** `postgresql-x64-17` Running on `localhost:5432`.
- **Flyway Migrations Present:** `V1` through `V11` (no new schema migration required in Phase 20; existing `payment_records`, `payment_webhook_events`, `invoices`, `organisation_subscriptions`, `subscription_plans`, and `subscription_audit_logs` columns and unique constraints support Phase 20).
- **Application Role (`trackora_app`) Status:** `BLOCKED` — `DB_PASSWORD` is unset in the shell and `trackora_app` login failed.
- **Live DB Integration Tests:** `TrackoraApiApplicationTests` (`1` skipped) and `TrackoraPostgresIntegrationTest` (`4` skipped) because `DB_PASSWORD` is unset.
