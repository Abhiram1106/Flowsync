#!/usr/bin/env bash
set -euo pipefail
: "${FLOWSYNC_SMOKE_URL:?Set FLOWSYNC_SMOKE_URL to the HTTPS installation origin}"
case "$FLOWSYNC_SMOKE_URL" in https://*) ;; *) echo "HTTPS is required" >&2; exit 1;; esac
curl --fail --silent --show-error "$FLOWSYNC_SMOKE_URL/api/health" | python3 -c 'import json,sys; assert json.load(sys.stdin)["status"] == "UP"; print("Public liveness passed")'
code=$(curl --silent --output /dev/null --write-out '%{http_code}' "$FLOWSYNC_SMOKE_URL/api/projects")
test "$code" = 401
echo "Unauthenticated project access rejected."
docker compose ps

