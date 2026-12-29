# TRACKORA — PHASE 22.1 BASELINE
- **Branch:** `feature/saas-foundation`
- **Previous Baseline:** Phase 22 (`131` backend tests: `125` passed, `6` skipped; `49/49` Next.js routes; `5` Playwright passed / `2` skipped; `0` secrets).
- **Phase 22.1 Remediation Targets:**
  1. Secure `.xlsx` OOXML import (`SoftwareLicenseImportService.importXlsxBytes`).
  2. Fail-closed license email delivery (`SoftwareStoreOrderService.dispatchLicenseEmail` + `retryDelivery`).
  3. Malware & Authenticode scanner abstraction (`InstallerSecurityScanner`, `UnconfiguredFailClosedInstallerScanner`, `V15`).
  4. Active subscription + non-revoked assignment check on installer download tokens.
