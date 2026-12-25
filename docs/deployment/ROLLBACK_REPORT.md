# TRACKORA — Trackora-Only Rollback Plan (PHASE J/L)

## Scope
Rollback affects **ONLY** Trackora resources (`trackora-frontend`, Trackora Nginx virtual host, and `/opt/trackora/`). Never stop or modify `OHOTECH` or `HEROINE-EV` services, directories, DNS records, or SSL certificates.

## Procedure (Once Deployed)
1. **Disable Trackora Nginx site** (without touching OHOTECH or HEROINE-EV configs) and validate:
   - Remove/unlink only the Trackora Nginx site config, run `sudo nginx -t`, and `sudo systemctl reload nginx`.
2. **Stop only the Trackora service:**
   - `sudo systemctl stop trackora-frontend`
3. **Restore previous Trackora release** (if rolling back to a prior release in `/opt/trackora/frontend/releases/`):
   - Point `/opt/trackora/frontend/current` symlink to the previous verified release directory, restart `trackora-frontend`, and re-enable the backed-up Trackora Nginx config after `sudo nginx -t`.
4. **Verify existing projects:**
   - Confirm `OHOTECH` and `HEROINE-EV` return HTTP 200 over HTTPS.
