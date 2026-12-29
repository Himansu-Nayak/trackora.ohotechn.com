# TRACKORA — Phase 6.0 Test Report

**Date:** 2026-12-28

## Backend Test Results (`.\mvnw.cmd test -o`)
- **Total Run:** `53` | **Passed:** `52` | **Failures:** `0` | **Errors:** `0` | **Skipped:** `1` (`TrackoraApiApplicationTests`, `@Disabled` pending PostgreSQL `DB_PASSWORD`)
- **Test Suites Passed:**
  - `AdminApprovalControllerTest` (`1/1`) — verifies `ORG_ADMIN` cannot access cross-tenant platform approvals
  - `AuthServiceTest` (`3/3`) — verifies active user login + session creation, invalid password rejection, and `PENDING_APPROVAL` rejection
  - `BillingServiceTest` (`2/2`) — verifies `BigDecimal` GST calculations (`₹2,000 + 18% GST = ₹2,360.00` and `₹10,000 + 18% GST = ₹11,800.00`)
  - `GlobalExceptionHandlerTest` (`5/5`)
  - `PasswordEncoderConfigTest` (`2/2`)
  - `LeadManagementServiceTest` (`2/2`) — verifies lost-reason enforcement and invalid transition rejection from `CONVERTED`
  - `WorkspaceModulesControllerTest` (`2/2`) — verifies tenant scoping & missing-org rejection
  - `OrganisationRegistrationControllerTest` (`7/7`), `RegisterOrganisationRequestTest` (`6/6`), `OrganisationRegistrationPreparationServiceTest` (`6/6`), `OrganisationRegistrationServiceTest` (`3/3`), `OrganisationSlugGeneratorTest` (`7/7`), `RegistrationInputNormalizerTest` (`4/4`)
  - `JwtTokenServiceTest` (`2/2`)

## Frontend Verification Results
- `npx tsc --noEmit`: **PASS** (`0` errors)
- `npm run lint` (ESLint): **PASS** (`0` errors, `0` warnings)
- `npm run build` (`next build`): **PASS** (`38/38` static routes compiled)

## Live E2E / PostgreSQL / SMTP Status
- **BLOCKED:** Live PostgreSQL `V2`–`V5` migration execution and live SMTP email delivery tests require `DB_PASSWORD` and `MAIL_HOST` credentials from the owner.
