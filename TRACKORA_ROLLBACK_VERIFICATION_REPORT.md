# TRACKORA — ROLLBACK VERIFICATION REPORT

**Date:** 2026-12-30

## 1. Rollback Mechanisms Prepared
- **Application Release Rollback (`infrastructure/scripts/deploy_trackora.sh`):** Captures `PREV_FRONTEND` and `PREV_BACKEND` symlink targets before switching `/opt/trackora/{frontend,backend}/current`; if `http://127.0.0.1:8084/actuator/health` or `http://127.0.0.1:3100/` fails post-restart checks, automatically restores both symlinks and restarts only `trackora-backend` and `trackora-frontend` (leaving `OHOTECH` and `HEROINE-EV` untouched).
- **Database Backup & Restore (`infrastructure/scripts/backup_postgres.sh`):** Creates timestamped custom-format `pg_dump` backups with SHA-256 checksums prior to migration/deployment.
- **Live VPS Rollback Execution:** `BLOCKED` pending interactive SSH access to `trackora-vps`.
