# TRACKORA — Phase 10.0 Baseline Discovery

**Date:** 2026-12-28  
**Branch:** `feature/saas-foundation` (`105` working tree entries)  
**Migrations:** `V1` through `V8`  
**Backend Baseline:** `64` tests (`63` passed, `1` skipped `TrackoraApiApplicationTests`), Resend HTTP delivery wired via `RESEND_API_KEY`.  
**Frontend Baseline:** `40` static routes (`tsc` `0`, `eslint` `0`), `3/3` Playwright UI tests passing.

## Phase 10 Gaps Identified
1. **Workflow Automation Engine:** Missing configurable trigger/condition/action rules, idempotent execution logs, and loop prevention.
2. **Document Management:** Missing secure `documents` library with content-type/magic-byte validation, independent UUID storage keys, path-traversal prevention, and `PENDING_SCAN` / `QUARANTINED` / `CLEAN` malware scan state (live AV daemon remains **BLOCKED**).
3. **Global Search:** Missing permission-aware, tenant-scoped unified search endpoint (`/api/v1/search`).
4. **Notification Centre:** Missing persisted `in_app_notifications`, unread counts, read/unread toggles, and `notification_preferences`.
5. **External Blockers:** Live PostgreSQL (`DB_PASSWORD`), live AV daemon (`clamd`), and live SMTP/Resend E2E execution.
