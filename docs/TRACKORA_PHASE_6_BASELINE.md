# TRACKORA — Phase 6.0 Baseline Discovery Report

**Date:** 2026-12-28  
**Repository:** `https://github.com/Himansu-Nayak/trackora.ohotechn.com.git`  
**Active Branch:** `feature/saas-foundation` (ahead of `origin/main` at `228b8aa`)  
**Scope:** Full inspection of Frontend (`frontend/`), Backend (`backend/trackora-api/`), and Database Migrations (`V1`–`V4`).

---

## 1. Existing Functionality (Verified in Source)

### Database (`backend/trackora-api/src/main/resources/db/migration/`)
- `V1__init_extensions.sql`: Enables `pgcrypto`.
- `V2__identity_and_organisations.sql`: Creates `organisations` and `users` with role/status/tenant-ownership constraints.
- `V3__core_modules.sql`: Creates `departments`, `employees`, `devices`, `activity_records`, `policy_rules`, `security_incidents`, `analytics_snapshots`.
- `V4__otp_approvals_and_leads.sql`: Extends org/user statuses (`PENDING_VERIFICATION`, `PENDING_APPROVAL`, `REJECTED`), creates `email_otp_tokens` and `leads`.

### Backend (`backend/trackora-api/`)
- **Registration & OTP:** `OrganisationRegistrationController`, `OrganisationRegistrationService`, `OtpService`, `EmailDeliveryService`. Captures a `Lead` on registration, creates `Organisation` + `ORG_ADMIN` `User` in `PENDING_VERIFICATION`, verifies 6-digit OTP (`REGISTRATION_VERIFY`) into `PENDING_APPROVAL`.
- **Auth & Security:** `AuthController` (`/login`, `/logout`, `/me`, `/forgot-password`, `/reset-password`), `AuthService`, `JwtTokenService` (HS256), `JwtAuthenticationFilter` (Bearer + `trackora_token` cookie), `SecurityConfig`.
- **Leads & Admin:** `PublicLeadController` (`POST /api/v1/leads`), `AdminApprovalController` (`GET /api/v1/admin/approvals`, `POST .../approve`, `POST .../reject`).
- **Tenant Modules:** `DirectoryController` (`/departments`, `/employees`, `/devices`) and `WorkspaceModulesController` (`/dashboard/summary`, `/modules/activity`, `/modules/controls`, `/modules/red-alert`, `/modules/analytics`).
- **Test Baseline:** `48` Maven tests (`47` unit/MockMvc tests passing, `1` `@Disabled` PostgreSQL integration test `TrackoraApiApplicationTests`).

### Frontend (`frontend/`)
- `38` Next.js 16.5.3 App Router static routes passing `tsc --noEmit`, `eslint`, and `next build`.
- Public marketing pages, 3D-elevated `/pricing` (`₹2,000 + GST / yr` and `₹10,000 + GST` for `5 + 1 Year Free`), `/register` (3-step OTP flow), `/login`, `/forgot-password`, `/contact` (wired to `/api/v1/leads`), and `/dashboard/*` (including `/dashboard/approvals`).

---

## 2. Missing Functionality (Phase 6.0 Gaps)

1. **Phase 1 — Advanced CRM Lead Management:**
   - Missing statuses (`ASSIGNED`, `FOLLOW_UP`, `QUALIFIED`, `CONVERTED`, `LOST`), validated state transitions, manual/automatic staff assignment, priority, follow-up scheduling & overdue detection, lead activity history & comments, duplicate detection, CSV import/export, search/filter/pagination, lost-lead reasons, and lead-to-organisation conversion.
2. **Phase 2 — Auth, Sessions & Approval Hardening:**
   - Missing server-side session revocation (`user_sessions` / `jti` tracking on logout), login history & suspicious login detection, OTP resend cooldown, admin rejection reason storage, approval/rejection email notifications, and `change-password` endpoint.
3. **Phase 3 — Organisation & Staff Management:**
   - Missing organisation profile/settings update APIs, staff invitations, staff activation/suspension/reactivation, and granular permission/role management.
