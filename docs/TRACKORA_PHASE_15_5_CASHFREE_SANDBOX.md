# TRACKORA — PHASE 15.5 CASHFREE SANDBOX

**Status:** `BLOCKED` (Sandbox keys `cfsk_ma_test_...` are not set in `CASHFREE_APP_ID` / `CASHFREE_SECRET_KEY`)

- `CashfreePaymentGatewayAdapter` is ready for `SANDBOX` (`https://sandbox.cashfree.com/pg/orders`, `x-api-version: 2025-01-01`) and rejects `cfsk_ma_prod_` keys in sandbox mode.
- Live sandbox order creation, checkout launch, and webhook delivery cannot execute without sandbox keys and are explicitly reported `BLOCKED`.
