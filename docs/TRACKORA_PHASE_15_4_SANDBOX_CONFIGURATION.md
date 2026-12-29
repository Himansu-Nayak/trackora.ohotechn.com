# TRACKORA — PHASE 15.4 SANDBOX CONFIGURATION

**Status:** `BLOCKED` (Sandbox credentials `cfsk_ma_test_...` not configured in local environment)

- `CashfreePaymentGatewayAdapter` defaults to `SANDBOX` (`https://sandbox.cashfree.com/pg/orders`) and `x-api-version: 2025-01-01`.
- Production key prefixes (`cfsk_ma_prod_`) are strictly rejected in `SANDBOX` mode (`CashfreePaymentGatewayAdapterTest`).
- Live sandbox configuration validation cannot run until separate sandbox credentials are set in `CASHFREE_APP_ID` / `CASHFREE_SECRET_KEY`.
