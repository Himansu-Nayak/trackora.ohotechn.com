# TRACKORA — PHASE 18 ADMIN PANEL

**Status:** `PASS`

- `/dashboard/approvals` (`ApprovalsClient.tsx`) now connects to `approveOrganisation`, `rejectOrganisation`, `suspendOrganisation`, and `reactivateOrganisation` based on `OrganisationStatus`.
- `/admin/revenue`, `/admin/subscriptions`, `/admin/trials`, and `/admin/payments` remain protected by `PLATFORM_SUPER_ADMIN`.
