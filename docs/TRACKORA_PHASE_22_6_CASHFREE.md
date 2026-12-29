# TRACKORA — PHASE 22.6 CASHFREE SANDBOX

**Status:** `PARTIAL` (Unit-verified adapter & webhook signature/amount/currency checks `PASS`; live Cashfree Sandbox `BLOCKED`)

---

## 1. Verification & Blockers

- `CASHFREE_LIVE_CHECKOUT_ENABLED` remains `false`.
- `CashfreePaymentGatewayAdapterTest` (`5/5` `PASS`) and `SoftwareStoreServiceTest` webhook currency/amount mismatch rejection (`PASS`) verified.
- `CASHFREE_APP_ID` and `CASHFREE_SECRET_KEY` are `UNSET`, so live sandbox payment initiation and webhook delivery are `BLOCKED`.
