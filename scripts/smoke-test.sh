#!/usr/bin/env bash
set -euo pipefail
base="${BASE_URL:-http://localhost:8080}"
curl --fail --silent "$base/actuator/health"
for kind in courses events lectures news; do
  printf "\n%s: " "$kind"
  curl --fail --silent "$base/api/public/$kind" | python -c 'import json,sys; print(len(json.load(sys.stdin)), "item(ns)")'
done
echo "Smoke test concluído."
