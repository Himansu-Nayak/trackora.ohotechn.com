# TRACKORA — PHASE 22.7 BASELINE

**Date:** 2026-12-29  
**Branch:** `feature/saas-foundation`  
**Company:** COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED  
**Domain:** `https://trackora.ohotechn.com`

---

## 1. Environment & Dependency Baseline

| Dependency | State | Classification |
|---|---|---|
| `DB_PASSWORD` / `TEST_DB_USERNAME` | `UNSET` (`postgresql-x64-17` & `postgresql-x64-18` running) | `BLOCKED` |
| `STORE_LICENSE_ENC_KEY` / `STORE_LICENSE_HMAC_KEY` | `UNSET` | `BLOCKED` |
| `CASHFREE_APP_ID` / `CASHFREE_SECRET_KEY` | `UNSET` (`CASHFREE_LIVE_CHECKOUT_ENABLED=false`) | `BLOCKED` |
| `RESEND_API_KEY` / `MAIL_HOST` | `UNSET` | `BLOCKED` |
| `E2E_LIVE_BACKEND` | `UNSET` | `BLOCKED` |
| `clamscan` | `MISSING` | `BLOCKED` |
| `Trackora 1150 License Keys.xlsx`, 4 `.msi` installers, installation guide | `ABSENT` | `BLOCKED` |
