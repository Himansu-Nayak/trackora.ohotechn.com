# TRACKORA — COGNISOFTOHO CASHFREE PRODUCTION READINESS

**Status:** `PARTIAL` / `BLOCKED` (Do NOT enable live payments or deploy without owner authorization)

## Production Checklist for `trackora.ohotechn.com`

1. **Rotate Exposed Secret Key:** Because the Production Secret Key (`cfsk_ma_prod_...`) was shared in a screenshot, regenerate it in the Cashfree Merchant Dashboard before production cutover.
2. **Environment Variables on VPS:** Set `CASHFREE_ENV=PRODUCTION`, `CASHFREE_APP_ID`, `CASHFREE_SECRET_KEY`, `CASHFREE_API_VERSION=2025-01-01`, `BILLING_COMPANY_GSTIN`, `BILLING_COMPANY_ADDRESS`, `DB_PASSWORD`, and `RESEND_API_KEY`.
3. **Domain & Webhook Whitelisting:** Whitelist `https://trackora.ohotechn.com` in Cashfree Dashboard and register webhook URL `https://trackora.ohotechn.com/api/v1/billing/webhooks/cashfree` (HTTPS, Nginx preserving raw request body).
4. **Sandbox Sign-off:** Run sandbox tests with `CASHFREE_ENV=SANDBOX` and `cfsk_ma_test_...` keys first.
