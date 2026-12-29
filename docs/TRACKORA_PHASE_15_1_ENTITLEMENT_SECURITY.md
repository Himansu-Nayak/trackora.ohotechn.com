# TRACKORA — PHASE 15.1 ENTITLEMENT & SECURITY REPORT

**Status:** `PASS`

## Central Entitlement Policy (`SubscriptionEntitlementService`)

| State | Read Access (Modules/Directory) | Write Access (Modules/CRM/Docs/Workflows/Staff) | Billing / Invoices / Recovery |
|---|---|---|---|
| `TRIAL` (`now < trialEndsAt`) | Allowed | Allowed (with `maxUsers` / `maxDevices` quota) | Allowed |
| `ACTIVE` (`now < expiresAt`) | Allowed | Allowed (with `maxUsers` / `maxDevices` quota) | Allowed |
| `GRACE_READ_ONLY` (3 days post-expiry) | Allowed | Blocked (`402 Payment Required`) | Allowed |
| `EXPIRED` / `SUSPENDED` / `CANCELLED` / `REFUNDED` | Blocked (`402 Payment Required`) | Blocked (`402 Payment Required`) | Allowed |

## Audited & Enforced Controllers

- `WorkspaceModulesController` (reads: `requireReadEntitlement`, writes: `requireActiveEntitlement`)
- `DirectoryController` (reads: `requireReadEntitlement`, writes: `checkUserQuota` / `checkDeviceQuota`)
- `OrganisationManagementController` (`inviteStaff`: `checkUserQuota`, `updateProfile` / `updateStaffStatus`: `requireActiveEntitlement`)
- `WorkflowController` (`createWorkflow`, `toggleWorkflow`: `requireActiveEntitlement`)
- `DocumentController` (`uploadDocument`: `requireActiveEntitlement`; downloads/reads preserved for recovery)
- `LeadManagementController` (tenant-scoped CRM writes: `requireActiveEntitlement`)
- `SupportTicketController` & `BillingController`: Always preserved for customer support, billing, invoices, and account recovery.
