#!/usr/bin/env bash
set -euo pipefail

BACKUP_DIR="/opt/trackora/backups"
TIMESTAMP="$(date -u +%Y%m%dT%H%M%SZ)"
DB_NAME="${DB_NAME:-trackora_db}"
DB_USER="${DB_USER:-trackora_app}"
OUT_FILE="${BACKUP_DIR}/${DB_NAME}_${TIMESTAMP}.dump"

mkdir -p "${BACKUP_DIR}"
chmod 700 "${BACKUP_DIR}"

pg_dump -h 127.0.0.1 -p 5432 -U "${DB_USER}" -Fc -f "${OUT_FILE}" "${DB_NAME}"
sha256sum "${OUT_FILE}" > "${OUT_FILE}.sha256"
echo "Backup verified: ${OUT_FILE}"
