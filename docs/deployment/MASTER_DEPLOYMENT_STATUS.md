# TRACKORA — Master Deployment Status

**Last Updated:** 2026-12-25  
**Target URL:** `https://trackora.ohotechn.com`

## Task Register

| Phase | Task | Status | Evidence / Blocker |
|---|---|---|---|
| PHASE A | Read-only VPS discovery (`srv2000528` / `200.97.161.128`) | **PASSED** | `docs/deployment/VPS_DISCOVERY_REPORT.md` (`11Gi` RAM free, `166G` disk free, Node `v20.20.2`, Nginx `1.28.3`, `3100` & `8084` free) |
| PHASE B | Local project & Git release audit | **PASSED** | `tsc` (`0`), `eslint` (`0`), `next build` (`36/36`). `origin/main` is README-only (`b2e7bf3`), so release tarball upload is proposed. |
| PHASE C | Frontend production readiness | **PASSED** | `0` hardcoded `localhost`, `0` secrets, `36/36` routes, live Chrome QA passed |
| PHASE D | DNS verification (`trackora.ohotechn.com`) | **PASSED** | `trackora.ohotechn.com` A record resolves to `200.97.161.128` |
| PHASE E/F/G/J | Create `trackora` user, `/opt/trackora`, `trackora-frontend.service` (`127.0.0.1:3100`), Nginx vhost, Certbot SSL | **NEEDS OWNER APPROVAL** | Ready for owner sign-off on exact deployment proposal |
| PHASE H | Backend production-readiness gate | **BLOCKED** | `V2` runtime, tenant isolation, and auth not yet verified (deploying frontend-only first) |
| PHASE K | Production acceptance & OHOTECH/HEROINE-EV regression | **NOT STARTED** | Baseline recorded (`ohotechn.com` `200`, `heroineev.com` `200`) |
| PHASE L | Operations & Rollback | **IN PROGRESS** | `OPERATIONS_RUNBOOK.md` & `ROLLBACK_REPORT.md` drafted |
