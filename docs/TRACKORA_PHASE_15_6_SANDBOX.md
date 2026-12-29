# TRACKORA — PHASE 15.6 SANDBOX CONFIGURATION

**Status:** `BLOCKED` (Separate Cashfree Sandbox keys `cfsk_ma_test_...` are not configured locally)

- `CashfreePaymentGatewayAdapter` defaults to `SANDBOX` (`https://sandbox.cashfree.com/pg/orders`, `x-api-version: 2025-01-01`).
- Live sandbox order creation, checkout launch, and webhook delivery cannot execute without sandbox credentials.
