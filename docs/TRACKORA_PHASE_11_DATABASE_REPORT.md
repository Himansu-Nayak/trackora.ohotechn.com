# TRACKORA — Phase 11.0 Database & Flyway Report

**Status:** **BLOCKED** (for live PostgreSQL 17 runtime execution; `DB_PASSWORD` not configured in shell environment).

## Verified Static Schema (`V1`–`V9`)
- Sequential Flyway ordering verified: `V1` (`pgcrypto`) → `V2` (`organisations`, `users`) → `V3` (`departments`, `employees`, `devices`, `activity_records`, `policy_rules`, `security_incidents`, `analytics_snapshots`) → `V4` (`email_otp_tokens`, `leads`, approval statuses) → `V5` (`user_sessions`, `login_history`, `audit_logs`, `email_outbox`, `lead_activities`, `subscription_plans`, `organisation_subscriptions`, `invoices`, `payment_records`) → `V6` (`onboarding_progress`, `support_tickets`, `support_ticket_messages`) → `V7` (support SLA + `payment_webhook_events`) → `V8` (`campaigns`, `staff_tasks`, lead scoring/merge) → `V9` (`workflow_rules`, `workflow_executions`, `documents`, `in_app_notifications`, `notification_preferences`).
- `TrackoraApiApplicationTests` remains `@Disabled` until `DB_PASSWORD` is supplied.
