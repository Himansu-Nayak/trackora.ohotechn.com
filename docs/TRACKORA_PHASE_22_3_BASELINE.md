# TRACKORA — PHASE 22.3 BASELINE

**Date:** 2026-12-29  
**Branch:** `feature/saas-foundation`  
**Scope:** Software Store Operational Integration, Cryptographic Key Management & End-to-End Acceptance

---

## 1. Environment & Dependency Baseline

| Variable / Dependency | State | Notes |
|---|---|---|
| `STORE_LICENSE_ENC_KEY` | `UNSET` | Fail-closed when unconfigured |
| `STORE_LICENSE_HMAC_KEY` | `UNSET` | Fail-closed when unconfigured |
| `DB_PASSWORD` / `TEST_DB_USERNAME` | `UNSET` | Live PostgreSQL integration skipped |
| `CASHFREE_APP_ID` / `CASHFREE_SECRET_KEY` | `UNSET` | Live Cashfree sandbox skipped; `CASHFREE_LIVE_CHECKOUT_ENABLED=false` |
| `RESEND_API_KEY` / `MAIL_HOST` | `UNSET` | Live email delivery skipped |
| `E2E_LIVE_BACKEND` | `UNSET` | Live backend Playwright specs skipped |
| `clamscan` / AV binary | `MISSING` | `UnconfiguredFailClosedInstallerScanner` active |
| `Trackora 1150 License Keys.xlsx` | `ABSENT` | No `.xlsx` workbook in workspace |

## 2. Phase 22.3 Objectives

1. Audit AES-256-GCM authenticated encryption, unique nonce generation, tag verification, and key-version rotation.
2. Implement versioned HMAC-SHA256 fingerprint rotation (`STORE_LICENSE_HMAC_KEY_VERSION`, `STORE_LICENSE_PREV_HMAC_KEYS`) so rotated imports preserve duplicate detection across key versions.
3. Expose a secret-free Software Store readiness endpoint (`GET /api/v1/admin/software/readiness`) via `SoftwareStoreReadinessService`.
4. Add unit/integration test coverage and verify full backend, frontend, Playwright, and secret-scan gates without fabricating external pass results.
