# TRACKORA — PHASE 15.6 PRODUCTION READINESS

**Status:** `BLOCKED` (Do NOT enable live payments or deploy)

1. Rotate/revoke the previously exposed production Secret Key in the Cashfree Merchant Dashboard.
2. Configure replacement production keys via server-side env vars (`CASHFREE_ENV=PRODUCTION`, `CASHFREE_APP_ID`, `CASHFREE_SECRET_KEY`).
3. Verify `https://trackora.ohotechn.com` domain whitelisting, HTTPS, and `POST /api/v1/billing/webhooks/cashfree` reverse proxy forwarding.
4. Pass live Cashfree Sandbox tests and `TrackoraPostgresIntegrationTest` (`V1–V10`).
5. Obtain explicit owner approval before setting `CASHFREE_LIVE_CHECKOUT_ENABLED=true` or deploying.
