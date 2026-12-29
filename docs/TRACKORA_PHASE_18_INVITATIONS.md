# TRACKORA — PHASE 18 MEMBER INVITATIONS

**Status:** `UNKNOWN` (Separate email-token invitation lifecycle not in existing schema; direct `POST /api/v1/organisation/staff/invite` provisioning is used)

- `OrganisationManagementController.inviteStaff` directly provisions tenant-scoped `User` accounts with `ORG_ADMIN`/`HR_ADMIN`/`SECURITY_ADMIN`/`DEPARTMENT_MANAGER`/`EMPLOYEE` roles and rejects platform-level roles.
- Per Phase 18.8 ("Do not silently assume invitation rules"), no separate invitation token table was invented.
