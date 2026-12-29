# TRACKORA — PHASE 21 SUPPLIER TAX PROFILE
- **Implementation:** `Invoice` extended (`V12`) with `supplierLegalName`, `supplierGstin`, `supplierAddress`, `supplierState`, `financialYear`, `sacCode` and `applySupplierSnapshot(...)`.
- **Configuration (`application.properties`):** `trackora.billing.company-legal-name` (`COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED`), `company-gstin`, `company-address`, `company-state`, `sac-code`.
- **Status:** `PARTIAL` — Supplier snapshot mechanism `PASS`; actual supplier GSTIN, registration status, and SAC code require owner/CA confirmation (`UNKNOWN` / not invented).
