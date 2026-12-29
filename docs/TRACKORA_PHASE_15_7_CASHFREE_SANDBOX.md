# TRACKORA — PHASE 15.7 CASHFREE SANDBOX

**Status:** `BLOCKED` (`CASHFREE_APP_ID` and `CASHFREE_SECRET_KEY` are unset in `Process`, `User`, and `Machine` environment)

- `CashfreePaymentGatewayAdapter` is configured for `SANDBOX` (`https://sandbox.cashfree.com/pg/orders`, `x-api-version: 2025-01-01`).
- Live Cashfree sandbox order creation and checkout session generation remain `BLOCKED` until sandbox credentials (`cfsk_ma_test_...`) are exported locally.
