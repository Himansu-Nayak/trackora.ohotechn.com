# TRACKORA — PHASE 17 PASSWORD RECOVERY

**Status:** `PASS`

- `AuthService.requestPasswordReset`: returns generic response without disclosing whether the email exists (verified by live Playwright `/forgot-password` test).
- `AuthService.resetPassword`: atomically consumes OTP (`PURPOSE_PASSWORD_RESET`), updates BCrypt hash, revokes all active `UserSession` records, and logs `PASSWORD_RESET` in `audit_logs`.
- Verified by `AuthServiceTest`, `OtpServiceTest`, and `e2e/backend-journey.spec.ts`.
