# TRACKORA — PHASE 22.1 TEST REPORT
- **Backend (`.\mvnw.cmd test`, `task-3335`):** `Tests run: 134, Failures: 0, Errors: 0, Skipped: 6` (`BUILD SUCCESS`; `128` passed, including `SoftwareStoreServiceTest` `8/8`; `6` DB tests skipped because `DB_PASSWORD` is unset).
- **Frontend (`task-3329`):**
  - `npx tsc --noEmit`: `PASS` (`0` errors)
  - `npm run lint`: `PASS` (`0` errors)
  - `npm run build`: `PASS` (`49/49` static routes)
  - `npx playwright test --reporter=list`: `5 passed`, `2 skipped` (`34.0s`; `e2e\backend-journey.spec.ts` skipped because `E2E_LIVE_BACKEND` is unset)
- **Secret Scan (`.\scripts\scan_secrets.ps1`):** `PASS` (`0` secrets detected)
