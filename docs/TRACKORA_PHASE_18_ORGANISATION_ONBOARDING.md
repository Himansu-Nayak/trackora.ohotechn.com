# TRACKORA — PHASE 18 ORGANISATION ONBOARDING

**Status:** `PASS`

- `OrganisationRegistrationService.register`: validates inputs, normalizes email, enforces uniqueness, creates `Organisation(PENDING_APPROVAL)` and `User(PENDING_VERIFICATION)`, records `Lead`, and issues 6-digit OTP without auto-approving or auto-starting a trial.
- Verified by `OrganisationRegistrationControllerTest` (`7/7`), `OrganisationRegistrationServiceTest` (`3/3`), and live Playwright registration journey.
