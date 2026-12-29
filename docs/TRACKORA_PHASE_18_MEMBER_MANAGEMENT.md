# TRACKORA — PHASE 18 MEMBER MANAGEMENT

**Status:** `PASS`

- `OrganisationManagementController`:
  - `GET /api/v1/organisation/staff`, `POST /api/v1/organisation/staff/invite` (quota-checked via `SubscriptionEntitlementService.checkUserQuota`).
  - `PATCH /api/v1/organisation/staff/{userId}/status` (prevents self-suspension; revokes active `UserSession`s when set non-`ACTIVE`).
  - `PATCH /api/v1/organisation/staff/{userId}/role` (`ORG_ADMIN` only; prevents self-demotion and platform-role escalation).
- Connected UI in `/dashboard/settings` (`OrganisationSettingsClient.tsx`).
- Verified by `OrganisationManagementControllerTest` (`2/2` passed).
