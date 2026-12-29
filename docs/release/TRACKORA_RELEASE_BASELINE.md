# TRACKORA — RELEASE BASELINE

**Date:** 2026-12-30  
**Repository:** `https://github.com/Himansu-Nayak/trackora.ohotechn.com.git`

## 1. Git Branch & Working Tree Baseline
- **Active branch:** `feature/saas-foundation`
- **Remote `origin/main`:** `228b8aa82c4276ea946257cef1666c32b1a79c85`
- **Remote `origin/feature/saas-foundation`:** `228b8aa82c4276ea946257cef1666c32b1a79c85`
- **Open Pull Requests:** None (`0`)
- **Existing GitHub Actions Workflows:** None (`.github/workflows` absent prior to this release cycle)
- **Local Working Tree:** 486 modified/untracked entries comprising Phases 6–24, Software Store, Financial Ops, Performance Optimization, and Trackora Alert branding transformation.

## 2. Hostinger VPS Baseline (`srv2000528` / `200.97.161.128`)
- **Non-interactive SSH (`ssh -o BatchMode=yes trackora-vps`):** Returned `Permission denied (publickey,password)` (`exit 255`) because `C:\Users\himan\.ssh\trackora_hostinger_ed25519` requires an interactive passphrase.
- **Documented Server Topology (`docs/deployment/VPS_DISCOVERY_REPORT.md`):**
  - Ubuntu `26.04.1 LTS`, Nginx `1.28.3`, Node.js `v20.20.2`, OpenJDK `21.0.13.1`, PostgreSQL `127.0.0.1:5432`.
  - Occupied ports: OHOTECH (`*:3000`, `127.0.0.1:8080`), HEROINE-EV (`127.0.0.1:3003`, `127.0.0.1:8083`), MECT (`3001`, `3002`, `8081`, `8082`, `5433`).
  - Allocated isolated Trackora ports: Frontend `127.0.0.1:3100`, Backend `127.0.0.1:8084`.
