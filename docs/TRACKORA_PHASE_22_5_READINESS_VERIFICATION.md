# TRACKORA — PHASE 22.5 READINESS VERIFICATION

**Endpoint:** `GET /api/v1/admin/software/readiness`  
**Status:** `PASS`

---

## 1. Configuration Presence vs. Operational Verification

`SoftwareStoreReadinessService` distinguishes live-verified checks from configuration presence alone:
- `encryption` (`CONFIGURED` only after live AES-256-GCM encrypt/decrypt round-trip self-test; `UNCONFIGURED` when unset; `INVALID` on failure)
- `hmac` (`CONFIGURED` only after live `v<N>:<64-hex>` self-test)
- `database` (`CONFIGURED` only after live `DataSource` `SELECT 1` ping; `UNAVAILABLE` on failure)
- `paymentSandbox` (`PENDING_VERIFICATION` when credentials present without live order probe; `UNCONFIGURED` when unset)
- `emailProvider` (`PENDING_VERIFICATION` when `RESEND_API_KEY` / `MAIL_HOST` present without live send verification; `UNCONFIGURED` when unset)
- `privateStorage` (`PENDING_VERIFICATION` when local directory is writable but production private object storage is unverified; `UNAVAILABLE` when directory missing/unwritable)
- `malwareScanner` (`UNAVAILABLE` when `UnconfiguredFailClosedInstallerScanner` is active)
- `installerApproval` (`CONFIGURED` if `APPROVED`+`CLEAN` installers exist; `PENDING_VERIFICATION` if pending; `UNCONFIGURED` if empty)
- `vendorActivation` (`CONFIGURED` if `supportsRemoteRevocation()`, else `UNCONFIGURED`)
- `licenseInventory` (`CONFIGURED` if `AVAILABLE` keys > 0, else `UNCONFIGURED`)

RBAC enforced (`shouldEnforcePlatformSuperAdminAuthorizationOnReadinessEndpoint` `PASS`).
