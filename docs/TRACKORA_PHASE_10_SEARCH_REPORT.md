# TRACKORA — Phase 10.0 Global Search Report

- **Implementation:** `GlobalSearchController` (`GET /api/v1/search?q=...`) scoped strictly to `principal.organisationId()` for customer roles (`EMPLOYEE`, `SUPPORT_TICKET`, `DOCUMENT`) and allowing `LEAD` search only for `PLATFORM_SUPER_ADMIN`/`SALES_*`.
- **Verification:** `GlobalSearchControllerTest` (`1/1` PASS) — verifies customer `ORG_ADMIN` never queries `LeadRepository`.
- **Status:** **PASS** (authorization & isolation unit-tested).
