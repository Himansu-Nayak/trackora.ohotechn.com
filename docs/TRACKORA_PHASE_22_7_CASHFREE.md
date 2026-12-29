# TRACKORA — PHASE 22.7 CASHFREE SANDBOX

**Status:** `PARTIAL` (Adapter & webhook unit tests `PASS`; live Cashfree Sandbox `BLOCKED`)

---

## 1. Verification & Blockers

- `CASHFREE_LIVE_CHECKOUT_ENABLED` remains `false`.
- `CashfreePaymentGatewayAdapterTest` (`5/5` `PASS`) and `SoftwareStoreServiceTest` webhook currency/amount mismatch rejection (`PASS`) verified.
- `CASHFREE_APP_ID` and `CASHFREE_SECRET_KEY` are `UNSET`, so live sandbox order creation and webhook delivery are `BLOCKED`.
