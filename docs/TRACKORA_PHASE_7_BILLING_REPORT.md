# TRACKORA — Phase 7.6 Billing & Commercial Verification Report

**Date:** 2026-12-28  
**Status:** **PARTIAL** (`BigDecimal` GST unit-tested; live DB & payment gateway **BLOCKED** pending credentials)

## Verified Pricing & Math
- `BillingServiceTest` (`2/2` PASS):
  - **Plan A (`PLAN_1Y`):** `₹2,000.00 + 18.00% GST (₹360.00) = ₹2,360.00` (1 year validity, `antivirus_included = true`).
  - **Plan B (`PLAN_5Y_1Y_FREE`):** `₹10,000.00 + 18.00% GST (₹1,800.00) = ₹11,800.00` (5 + 1 = 6 years validity, `antivirus_included = true`).
- Payment states (`PENDING`, `SIMULATED`, `VERIFIED`, `FAILED`) are strictly separated; only `VERIFIED` activates `OrganisationSubscription` and marks `Invoice` `PAID`.
