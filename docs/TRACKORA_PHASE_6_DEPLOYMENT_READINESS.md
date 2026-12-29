# TRACKORA — Phase 6.0 Deployment Readiness

## Status Summary
- **Frontend (`frontend/`):** Build, TypeScript, and ESLint verified locally; ready for isolated Hostinger VPS deployment on `127.0.0.1:3100` behind Nginx.
- **Backend (`backend/trackora-api/`):** Compiles cleanly and unit/MockMvc tests pass. **BLOCKED for production release** until:
  1. `DB_PASSWORD` is supplied and `V2`–`V5` Flyway migrations + `TrackoraApiApplicationTests` (`ddl-auto=validate`) pass against PostgreSQL 17.
  2. Production `JWT_SECRET` (≥32 bytes), `COOKIE_SECURE=true`, `EXPOSE_DEV_OTP=false`, and SMTP credentials (`MAIL_HOST`, `MAIL_USERNAME`, `MAIL_PASSWORD`) are configured.
  3. An initial `PLATFORM_SUPER_ADMIN` account is provisioned in PostgreSQL.
- **Antivirus Capability Disclosure:** In-built Antivirus is currently modeled in pricing plans (`antivirus_included = true`) and `devices` / `security_incidents` tables; live endpoint antivirus engine/signature updates are not yet integrated.
