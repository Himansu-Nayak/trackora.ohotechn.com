# TRACKORA — PHASE 15.5 CREDENTIAL SECURITY

**Status:** `BLOCKED` (Replacement production credentials & sandbox credentials unset; old key rotation unconfirmed)

`SECURITY_WARNING: EXISTING_PRODUCTION_CREDENTIAL_NOT_CONFIRMED_ROTATED.`

- `CASHFREE_ENV=False` (defaults to `SANDBOX`)
- `CASHFREE_APP_ID=False`
- `CASHFREE_SECRET_KEY=False`
- `CASHFREE_API_VERSION=False` (defaults to `2025-01-01`)
- `CASHFREE_LIVE_CHECKOUT_ENABLED=False` (defaults to `false`, blocking live production checkout & refunds)
- Secret scan (`.\scripts\scan_secrets.ps1`): `SECRET SCAN PASSED: 0 secrets detected.`
