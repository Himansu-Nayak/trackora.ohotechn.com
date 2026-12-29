# TRACKORA — PHASE 15 ENTITLEMENT & SECURITY ENFORCEMENT

**Status:** `PASS` (Unit-tested)

- **Central Service:** `SubscriptionEntitlementService` (`getEntitlementSnapshot` & `requireActiveEntitlement`).
- **Expired-Access Policy:**
  - `TRIAL` (before `trialEndsAt`) and `ACTIVE` (before `expiresAt`) receive full write and module access.
  - `EXPIRED`, `SUSPENDED`, `CANCELLED`, `REFUNDED`, and `PENDING_PAYMENT` throw `SubscriptionRequiredException` -> HTTP `402 Payment Required` (`SUBSCRIPTION_REQUIRED` in `GlobalExceptionHandler`) on protected write endpoints (`WorkspaceModulesController`, `WorkflowController`, `DocumentController`, `DirectoryController`).
  - Read endpoints, CSV exports, billing, and invoices remain accessible so customer data is preserved and renewal is unblocked.
- **Tests:** `SubscriptionEntitlementServiceTest` (2/2 passed).
