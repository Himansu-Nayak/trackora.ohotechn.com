# TRACKORA — PHASE 19 USAGE LIMITS

**Status:** `PASS`

- Enforces `maxUsers` and `maxDevices` from `SubscriptionPlan` via `SubscriptionEntitlementService.checkUserQuota` / `checkDeviceQuota` in `OrganisationManagementController.inviteStaff` and `DirectoryController.createEmployee` / `createDevice`.
- Exposes real usage vs limits via `GET /api/v1/billing/usage` (`BillingController.getUsageSummary`).
