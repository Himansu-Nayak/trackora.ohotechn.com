# TRACKORA — PHASE 21 FINANCIAL ARCHITECTURE
- **Authoritative Entities:** `SubscriptionPlan`, `OrganisationSubscription`, `Invoice`, `PaymentRecord`, `PaymentWebhookEvent`, `FinancialNote` (`V12`), `DocumentSequence` (`V12`), `SubscriptionAuditLog`.
- **Services:** `BillingService`, `FinancialDocumentNumberService`, `FinancialOperationsService`, `PaymentReconciliationService`, `TrialService`, `SubscriptionEntitlementService`.
- **Controllers:** `BillingController` (`/api/v1/billing/**`), `AdminBillingController` (`/api/v1/admin/billing/**`), `PaymentWebhookController`.
