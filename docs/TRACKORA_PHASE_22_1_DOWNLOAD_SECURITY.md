# TRACKORA — PHASE 22.1 DOWNLOAD SECURITY
- **Status:** `PASS` (`SoftwareStoreServiceTest.shouldFailClosedWhenScannerUnconfiguredAndEnforceSingleUseDownloadToken` passed).
- **Controls Verified:**
  - Organisation ownership & non-revoked license assignment check.
  - Active, non-expired `SoftwareSubscription` check (`ACTIVE` and `expiresAt >= now`).
  - `PUBLISHED` installer & `CLEAN` malware scan check.
  - 15-minute TTL, single-use `SoftwareDownloadToken` (`usedAt` enforced), and path-traversal normalization (`normalize().startsWith(storageBaseDir)`).
