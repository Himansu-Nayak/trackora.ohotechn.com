# TRACKORA — PHASE 15.0 BASELINE AUDIT

**Branch:** `feature/saas-foundation`  
**Workspace:** `c:\Users\himan\OneDrive\Desktop\trackora.ohotechn.com`  
**Audit Date:** 2026-12-28

---

## 1. Existing Implementation Status

| Area | Current State | Verification Status | Phase 15 Gap |
|---|---|---|---|
| Pricing Plans (`V5`) | `PLAN_1Y` (₹2,000 + 18% GST, 1 yr, AV included) & `PLAN_5Y_1Y_FREE` (₹10,000 + 18% GST, 5+1=6 yrs, AV included) | Schema & seed in `V5` | Missing integer minor currency units (paise), explicit 365/2190-day duration column, and `TRIAL` lifecycle state |
| Free Trial Engine | Not implemented | Missing | No 10-day free trial auto-start on approval, no duplicate-trial prevention, no audited admin trial extension, no trial countdown/reminders |
| Subscription Lifecycle | `PENDING_PAYMENT`, `ACTIVE`, `EXPIRED`, `CANCELLED` in `V5` | Basic activation in `BillingService` | Missing `TRIAL`, `PAST_DUE`, `SUSPENDED`, `REFUNDED`, trial-to-paid scheduling, early-renewal extension, and state-transition audit trail |
| Entitlement Enforcement | Not enforced on module/CRM/workflow/doc controllers | Missing | No central `SubscriptionEntitlementService` guarding paid write APIs while preserving expired customer read/billing/invoice/export access |
| Payment Gateway | `PaymentWebhookController` HMAC verification + simulated payment in `BillingService` | MockMvc tested | No gateway-agnostic `PaymentGatewayAdapter` abstraction, no `idempotency_key`, no minor-unit amount verification, no live merchant keys (`BLOCKED`) |
| Invoices | `invoices` table in `V5` (`TRK-INV-...`) | Basic generation | Missing GSTIN, billing address, place of supply, CGST/SGST/IGST split, minor units (paise), immutable snapshot fields |
| Admin Revenue & Trial UI | `/dashboard/approvals`, `/dashboard/subscription` | Built | Missing `/admin/subscriptions`, `/admin/payments`, `/admin/trials`, `/admin/revenue`, and `/dashboard/billing` |
| Live Infrastructure | PostgreSQL 17 service running locally; no `DB_PASSWORD`, `RESEND_API_KEY`, gateway keys, or ClamAV configured | Offline tests pass (`70` passed, `2` skipped) | Live DB, live SMTP, live gateway, and live AV remain `BLOCKED` pending owner credentials |

---

## 2. Phase 15 Implementation Plan

1. **Database (`V10__phase15_commercial_saas.sql`):** Backward-compatible migration adding paise minor-unit columns, `TRIAL`/`PAST_DUE`/`SUSPENDED`/`REFUNDED` statuses, `trial_history`, `subscription_audit_logs`, `billing_notifications_sent` idempotency table, and GST invoice breakdown columns.
2. **Backend Services:**
   - `TrialService`: 10-day UTC trial auto-start upon `AdminApprovalController.approveOrganisation`, duplicate-trial protection, audited admin extension, and idempotent trial/expiry reminder scheduler.
   - `SubscriptionEntitlementService`: Central server-side entitlement and quota check allowing `TRIAL` and `ACTIVE` full access, while allowing `EXPIRED` customers billing/invoice/read/export access and blocking paid write operations with `402 Payment Required`.
   - `BillingService` + `PaymentGatewayAdapter`: Minor-unit integer arithmetic (`long` paise), trial-to-paid scheduling, early-renewal stacking, GST breakdown (CGST/SGST vs IGST), and gateway abstraction.
   - `AdminBillingController`: `PLATFORM_SUPER_ADMIN` endpoints for subscriptions, payments, trials, revenue metrics, refunds, and suspensions.
3. **Frontend & PWA:**
   - Customer `/dashboard/billing`, Admin `/admin/subscriptions`, `/admin/payments`, `/admin/trials`, `/admin/revenue`, updated `/pricing`, and safe `manifest.webmanifest`.
4. **Verification & Reports:** Unit/MockMvc tests, `tsc --noEmit`, `npm run lint`, `npm run build`, Playwright tests, secret scan, and Phase 15 reports.
