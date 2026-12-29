# TRACKORA — PHASE 18 BASELINE

**Branch:** `feature/saas-foundation`  
**Date:** 2026-12-29

## Existing Organisation Architecture & Gaps Identified

1. `AdminApprovalController.approveOrganisation` previously activated `UserStatus.PENDING_VERIFICATION` users and started a trial even without email OTP verification.
2. `AdminApprovalController` lacked `suspend` and `reactivate` endpoints and state-transition validation (`OrganisationStateTransitionValidator`).
3. `OrganisationManagementController` lacked `PATCH /staff/{userId}/role`, self-suspension/demotion guards, and `UserSession` revocation on member suspension.
4. `frontend/src/app/dashboard/settings/page.tsx` displayed a static preview instead of connecting to `/api/v1/organisation/profile` and `/api/v1/organisation/staff`.
