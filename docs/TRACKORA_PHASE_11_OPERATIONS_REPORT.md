# TRACKORA — Phase 11.0 Operational Readiness Report

**Status:** **PARTIAL**

- **Secrets:** `0` hardcoded `re_...` API keys or DB passwords in `backend/trackora-api/src/` or `frontend/src/`.
- **Health & Pooling:** Actuator `/actuator/health`, HikariCP (`max=10`, `min-idle=2`), `open-in-view=false`, `CorsConfig` (`CORS_ALLOWED_ORIGINS`), and `ApiRateLimitFilter` configured.
- **Backup/Restore Scripts:** `scripts/backup-postgres.ps1` and `scripts/restore-postgres.ps1` ready; live restore test **BLOCKED** pending `DB_PASSWORD` & `pg_dump`/`psql` on PATH.
- **Deployment:** Not deployed to VPS (awaiting owner authorization & DB/SMTP credentials).
