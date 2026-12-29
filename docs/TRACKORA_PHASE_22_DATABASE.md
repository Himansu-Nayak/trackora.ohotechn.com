# TRACKORA — PHASE 22 DATABASE
- **Forward-Only Migration:** `V14__phase22_software_store.sql`
- **15 Tables Created:** `software_distribution_authorizations`, `software_products`, `software_product_variants`, `software_subscription_plans`, `software_installers`, `software_license_import_batches`, `software_license_keys`, `software_orders`, `software_order_items`, `software_license_assignments`, `software_subscriptions`, `software_license_activations`, `software_download_tokens`, `software_license_deliveries`, `software_audit_events`.
- **Concurrency Control:** `SoftwareLicenseKeyRepository.lockNextAvailableKey` uses PostgreSQL `FOR UPDATE SKIP LOCKED`.
- **Live PostgreSQL Status:** `BLOCKED` (`DB_PASSWORD` unset in shell).
