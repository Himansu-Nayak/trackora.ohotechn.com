# TRACKORA — PHASE 17 SESSION SECURITY

**Status:** `PASS`

- HS256 JWT (`JwtTokenService`) with 32+ byte secret validation, `exp`/`iat`/`sub`/`orgId`/`jti`/`role` claims, and constant-time signature verification (`MessageDigest.isEqual`).
- HttpOnly `SameSite=Lax` cookie (`trackora_token`), server-side `UserSession` revocation on logout and password reset (`JwtAuthenticationFilter.isSessionActive`).
- Verified by `JwtTokenServiceTest` (`2/2`) and `JwtAuthenticationFilterTest` (`1/1`).
