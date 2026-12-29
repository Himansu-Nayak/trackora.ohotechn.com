# TRACKORA — PHASE 17 REGISTRATION

**Status:** `PASS` (Unit, PostgreSQL integration, & Live Playwright verified)

- `OrganisationRegistrationService.register`: normalizes email, enforces uniqueness (`DuplicateResourceException`), hashes password via BCrypt, creates `Organisation(PENDING_APPROVAL)` and `User(PENDING_VERIFICATION)`, captures `Lead`, issues 6-digit hashed OTP (`15m` expiry), and does NOT auto-approve or auto-start trial.
- Verified by `OrganisationRegistrationControllerTest` (`7/7`), `OrganisationRegistrationServiceTest` (`3/3`), and live Playwright `e2e/backend-journey.spec.ts`.
