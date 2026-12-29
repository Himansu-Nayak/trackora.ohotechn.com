#!/usr/bin/env bash
set -euo pipefail

# Atomic Trackora release switcher with health check and automatic rollback.
# Usage: deploy_trackora.sh <release_id>

RELEASE_ID="${1:?Usage: deploy_trackora.sh <release_id>}"
FRONTEND_TARGET="/opt/trackora/frontend/releases/${RELEASE_ID}"
BACKEND_TARGET="/opt/trackora/backend/releases/${RELEASE_ID}"

PREV_FRONTEND="$(readlink -f /opt/trackora/frontend/current || true)"
PREV_BACKEND="$(readlink -f /opt/trackora/backend/current || true)"

rollback() {
  echo "Health check failed — rolling back Trackora services..."
  [ -n "${PREV_FRONTEND}" ] && ln -sfn "${PREV_FRONTEND}" /opt/trackora/frontend/current
  [ -n "${PREV_BACKEND}" ] && ln -sfn "${PREV_BACKEND}" /opt/trackora/backend/current
  sudo systemctl restart trackora-backend trackora-frontend
  exit 1
}

ln -sfn "${FRONTEND_TARGET}" /opt/trackora/frontend/current
ln -sfn "${BACKEND_TARGET}" /opt/trackora/backend/current

sudo systemctl restart trackora-backend trackora-frontend

for i in $(seq 1 20); do
  if curl -fsS http://127.0.0.1:8084/actuator/health >/dev/null && curl -fsS http://127.0.0.1:3100/ >/dev/null; then
    echo "Trackora release ${RELEASE_ID} healthy."
    exit 0
  fi
  sleep 3
done

rollback
