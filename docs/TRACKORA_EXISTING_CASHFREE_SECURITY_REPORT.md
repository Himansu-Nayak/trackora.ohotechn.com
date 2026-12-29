# TRACKORA — EXISTING CASHFREE SECURITY REPORT

**Status:** `PARTIAL` (Safety gate & secret hygiene `PASS`; Credential rotation `BLOCKED`)

```text
SECURITY_WARNING: EXISTING_PRODUCTION_CREDENTIAL_NOT_CONFIRMED_ROTATED.
```

## Security Findings & Controls

1. **Potentially Compromised Production Secret:** The previously shared production Secret Key must be treated as potentially compromised until rotated/revoked in the Cashfree Merchant Dashboard.
2. **Production Live Checkout Safety Gate (`CASHFREE_LIVE_CHECKOUT_ENABLED=false`):** `CashfreePaymentGatewayAdapter` explicitly blocks live production order creation and live refunds (`BLOCKED_LIVE_CHECKOUT_DISABLED`) whenever `CASHFREE_ENV=PRODUCTION` and `liveCheckoutEnabled=false`.
3. **Environment Separation:** `CashfreePaymentGatewayAdapter` rejects production credentials in sandbox mode and sandbox credentials in production mode.
4. **Secret Scan:** `.\scripts\scan_secrets.ps1` passed with `0` secrets detected.
