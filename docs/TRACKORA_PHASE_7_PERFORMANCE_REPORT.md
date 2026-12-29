# TRACKORA — Phase 7.13 Performance, Backup & Recovery Report

**Date:** 2026-12-28  
**Status:** **PARTIAL** (Static configuration reviewed; live load/backup restore **BLOCKED** pending `DB_PASSWORD`)

- HikariCP pool configured (`maximum-pool-size=10`, `minimum-idle=2`, `connection-timeout=30000`) with `spring.jpa.open-in-view=false`.
- Tenant-scoped indexes added across `V2`–`V6` on `organisation_id`, `email`, `status`, `created_at`, and `next_retry_at`.
- Live `pg_dump` backup/restore and query-latency benchmarking require `DB_PASSWORD` / `psql` access.
