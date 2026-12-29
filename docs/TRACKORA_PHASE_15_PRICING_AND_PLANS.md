# TRACKORA — PHASE 15 PRICING & COMMERCIAL PLANS

**Status:** `PASS` (Unit-tested; live PostgreSQL `V10` seed execution `BLOCKED` pending `DB_PASSWORD`)

## Plan Configuration (`V5` + `V10`)

| Plan Code | Name | Base Price (INR) | Minor Units (Paise) | Applicable Tax | Validity | In-built Antivirus |
|---|---|---|---|---|---|---|
| `TRIAL_10D` | 10-Day Enterprise Trial | ₹0.00 | `0` | N/A | 10 days (UTC) | Included (`TRUE`) |
| `PLAN_1Y` | Annual Protection | ₹2,000.00 | `200000` | Configurable GST (`18.00%` default) | 12 months / `365` days | Included (`TRUE`) |
| `PLAN_5Y_1Y_FREE` | 5 Years + 1 Year Free | ₹10,000.00 | `1000000` | Configurable GST (`18.00%` default) | 5 + 1 = 6 years / `2,190` days | Included (`TRUE`) |

- Integer minor currency units (`subtotalPaise`, `gstPaise`, `totalPaise`) are computed in `BillingService.calculateGst(...)` without floating-point drift.
- Verified by `BillingServiceTest` (`shouldCalculateExactGstForOneYearPlan`, `shouldCalculateExactGstForFivePlusOneYearPlan`).
