# TRACKORA — PHASE 18 APPROVAL WORKFLOW

**Status:** `PASS`

- `AdminApprovalController` (`PLATFORM_SUPER_ADMIN` only):
  - `POST /api/v1/admin/approvals/{id}/approve`: requires `PENDING_APPROVAL` and verified user (`PENDING_APPROVAL` / `ACTIVE`), activates user, triggers `TrialService.startTrialOnApproval`, updates `Lead`, records `AuditLog`.
  - `POST /api/v1/admin/approvals/{id}/reject`: transitions to `REJECTED` with reason and audit log.
  - `POST /api/v1/admin/approvals/{id}/suspend`: transitions to `SUSPENDED`, revokes all active `UserSession`s for org users, sends `ORG_SUSPENDED` email, records `AuditLog`.
  - `POST /api/v1/admin/approvals/{id}/reactivate`: transitions `SUSPENDED -> ACTIVE`, sends `ORG_REACTIVATED` email, records `AuditLog`.
- Verified by `AdminApprovalControllerTest` (`3/3` passed).
