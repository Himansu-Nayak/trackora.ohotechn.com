# TRACKORA — Phase 9.0 Customer Relationship & Self-Service Portal Report

- **Organisation Self-Service:** Covered by `/dashboard/*` (`OrganisationManagementController`, `OnboardingController`, `BillingController`, `SupportTicketController`), strictly scoped to `principal.organisationId()`.
- **Lead-to-Customer Traceability:** `LeadManagementService.convertLead` retains original `Lead.id`, `leadCode`, and `lead_activities` while linking `organisationId`.
- **Status:** **PARTIAL** (tenant isolation unit-tested; live PostgreSQL E2E blocked by `DB_PASSWORD`).
