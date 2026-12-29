# TRACKORA — HOSTINGER DEPLOYMENT REPORT

**Date:** 2026-12-30  
**Target Host:** Hostinger KVM 4 VPS (`srv2000528`, `200.97.161.128`)

## 1. Live SSH Status
- **Check:** `ssh -o BatchMode=yes -o ConnectTimeout=5 trackora-vps "hostname; uptime"`
- **Result:** `BLOCKED` (`Permission denied (publickey,password)`, `exit 255`) — `C:\Users\himan\.ssh\trackora_hostinger_ed25519` requires an interactive passphrase.

## 2. Isolated Production Infrastructure Prepared (`infrastructure/`)
- `infrastructure/nginx/trackora.ohotechn.com.conf`: Isolated Nginx virtual host proxying `/` -> `127.0.0.1:3100` and `/api/` + `/actuator/health` -> `127.0.0.1:8084` (avoids OHOTECH on `8080`/`3000` and HEROINE-EV on `8083`/`3003`).
- `infrastructure/systemd/trackora-frontend.service` & `trackora-backend.service`: Isolated `systemd` units under non-root `trackora` user.
- `infrastructure/logrotate/trackora`: Daily log rotation (`14` days).
- `infrastructure/scripts/backup_postgres.sh` & `infrastructure/scripts/deploy_trackora.sh`: Atomic release + health check + automatic rollback.
