# TRACKORA — Phase 6.0 API Documentation

Base URL (local): `http://localhost:8080/api/v1`

## Public Endpoints
- `POST /organisations/register` — Captures lead, provisions `PENDING_VERIFICATION` org + admin, sends 6-digit email OTP.
- `POST /organisations/verify-otp` — Verifies 6-digit OTP and transitions org/user/lead to `PENDING_APPROVAL`.
- `POST /organisations/resend-otp` — Re-issues 6-digit OTP (60s cooldown enforced).
- `POST /auth/login` — Authenticates active & approved users, creates `user_sessions` record, issues HS256 JWT + `HttpOnly` cookie.
- `POST /auth/logout` — Revokes active `user_sessions` record server-side and clears auth cookie.
- `POST /auth/forgot-password` & `POST /auth/reset-password` — 6-digit OTP password recovery; revokes all prior sessions on reset.
- `POST /leads` — Public inquiry & pricing lead capture.
- `GET /billing/plans` — Lists active subscription plans (`PLAN_1Y`, `PLAN_5Y_1Y_FREE`).

## Authenticated Tenant Endpoints
- `GET /auth/me`, `POST /auth/change-password`
- `GET /dashboard/summary`
- `GET/POST /directory/departments`, `/employees`, `/devices`
- `GET/POST /modules/activity`, `/modules/controls`, `/modules/controls/{id}/toggle`, `/modules/red-alert`, `/modules/red-alert/{id}/status`, `/modules/analytics`
- `GET/PATCH /organisation/profile`, `GET /organisation/staff`, `POST /organisation/staff/invite`, `PATCH /organisation/staff/{userId}/status`
- `GET/POST /billing/subscriptions`, `GET /billing/invoices`, `GET /billing/payments`, `POST /billing/payments/record`

## Platform Admin & CRM Endpoints
- `GET /admin/approvals`, `POST /admin/approvals/{orgId}/approve`, `POST /admin/approvals/{orgId}/reject` (`PLATFORM_SUPER_ADMIN` only)
- `GET /admin/analytics`, `/admin/audit-logs`, `/admin/emails`, `/admin/security-events` (`PLATFORM_SUPER_ADMIN` only)
- `GET /crm/leads`, `GET /crm/leads/export`, `POST /crm/leads/{id}/assign`, `PATCH /crm/leads/{id}`, `POST /crm/leads/{id}/comments`, `GET /crm/leads/{id}/activities`, `POST /crm/leads/{id}/convert` (`PLATFORM_SUPER_ADMIN` / `SALES_MANAGER` / `SALES_EXECUTIVE` / `SUPPORT`)
