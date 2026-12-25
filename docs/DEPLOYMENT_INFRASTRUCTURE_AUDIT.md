# TRACKORA — Deployment Infrastructure Audit (PHASE 01 — Read-Only)

**Audit Date:** 2026-12-25  
**Target Hostname:** `trackora.ohotechn.com`  
**Existing Hosted Projects:** `OHOTECH`, `HEROINE-EV`  
**Boundary:** Read-only audit. Zero VPS, DNS, Nginx, firewall, database, or backend changes were made.

---

## 1. Verified Local & Public DNS State

| Item | Status | Observed Evidence |
|---|---|---|
| GitHub Remote | **VERIFIED** | `origin https://github.com/Himansu-Nayak/trackora.ohotechn.com.git` |
| GitHub `main` Branch | **BLOCKER FOR GIT DEPLOY** | `origin/main` only contains `b2e7bf3 first commit` (README-only). `.gitignore`, `frontend/`, `backend/`, `docs/`, `package.json`, `package-lock.json` are currently untracked locally (`??`). |
| Public DNS (`ohotechn.com` A) | **VERIFIED** | `200.97.161.128` (`TTL 300`) |
| Public DNS (`trackora.ohotechn.com` A) | **VERIFIED** | `200.97.161.128` (`TTL 1`) — must still be confirmed against the VPS's actual public IPv4 before issuing SSL. |
| Local SSH Keys (`~/.ssh/`) | **MISSING `trackora_hostinger_ed25519`** | `trackora_hostinger_ed25519`, `trackora_hostinger_ed25519.pub`, and `C:\Users\himan\.ssh\config` (`trackora-vps`) do not exist. `ssh trackora-vps` failed with `Could not resolve hostname trackora-vps: No such host is known.` |

---

## 2. VPS Inspection State (A–G)

Direct SSH access to the Hostinger VPS was not executed from this local Windows session (no SSH host/username configured in `~/.ssh/config`). All VPS-side items below are **NOT TESTED / PENDING OWNER VPS OUTPUT**:

- **A. Operating System:** Linux distribution, kernel, architecture, hostname, timezone — *Pending VPS output.*
- **B. Hardware & Capacity:** CPU, RAM, swap, disk, inodes — *Pending VPS output.*
- **C. Network & Firewall:** Public IPv4/IPv6, listening TCP/UDP ports (`ss -tulnp`), UFW/iptables — *Pending VPS output.*
- **D. Application Services:** Nginx, Docker/Compose, PM2, Node.js, npm, Java, systemd units — *Pending VPS output.*
- **E. Web Server & SSL:** Active Nginx `sites-enabled`/`conf.d`, `server_name`s, upstreams, Certbot certificates, logs — *Pending VPS output.*
- **F. Domain Inventory:** `ohotechn.com` and `HEROINE-EV` exact proxy/port mappings — *Pending VPS output.*
- **G. Directory & Service Accounts:** Existing deployment directories, users, backup conventions — *Pending VPS output.*

---

## 3. Read-Only VPS Inspection Script (Run via Hostinger Terminal or SSH)

Run these **read-only** commands on your Hostinger VPS and paste the output (redact any secrets if present):

```bash
echo "=== A. OS ==="
cat /etc/os-release
uname -a
hostnamectl
timedatectl

echo "=== B. HARDWARE ==="
nproc
free -h
df -h
df -i

echo "=== C. NETWORK & FIREWALL ==="
curl -4 -s https://ifconfig.me; echo ""
ss -tulnp
sudo ufw status verbose 2>/dev/null || sudo iptables -L -n 2>/dev/null

echo "=== D. SERVICES & RUNTIMES ==="
nginx -v 2>&1
node -v 2>/dev/null || echo "node: not installed"
npm -v 2>/dev/null || echo "npm: not installed"
java -version 2>&1 || echo "java: not installed"
docker --version 2>/dev/null || echo "docker: not installed"
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" 2>/dev/null
pm2 list 2>/dev/null || echo "pm2: not installed"
systemctl list-units --type=service --state=running --no-pager | head -n 40

echo "=== E. NGINX & SSL ==="
ls -la /etc/nginx/sites-enabled /etc/nginx/conf.d 2>/dev/null
sudo nginx -t
sudo grep -rn "server_name\|proxy_pass\|listen " /etc/nginx/sites-enabled /etc/nginx/conf.d 2>/dev/null
sudo certbot certificates 2>/dev/null || echo "certbot: not found"

echo "=== G. DEPLOY DIRECTORIES ==="
ls -la /opt /var/www 2>/dev/null
```

---

## 4. Preliminary Isolated Architecture Recommendation (Subject to VPS Audit)

- **Deployment Directory:** `/opt/trackora/frontend/{current,releases}` owned by a dedicated `trackora` system user (never inside OHOTECH or HEROINE-EV directories).
- **Internal Binding:** Bind Next.js (`next start`) to `127.0.0.1:<VERIFIED_FREE_PORT>` (e.g. `3100`, only if `ss -tulnp` confirms it is free).
- **Nginx Virtual Host:** Dedicated config file for `trackora.ohotechn.com` (never modifying OHOTECH or HEROINE-EV server blocks), validated with `sudo nginx -t` and reloaded gracefully after owner approval.
- **Backend & Database:** Remain **NOT DEPLOYED** until backend Phase 5–7 and production readiness gates are verified.
