# TRACKORA — Operations Runbook (Draft — PHASE L)

*(Exact service names, ports, and paths will be finalized after PHASE A VPS Discovery.)*

## Planned Isolation Defaults (Subject to VPS Verification)
- **Root:** `/opt/trackora/frontend/{current,releases}`
- **Service Account:** `trackora` (non-root)
- **Bind Address:** `127.0.0.1:<VERIFIED_FREE_PORT>` (never exposed publicly)
- **Nginx Config:** Dedicated virtual host for `trackora.ohotechn.com`

## Standard Verification Commands (To Be Finalized Post-Deploy)
- Service status: `sudo systemctl status trackora-frontend`
- Service logs: `sudo journalctl -u trackora-frontend -n 100 --no-pager`
- Nginx syntax check: `sudo nginx -t`
- Graceful Nginx reload: `sudo systemctl reload nginx`
- SSL check: `sudo certbot certificates`
- Local health check: `curl -I http://127.0.0.1:<VERIFIED_FREE_PORT>/`
- Public HTTPS check: `curl -I https://trackora.ohotechn.com/`
