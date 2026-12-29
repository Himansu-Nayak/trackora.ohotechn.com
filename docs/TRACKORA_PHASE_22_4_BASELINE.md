# TRACKORA — PHASE 22.4 BASELINE

**Date:** 2026-12-29  
**Branch:** `feature/saas-foundation`  
**Company:** COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED  
**Domain:** `https://trackora.ohotechn.com`

---

## 1. Local Environment & External Dependency Baseline

| Dependency / Variable | Observed State | Classification |
|---|---|---|
| `postgresql-x64-17` / `postgresql-x64-18` | `Running` (Windows services) | `CONFIGURED` (service running) |
| `DB_PASSWORD` / `TEST_DB_USERNAME` | `UNSET` in execution environment | `BLOCKED` |
| `STORE_LICENSE_ENC_KEY` / `STORE_LICENSE_HMAC_KEY` | `UNSET` in execution environment | `BLOCKED` |
| `CASHFREE_APP_ID` / `CASHFREE_SECRET_KEY` | `UNSET` (`CASHFREE_LIVE_CHECKOUT_ENABLED=false`) | `BLOCKED` |
| `RESEND_API_KEY` / `MAIL_HOST` | `UNSET` in execution environment | `BLOCKED` |
| `E2E_LIVE_BACKEND` | `UNSET` in execution environment | `BLOCKED` |
| `clamscan` binary | `MISSING` | `BLOCKED` |
| `Trackora 1150 License Keys.xlsx` & 4 `.msi` installers | `ABSENT` from workspace | `BLOCKED` |
