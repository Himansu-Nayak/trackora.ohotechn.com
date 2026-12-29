# TRACKORA — PHASE 19 BASELINE

**Branch:** `feature/saas-foundation`  
**Date:** 2026-12-29

- Audited `SubscriptionPlan`, `OrganisationSubscription`, `TrialService`, `SubscriptionEntitlementService`, `TrialAndExpiryScheduler`, `BillingService`, `BillingController`, `AdminBillingController`, and `/dashboard/billing`.
- Identified 4 genuine gaps for Phase 19:
  1. Missing customer usage summary endpoint (`GET /api/v1/billing/usage`) and usage progress bars on `/dashboard/billing`.
  2. Missing `Clock` injection in `TrialAndExpiryScheduler` for deterministic expiry/grace testing.
  3. Missing admin plan-limit/GST configuration endpoints (`GET /api/v1/admin/billing/plans`, `PATCH /api/v1/admin/billing/plans/{planId}`, `GET /api/v1/admin/billing/audit-logs/{organisationId}`).
  4. Missing Payment History table on `/dashboard/billing`.
