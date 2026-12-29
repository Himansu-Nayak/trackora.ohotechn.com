# TRACKORA — COGNISOFTOHO CASHFREE CREDENTIAL CONFIGURATION

**Status:** `PARTIAL` (Validation & env wiring `PASS`; Live Sandbox & Production calls `BLOCKED` locally until sandbox credentials are set in server-side env vars)

## Credential Classification & Security Findings

1. **Supplied Merchant Credentials:** The uploaded screenshot (`API Keys`) displays a **Production** Cashfree Payment Gateway key pair (`cfsk_ma_prod_...`).
2. **Security Action:**
   - Credentials were **never** written into source code, config files, database seeds, tests, or logs.
   - Because the secret key appeared in chat/screenshot, **rotate/regenerate the Secret Key** in the Cashfree Merchant Dashboard before going live.
   - Use **Sandbox** credentials (`cfsk_ma_test_...`) with `CASHFREE_ENV=SANDBOX` for sandbox testing; reserve `cfsk_ma_prod_...` strictly for `CASHFREE_ENV=PRODUCTION` on the production VPS.
3. **Mismatch Guard Implemented:** `CashfreePaymentGatewayAdapter` rejects `cfsk_ma_prod_` when `CASHFREE_ENV=SANDBOX` and rejects `cfsk_ma_test_` when `CASHFREE_ENV=PRODUCTION` without printing any secret material.
