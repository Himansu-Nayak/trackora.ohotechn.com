# TRACKORA — PHASE 19 TRIAL ENGINE

**Status:** `PASS`

- 10 calendar days (`SubscriptionDateCalculator.addTrialDays`), UTC persistence, no card required.
- Activated only after verified email AND `PLATFORM_SUPER_ADMIN` organisation approval (`AdminApprovalController.approveOrganisation` -> `TrialService.startTrialOnApproval`).
- Duplicate-trial prevention via `trial_history.organisation_id` unique constraint + normalized email/org-name checks (`TrialServiceTest` `4/4`).
