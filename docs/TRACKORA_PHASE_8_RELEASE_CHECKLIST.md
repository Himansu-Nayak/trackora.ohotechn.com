# TRACKORA — Phase 8.0 Release Candidate Checklist

- [x] Frontend TypeScript (`tsc --noEmit`), ESLint, and Next.js production build (`39/39` routes)
- [x] Backend unit, security, rate-limit, GST, CRM, and webhook tests (`61/61` unit/MockMvc passing)
- [x] Playwright E2E framework & test suite configured (`frontend/playwright.config.ts`, `frontend/e2e/trackora.spec.ts`)
- [x] Backup & restore scripts with SHA256 verification (`scripts/backup-postgres.ps1`, `scripts/restore-postgres.ps1`)
- [ ] Live PostgreSQL `V1`–`V7` migration run (`DB_PASSWORD` required)
- [ ] Live SMTP delivery verification (`MAIL_HOST`, `MAIL_USERNAME`, `MAIL_PASSWORD` required)
- [ ] Production secrets set (`JWT_SECRET`, `COOKIE_SECURE=true`, `EXPOSE_DEV_OTP=false`, `BILLING_WEBHOOK_SECRET`)
- [ ] Owner approval for isolated Hostinger VPS deployment (preserving OHOTECH & HEROINE-EV)
