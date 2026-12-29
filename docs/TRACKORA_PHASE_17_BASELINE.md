# TRACKORA — PHASE 17 BASELINE

**Branch:** `feature/saas-foundation`  
**Date:** 2026-12-29

- Inspected existing auth stack: stateless HS256 JWT (`JwtTokenService`), HttpOnly `trackora_token` cookie + `UserSession` DB revocation (`JwtAuthenticationFilter`), BCrypt password hashing, 6-digit hashed `EmailOtpToken` verification (`OtpService`), `ApiRateLimitFilter`, `OrganisationRegistrationService`, and frontend `/login`, `/register`, `/forgot-password`.
- Identified 3 defects: `/api/v1/billing/webhooks/cashfree` missing from `SecurityConfig.permitAll()`, non-atomic OTP consumption under concurrency, and missing `UserStatus.ACTIVE` check in `AuthService.getCurrentUser`.
