# TRACKORA — SOFTWARE ASSET INVENTORY

**Inspection Mode:** Read-Only (verified backup only)  
**Backup Location:** `C:\Users\himan\AppData\Local\TrackoraPrivate\SoftwareIntake\2026-12-29-verified-214204`  
**Date:** 2026-12-29  
**Overall Status:** `PARTIAL` (All 7 backup files present and SHA-256 verified; Authenticode signing missing and workbook lacks product/plan mapping columns)

---

## 1. Verified File Inventory (7 Files)

| File Name | Size (Bytes) | SHA-256 | Inspection Status |
|---|---:|---|---|
| `Trackora 1150 License Keys.xlsx` | `25,618` | `4A4272922ECFDA553E606E174141B150B2C06BEDAC4C74846C310B717631A361` | `PARTIAL` (1,150 unique 8-char keys; no product/plan columns) |
| `TRACKORA Installation Process.docx` | `11,993` | `AD0D0C69E519D37F4168587CC8A742372677F39736E11184EE728CBCA76A15B7` | `PARTIAL` (3-step install guide; missing system reqs/validity/support) |
| `TRACKORA Marketing Snaps.rar` | `1,284,554` | `6E005FF3817063FD332F9889E9BA496A039F491C101C9C55E2E946FF7EBD8C35` | `PASS` (9 PNG screenshots listed safely, not extracted) |
| `TRACKORA_ for_Uploading.msi` | `106,937,316` | `E25856F8A276C7893CD75B8E839F4CF6A80A6EB7E13981A34162BA6068183EA8` | `PARTIAL` (Valid MSI + Defender clean; `NotSigned`) |
| `TRACKORA_for_Sharing.msi` | `106,937,316` | `E25856F8A276C7893CD75B8E839F4CF6A80A6EB7E13981A34162BA6068183EA8` | `PARTIAL` (Valid MSI + Defender clean; `NotSigned`) |
| `TRACKORA_for_Transfer.msi` | `106,937,316` | `E25856F8A276C7893CD75B8E839F4CF6A80A6EB7E13981A34162BA6068183EA8` | `PARTIAL` (Valid MSI + Defender clean; `NotSigned`) |
| `TRACKORA_Main_Installable.msi` | `106,937,316` | `E25856F8A276C7893CD75B8E839F4CF6A80A6EB7E13981A34162BA6068183EA8` | `PARTIAL` (Valid MSI + Defender clean; `NotSigned`) |

---

## 2. Supplier Asset Integration Implementation Status

- **Draft Product:** `SupplierAssetIntakeService.ensureTrackoraDraftProduct` creates `TRACKORA-DESKTOP` (`salesStatus = DRAFT`, never published).
- **Installer Deduplication & Manual Review:** `V16__phase22_8_installer_manual_review_and_aliases.sql`, `SoftwareInstaller`, and `SoftwareInstallerService` deduplicate identical `sha256_checksum` uploads (storing 1 canonical binary, preserving all 4 filenames in `filename_aliases`, recording `NO_THREATS_DETECTED` + `NotSigned` -> `MANUAL_REVIEW`).
- **Unmapped License Quarantine:** `SupplierAssetIntakeService.importUnmappedKeysQuarantined` requires explicit owner confirmation (`ownerConfirmed = true`) and keeps unmapped keys quarantined (`0` `AVAILABLE`, no plaintext keys logged or displayed).
- **Dashboards:** `/admin/software` displays Supplier Asset Review (`filenameAliases`, `sha256Checksum`, `signatureStatus`, `malwareScanStatus`, `approvalStatus`) and Inventory Mapping Status (`UNMAPPED / QUARANTINED`); `/dashboard/software` keeps checkout and public downloads disabled while products remain `DRAFT`.
- **Verification:** `SoftwareStoreServiceTest` (`17/17` `PASS`), `.\mvnw.cmd test` (`143` run, `137` passed, `0` failures, `6` DB-skipped), `tsc`/`eslint`/`next build` (`49/49`), Playwright (`5` passed, `2` skipped), `scan_secrets.ps1` (`0` secrets).
