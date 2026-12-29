# TRACKORA — PHASE 15 10-DAY FREE TRIAL ENGINE

**Status:** `PASS` (Unit-tested)

## Implemented Behaviour

- **Auto-start on Approval:** `AdminApprovalController.approveOrganisation(...)` invokes `TrialService.startTrialOnApproval(...)`.
- **Duration:** Exactly 10 UTC days (`DEFAULT_TRIAL_DAYS = 10`). No payment card required.
- **Duplicate-Trial Protection:** `TrialHistory` enforces unique `organisation_id` and checks `normalized_email` and `normalized_org_name` (`existsByNormalizedEmailIgnoreCase`, `existsByNormalizedOrgNameIgnoreCase`) before starting a trial.
- **Admin Trial Extension:** `AdminBillingController.extendTrial(...)` -> `TrialService.extendTrial(...)` validates `1..30` extra days, updates `TrialHistory` and `OrganisationSubscription`, writes `SubscriptionAuditLog` + `AuditLog`, and sends `TRIAL_EXTENDED` email.
- **Scheduler:** `TrialAndExpiryScheduler` transitions expired trials to `EXPIRED` and sends idempotent reminders (`billing_notifications_sent`) at 7, 3, 1, and 0 days remaining.
- **Tests:** `TrialServiceTest` (4/4 tests passed).
