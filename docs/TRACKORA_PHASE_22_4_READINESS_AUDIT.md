# TRACKORA — PHASE 22.4 READINESS ENDPOINT AUDIT

**Endpoint:** `GET /api/v1/admin/software/readiness`  
**Status:** `PASS`

---

## 1. Phase 22.4 Enhancements

Updated `SoftwareStoreReadinessService` and `AdminSoftwareStoreController`:
- Distinguishes `DependencyState`: `CONFIGURED`, `UNCONFIGURED`, `UNAVAILABLE`, `INVALID`, `PENDING_VERIFICATION`.
- Reports `dependencies` map covering:
  - `encryption` (live AES-256-GCM round-trip self-test, not just env-var presence)
  - `hmac` (live `v<N>:<64-hex>` format self-test)
  - `database` (live `DataSource` `SELECT 1` ping)
  - `paymentSandbox` (Cashfree configuration + live checkout safety gate)
  - `emailProvider` (`RESEND_API_KEY` / `MAIL_HOST`)
  - `privateStorage` (verifies `Files.isDirectory && Files.isWritable` instead of non-blank path alone)
  - `malwareScanner` (`UnconfiguredFailClosedInstallerScanner` -> `UNAVAILABLE`)
  - `installerApproval` (checks `APPROVED` + `CLEAN` installers vs `PENDING_VERIFICATION`)
  - `vendorActivation` (`supportsRemoteRevocation()`)
  - `licenseInventory` (`countByStatus("AVAILABLE")`)
- Never exposes secret values.
- Authorization enforced: `SoftwareStoreServiceTest.shouldEnforcePlatformSuperAdminAuthorizationOnReadinessEndpoint` (`PASS`) verifies `null` and `UserRole.ORG_ADMIN` throw `UnauthorizedException`, while `UserRole.PLATFORM_SUPER_ADMIN` succeeds.
