# TRACKORA — EXISTING CASHFREE CONFIGURATION REPORT

**Status:** `PASS` (Configuration architecture & safety gate) / `BLOCKED` (Local env variables not set)

## Supported Server-Side Environment Variables (`application.properties`)

- `CASHFREE_ENV` -> `trackora.payment.cashfree.environment` (default `SANDBOX`)
- `CASHFREE_APP_ID` -> `trackora.payment.cashfree.app-id` (empty by default)
- `CASHFREE_SECRET_KEY` -> `trackora.payment.cashfree.secret-key` (empty by default)
- `CASHFREE_API_VERSION` -> `trackora.payment.cashfree.api-version` (default `2025-01-01`)
- `CASHFREE_LIVE_CHECKOUT_ENABLED` -> `trackora.payment.cashfree.live-checkout-enabled` (default `false`)

No credentials are hardcoded in `application.properties`, backend code, or frontend bundles.
