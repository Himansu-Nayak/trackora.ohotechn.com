# TRACKORA — SECURITY AUDIT REPORT

**Date:** 2026-12-30  
**Branch:** `feature/saas-foundation`

## 1. Security Controls Verified
- **Secret Scan (`.\scripts\scan_secrets.ps1`):** `0` secrets detected across tracked source, scripts, and docs; `.env` verified ignored via `git check-ignore .env`.
- **Frontend Dependencies (`npm audit --omit=dev`):** `0` vulnerabilities (`23` prod dependencies).
- **Authentication & RBAC:** `SecurityConfig` enforces stateless JWT authentication on `/api/v1/**`, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Referrer-Policy: strict-origin-when-cross-origin`, and role-based + tenant-scoped checks (`TenantIsolationSecurityTest`).
- **Rate Limiting & Proxy IP Hardening (Fixed in this cycle):**
  - Updated `application.properties` with `server.forward-headers-strategy=native` and `server.tomcat.remoteip.trusted-proxies=127\\.0\\.0\\.1|::1` so `ApiRateLimitFilter` resolves real client IPs behind Nginx rather than sharing one `127.0.0.1` bucket.
  - Added expired-window cleanup (`counters.size() > 10_000`) in `ApiRateLimitFilter.java` to prevent unbounded map growth.
- **Next.js Security Headers (Fixed in this cycle):** Added `X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`, and `Permissions-Policy` in `frontend/next.config.ts`.
- **Payment & License Security:** `CASHFREE_LIVE_CHECKOUT_ENABLED=false` fail-closed gate active; AES-256-GCM + HMAC-SHA256 license protection verified; `ClamAvInstallerSecurityScanner` fails closed when `clamscan` is absent.

## 2. Open Security / Operational Items
- Rotate the Resend and Cashfree production keys that were pasted in chat before production go-live.
- Override `JWT_SECRET` and set `EXPOSE_DEV_OTP=false`, `COOKIE_SECURE=true` in VPS `/opt/trackora/shared/backend.env`.
- Install `clamscan` on the VPS host and obtain an Authenticode-signed MSI before enabling public software downloads.
