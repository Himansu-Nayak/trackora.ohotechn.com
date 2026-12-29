# TRACKORA — PHASE 22.3 INSTALLER SECURITY

**Status:** `PARTIAL` (Fail-closed scanner & single-use download tokens `PASS` in unit tests; live AV/ClamAV engine `BLOCKED`)

---

## 1. Verified Behavior

- `SoftwareStoreServiceTest.shouldFailClosedWhenScannerUnconfiguredAndEnforceSingleUseDownloadToken` (`PASS`):
  - `UnconfiguredFailClosedInstallerScanner` blocks publishing/download when no malware scanner is configured.
  - Single-use download tokens are invalidated after first use and rejected on replay.
- `SoftwareStoreReadinessService` reports `malwareScannerConfigured=false` whenever `UnconfiguredFailClosedInstallerScanner` is active.

## 2. External Blocker

- `clamscan` / external AV binary is `MISSING` on the local machine, and no signed MSI/installer binaries are present in private storage.
