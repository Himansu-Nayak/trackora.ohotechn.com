# TRACKORA — PHASE 22 ARCHITECTURE
- **Package:** `com.ohotech.trackora.trackora_api.store` (`entity`, `repository`, `service`, `controller`)
- **Separation of Domains:** Third-party software subscriptions (`software_subscriptions`) are strictly separate from Trackora SaaS subscriptions (`organisation_subscriptions`), preserving all SaaS 10-day trial, 3-day grace, `₹2,000 + GST`, and `₹10,000 + GST` (5+1) rules.
- **Webhook Routing:** `PaymentWebhookController` routes `sto_*` orders to `SoftwareStoreOrderService.processCashfreeWebhook` and `trk_*` orders to `BillingService.processCashfreeWebhook`.
