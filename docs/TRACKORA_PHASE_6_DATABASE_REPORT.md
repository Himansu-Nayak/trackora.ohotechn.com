# TRACKORA — Phase 6.0 Database Report

**Database Engine:** PostgreSQL 17  
**Migration Tool:** Flyway (`classpath:db/migration`)  
**Hibernate Mode:** `spring.jpa.hibernate.ddl-auto=validate`

## Migration History

| Version | File | Scope | Runtime Status |
|---|---|---|---|
| `V1` | `V1__init_extensions.sql` | `pgcrypto` extension | Verified previously |
| `V2` | `V2__identity_and_organisations.sql` | `organisations`, `users`, tenant ownership check | Pending `DB_PASSWORD` run |
| `V3` | `V3__core_modules.sql` | `departments`, `employees`, `devices`, `activity_records`, `policy_rules`, `security_incidents`, `analytics_snapshots` | Pending `DB_PASSWORD` run |
| `V4` | `V4__otp_approvals_and_leads.sql` | `PENDING_VERIFICATION` / `PENDING_APPROVAL` / `REJECTED` statuses, `email_otp_tokens`, `leads` | Pending `DB_PASSWORD` run |
| `V5` | `V5__phase6_security_crm_billing.sql` | `user_sessions`, `login_history`, `audit_logs`, `email_outbox`, `lead_activities`, `subscription_plans`, `organisation_subscriptions`, `invoices`, `payment_records`, extended `organisations` & `leads` | Pending `DB_PASSWORD` run |

## Monetary & Precision Standards
- All financial columns (`base_price_inr`, `gst_rate_pct`, `subtotal_inr`, `gst_amount_inr`, `total_inr`, `amount_inr`) use `NUMERIC(12,2)` / `NUMERIC(5,2)` mapped to Java `BigDecimal` with `RoundingMode.HALF_UP`.
