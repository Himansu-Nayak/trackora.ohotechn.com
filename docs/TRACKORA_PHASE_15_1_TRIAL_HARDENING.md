# TRACKORA — PHASE 15.1 TRIAL HARDENING REPORT

**Status:** `PASS`

- **Activation:** Transactional `TrialService.startTrialOnApproval(...)` triggered on `AdminApprovalController.approveOrganisation(...)` after email verification + admin approval.
- **One Trial Per Organisation:** Enforced via `trial_history.organisation_id` unique constraint + `existsByNormalizedEmailIgnoreCase` + `existsByNormalizedOrgNameIgnoreCase`.
- **Duration & Grace:** 10 calendar days UTC + 3-day `GRACE_READ_ONLY` period (`grace_ends_at`).
- **Admin Extension:** Restricted to `PLATFORM_SUPER_ADMIN`, bounded `1–30` days, logged to `subscription_audit_logs` and `audit_logs`.
- **Tests:** `TrialServiceTest` + `SubscriptionEntitlementServiceTest`.
