# TRACKORA — PHASE 15.1 PLAYWRIGHT REPORT

**Status:** `PASS` (UI suite `5/5` passed; Live backend journey `SKIPPED` pending `E2E_LIVE_BACKEND=1`)

## Root Cause & Remediation

- **Root Cause:** `playwright.config.ts` previously had `reuseExistingServer: true` on `http://localhost:3000`, which collided with a pre-existing server process on `:3000` serving stale `.next` chunks.
- **Fix:** Configured `playwright.config.ts` to launch a dedicated `npm run start -- -p 3100` server (`reuseExistingServer: false` unless `PLAYWRIGHT_BASE_URL` is explicitly provided) and added `/dashboard/billing`, `/admin/revenue`, `/admin/subscriptions`, `/admin/trials`, and `/admin/payments` to `e2e/trackora.spec.ts`.

## Latest Execution (`npx playwright test --reporter=list`, 34.1s)

- `PASS`: `homepage renders Trackora brand and 4 core modules` (`1.4s`)
- `PASS`: `pricing page displays ₹2,000 + GST and ₹10,000 + GST (5 + 1 Year Free) with Antivirus` (`933ms`)
- `PASS`: `login, register, and forgot-password forms validate inputs cleanly` (`1.1s`)
- `PASS`: `dashboard workspace routes render without runtime errors` (`3.3s`) — includes `/dashboard/billing` and all `/admin/*` billing pages
- `PASS`: `desktop (1440px), tablet (768px), and mobile (390px) have no horizontal overflow` (`1.7s`)
- `SKIPPED`: `e2e/backend-journey.spec.ts` (`E2E_LIVE_BACKEND` not set)
