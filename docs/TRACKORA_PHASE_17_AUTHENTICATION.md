# TRACKORA — PHASE 17 AUTHENTICATION

**Status:** `PASS`

- `AuthService.login`: validates credentials via BCrypt, enforces `UserStatus.ACTIVE` and `OrganisationStatus.ACTIVE` (rejecting unverified/pending/suspended accounts), creates `UserSession`, records `LoginHistory` (flagging suspicious attempts), and issues HS256 JWT in HttpOnly cookie `trackora_token`.
- `AuthService.getCurrentUser`: hardened to reject non-`ACTIVE` accounts.
- `AuthService.logout`: revokes `UserSession` and clears `trackora_token` cookie (`maxAge=0`).
- Verified by `AuthServiceTest` (`3/3`) and `JwtAuthenticationFilterTest` (`1/1`).
