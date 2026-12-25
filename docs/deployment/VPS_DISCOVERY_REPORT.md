# TRACKORA — VPS Discovery Report (PHASE A — PASSED)

**Discovery Date:** 2026-12-25  
**Host:** `srv2000528` (`200.97.161.128`)

## 1. Verified Server Facts
- **OS:** Ubuntu `26.04.1 LTS (Resolute Raccoon)`, Kernel `7.0.0-38-generic`, `x86-64`, KVM.
- **Memory:** `15Gi` total, `3.8Gi` used, `11Gi` available (`Swap: 0B`).
- **Disk:** `/dev/sda1` `193G` total, `27G` used, `166G` available (`14%` used).
- **Firewall (`ufw`):** Active (`22/tcp`, `80/tcp`, `443/tcp` ALLOW IN; default deny incoming).
- **Runtimes:** Nginx `1.28.3`, Node.js `v20.20.2`, npm `10.8.2` (compatible with Next.js `16.5.3` `>=20.9.0`), OpenJDK `21.0.13.1`, Docker, PM2.

## 2. Existing Applications & Occupied Ports
- **OHOTECH:** `/opt/oho-tech` (`ohotech:ohotech`), PM2 `oho_tech`, Next.js on `*:3000`, Java API on `127.0.0.1:8080`. Baseline `https://ohotechn.com/` → `HTTP 200`.
- **HEROINE-EV:** `/opt/heroine-ev` (`root:heroine-deploy`), Next.js on `127.0.0.1:3003`, Java API on `127.0.0.1:8083`. Baseline `https://heroineev.com/` → `HTTP 200`.
- **MECT (Prod & Staging):** `/opt/mect`, `/opt/mect-staging`, Docker containers on `3001`, `3002`, `8081`, `8082`, `5433`.
- **PostgreSQL:** Native `127.0.0.1:5432` + Docker `127.0.0.1:5433`.
- **Nginx:** `/etc/nginx/sites-available` + `/etc/nginx/sites-enabled` (`ohotechn.com`, `api.ohotechn.com`, `heroineev.com`, `mect.org.in`, `staging.mect.org.in`).
- **SSL:** Let's Encrypt ECDSA certificates via Certbot (`/etc/letsencrypt/live/`).

## 3. Recommended Isolated Architecture for TRACKORA
- **Directory:** `/opt/trackora/frontend/{current,releases}`, `/opt/trackora/shared/`, `/opt/trackora/logs/`.
- **Service Account:** Dedicated `trackora` non-root user.
- **Process Manager:** Dedicated `systemd` unit (`trackora-frontend.service`) bound to `127.0.0.1:3100`.
- **Nginx:** Dedicated `/etc/nginx/sites-available/trackora.ohotechn.com` symlinked to `sites-enabled/` (zero edits to OHOTECH or HEROINE-EV).
