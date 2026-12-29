# TRACKORA — PHASE 22 TEST REPORT

## Backend (`.\mvnw.cmd test`, `task-3288`)
- **Result:** `Tests run: 131, Failures: 0, Errors: 0, Skipped: 6` (`BUILD SUCCESS` in `02:33 min`)
- **Passed (`125/125` non-DB unit & controller tests):**
  - `SoftwareStoreServiceTest`: `5/5` passed (AES-256-GCM encryption/HMAC/fail-closed, distribution authorization publication gate, CSV dry-run/commit/duplicate/formula-rejection/quarantine, out-of-stock paid order + cross-tenant key reveal rejection, MSI binary header validation)
  - All Phase 1–21.3 unit & controller tests (`120/120` passed)
- **Skipped (`6`, `DB_PASSWORD` unset):**
  - `TrackoraApiApplicationTests`: `1` skipped
  - `TrackoraPostgresIntegrationTest`: `5` skipped

## Frontend & Playwright (`task-3256`)
- `npx tsc --noEmit`: `PASS` (`0` errors)
- `npm run lint`: `PASS` (`0` errors)
- `npm run build`: `PASS` (`49/49` static routes, including `/dashboard/software` and `/admin/software`)
- `npx playwright test --reporter=list`: `5 passed`, `2 skipped` (`34.5s`)
  - `e2e\trackora.spec.ts`: `5/5` passed (including `/dashboard/software` and `/admin/software`)
  - `e2e\backend-journey.spec.ts`: `2/2` skipped (`E2E_LIVE_BACKEND` unset)

## Secret Scan (`.\scripts\scan_secrets.ps1`)
- `PASS` (`0` secrets detected)
