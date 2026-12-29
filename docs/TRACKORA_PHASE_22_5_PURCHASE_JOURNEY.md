# TRACKORA — PHASE 22.5 PURCHASE-TO-FULFILMENT JOURNEY

**Status:** `PARTIAL` (UI & unit-level fulfilment/delivery proofs `PASS`; live Cashfree Sandbox, PostgreSQL, SMTP, and installer binaries `BLOCKED`)

---

## 1. Verified Stages (Unit & UI)

- Frontend routes `/dashboard/software`, `/admin/software`, `/pricing` built (`49/49` static routes) and Playwright UI specs `5/5` `PASS`.
- Unit-level fulfilment (`SoftwareStoreServiceTest` `16/16` `PASS`):
  - Webhook currency/amount mismatch rejection (`INR` + exact total).
  - Out-of-stock safe handling & cross-tenant key reveal rejection.
  - Recipient ownership verification + full decrypted key delivery via capturing `JavaMailSender` with masked `EmailOutbox` persistence.
  - Single-use download token enforcement & `UnconfiguredFailClosedInstallerScanner` quarantine.

## 2. External Blockers (`BLOCKED`)

- `DB_PASSWORD` / `TEST_DB_USERNAME` (`UNSET`)
- `CASHFREE_APP_ID` / `CASHFREE_SECRET_KEY` (`UNSET`, `CASHFREE_LIVE_CHECKOUT_ENABLED=false`)
- `RESEND_API_KEY` / `MAIL_HOST` (`UNSET`)
- `Trackora 1150 License Keys.xlsx`, 4 `.msi` installers, installation guide, reseller authorization, and vendor activation docs (`ABSENT`)
- `clamscan` (`MISSING`)
- `E2E_LIVE_BACKEND` (`UNSET`, `2` live Playwright specs skipped)
