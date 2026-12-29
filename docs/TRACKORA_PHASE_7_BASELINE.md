# TRACKORA — Phase 7.0 Baseline Discovery

**Date:** 2026-12-28  
**Branch:** `feature/saas-foundation`  
**Remote:** `origin -> https://github.com/Himansu-Nayak/trackora.ohotechn.com.git`  
**Latest Commits:** `228b8aa`, `3af81e3`, `b2e7bf3`  
**Working Tree:** `55` uncommitted/untracked Phase 6 entries preserved; read-only diff snapshot saved to scratch (`phase6_backup.patch`).

## Phase 6 State & Phase 7 Gaps
- **Database (`V1`–`V5`):** All 5 Flyway SQL scripts exist; live PostgreSQL 17 service (`postgresql-x64-17`) is running, but `DB_PASSWORD` is not set in the environment and `psql` is not on PATH.
- **Email Outbox:** `email_outbox` table and `EmailDeliveryService` exist, but there is no `@Scheduled` async outbox worker, no exponential backoff, no `PROCESSING`/`RETRYING`/`DEAD_LETTER` states, and no idempotency key.
- **Auth & Tenant Isolation:** `UserSession` revocation and `PLATFORM_SUPER_ADMIN` checks are implemented, but dedicated negative tests for revoked-session JWT rejection and cross-tenant billing/staff/CRM denial are needed.
- **CRM:** Lead lifecycle, assignment, comments, conversion, and CSV export exist; missing overdue escalation and staff/source/status performance reporting endpoints.
- **Onboarding & Support:** `/onboarding` is static UI with no DB persistence; no customer support ticket module exists yet.
- **Browser E2E:** No `playwright.config.*` exists in `frontend/`; live browser E2E requires running backend + PostgreSQL + SMTP.
