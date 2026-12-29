# TRACKORA — PHASE 20 CASHFREE CONFIGURATION

- **Configured Properties (`application.properties`):**
  - `trackora.payment.cashfree.environment=${CASHFREE_ENV:SANDBOX}`
  - `trackora.payment.cashfree.app-id=${CASHFREE_APP_ID:}`
  - `trackora.payment.cashfree.secret-key=${CASHFREE_SECRET_KEY:}`
  - `trackora.payment.cashfree.api-version=${CASHFREE_API_VERSION:2025-01-01}`
  - `trackora.payment.cashfree.live-checkout-enabled=${CASHFREE_LIVE_CHECKOUT_ENABLED:false}`
- **Endpoints (`CashfreePaymentGatewayAdapter`):**
  - Sandbox: `https://sandbox.cashfree.com/pg/orders`
  - Production: `https://api.cashfree.com/pg/orders`
- **Prefix Isolation & Safety Gate:**
  - Rejects `cfsk_ma_prod_*` in `SANDBOX` and `cfsk_ma_test_*` in `PRODUCTION`.
  - Blocks production checkout & refunds when `CASHFREE_LIVE_CHECKOUT_ENABLED=false`.
- **Sandbox Acceptance Status:** `BLOCKED` — `CASHFREE_APP_ID` / `CASHFREE_SECRET_KEY` (`cfsk_ma_test_...`) are unset in the environment. Old exposed production key revocation remains unconfirmed.
