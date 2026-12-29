# TRACKORA — PHASE 15.1 SUBSCRIPTION DATES REPORT

**Status:** `PASS`

## Calendar-Based UTC Arithmetic (`SubscriptionDateCalculator`)

- **Annual Plan (`PLAN_1Y`):** `ZonedDateTime.ofInstant(startUtc, ZoneOffset.UTC).plusYears(1).toInstant()` (`₹2,000 + applicable GST`, 12 calendar months).
- **Extended Plan (`PLAN_5Y_1Y_FREE`):** `plusYears(5).plusYears(1)` (`₹10,000 + applicable GST`, 5 paid + 1 free = 6 calendar years).
- **Free Trial (`TRIAL_10D`):** `plusDays(10)` in UTC.
- **Grace Period:** `plusDays(3)` in UTC after expiry.
- **Leap Day & Month-End Policy:** `ZonedDateTime.plusYears` clamps Feb 29 to Feb 28 in non-leap years and preserves month-end dates.
- **Expiry Boundary:** Exclusive (`now.isBefore(expiresAt)` is active; `!now.isBefore(expiresAt)` enters 3-day `GRACE_READ_ONLY` then `EXPIRED`).
- **Tests:** `SubscriptionDateCalculatorTest` covers normal year, leap year (Feb 29 -> Feb 28), 5+1 year extended plan, UTC/IST timezone conversion, and exclusive boundary + 3-day grace.