4. **Phase 4 — Subscription, Billing & GST Engine:**
   - Missing `subscription_plans`, `organisation_subscriptions`, `invoices`, `payment_records` tables; `BigDecimal` GST calculations; plan activation/renewal/upgrade/downgrade; entitlement enforcement; and honest payment state tracking (`PENDING`, `SIMULATED`, `PAID`).
   - *Antivirus Note:* In-built antivirus is currently represented only in UI/pricing copy and `devices.security_status` / `security_incidents` schema; no live antivirus engine/agent binary is integrated yet.
5. **Phase 5–7 — Enterprise Admin Panel, Notification Outbox & Live Analytics:**
   - Missing `email_outbox` (queued/sent/failed + retry), `audit_logs` persistence, real DB-backed analytics/revenue/conversion endpoints, and dedicated `/dashboard/*` admin management UIs.

---

## 3. Security Weaknesses Identified

| Severity | Finding | Required Fix |
|---|---|---|
| **CRITICAL** | `AdminApprovalController.requireAdmin` allows `ORG_ADMIN` to view all organisations/leads across tenants and approve/reject other organisations. | Restrict platform-wide `/api/v1/admin/**` endpoints strictly to `PLATFORM_SUPER_ADMIN` (and platform staff roles), never `ORG_ADMIN`. |
| **HIGH** | `POST /api/v1/auth/logout` only clears the cookie; stateless JWT remains valid until expiry. | Add `user_sessions` table (`jti`, `revoked_at`) and validate active session in `JwtAuthenticationFilter`. |
| **HIGH** | `OtpService` lacks resend cooldown; `AuthController` and `PublicLeadController` lack rate limiting. | Enforce 60-second OTP resend cooldown and in-memory/bucket rate limiting on auth/OTP/lead endpoints. |
| **MEDIUM** | Missing persisted `audit_logs` for admin approvals, rejections, role changes, and password resets. | Add `audit_logs` table and `AuditLogService` called inside `@Transactional` business flows. |
| **MEDIUM** | `SecurityConfig` does not explicitly configure security headers (`X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`). | Configure HTTP security headers in `SecurityConfig`. |

---

## 4. Database & Integration Gaps & External Blockers

- **Local PostgreSQL (`trackora_db` / `trackora_app`):** `DB_PASSWORD` is not set in the environment, blocking live Flyway `V2`–`V4` execution and `@SpringBootTest` DB integration tests until supplied by the owner.
- **SMTP (`MAIL_HOST`):** Not configured locally; `EmailDeliveryService` logs/previews OTPs in dev mode and cannot send real external emails without SMTP credentials.
- **Frontend Dashboard Data:** `/dashboard/employees`, `/dashboard/policies`, `/dashboard/security`, `/dashboard/analytics`, `/dashboard/subscription`, and `/dashboard/audit-logs` still display local demo fixtures rather than live backend API data.

---

## 5. Recommended Implementation Sequence

1. **Security & Migration Foundation (`V5__phase6_security_crm_billing.sql`):** Fix `PLATFORM_SUPER_ADMIN` isolation, add `user_sessions`, `audit_logs`, `email_outbox`, extended `leads` + `lead_activities`, and `subscription_plans` / `organisation_subscriptions` / `invoices` / `payment_records`.
2. **Phase 2 & 6 (Auth Session Revocation, Rejection Reasons, Change Password, Audit & Email Outbox):** Harden auth, OTP cooldown, and async/tracked email notifications.
3. **Phase 1 (Advanced CRM Lead Management):** Full lead lifecycle, assignment, follow-ups, comments, duplicate check, CSV import/export, search/pagination, and conversion.
4. **Phase 3, 4 & 7 (Staff, Subscription/GST Engine & Real DB Analytics):** Decimal-safe GST billing, staff management, and real DB analytics.
5. **Phase 5 & 8 (Frontend Admin Panel & Live API Integration):** Connect all `/dashboard/*` pages to real backend APIs with clean enterprise UX.
6. **Phase 9 & 10 (Security, Unit/MockMvc Tests & Frontend Build/QA):** Verify all automated tests and produce Phase 6.0 reports.
