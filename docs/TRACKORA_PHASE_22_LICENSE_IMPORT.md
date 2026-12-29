# TRACKORA — PHASE 22 LICENSE IMPORT
- **Implementation:** `SoftwareLicenseImportService` (`POST /api/v1/admin/software/imports/csv`) + `AdminSoftwareStoreController`.
- **Features:** Dry-run preview (`confirmCommit=false`) and confirmed import (`confirmCommit=true`), in-file & DB HMAC duplicate detection, formula-injection (`=`, `+`, `@`) rejection, unmapped product/plan quarantine (`QUARANTINED`), and masked-only preview rows.
- **Expected Workbook (`Trackora 1150 License Keys.xlsx`):** Not yet supplied; real imported count is reported dynamically.
