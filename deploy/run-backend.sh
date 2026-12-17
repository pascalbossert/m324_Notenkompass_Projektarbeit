#!/usr/bin/env bash
set -euo pipefail

export BACKEND_IMAGE=$1
registry=$2
registry_user=$3
cd "$HOME/grade-compass"

# The short-lived registry token arrives on stdin from the GitHub runner.
export DOCKER_CONFIG
DOCKER_CONFIG=$(mktemp -d)
trap 'rm -rf -- "$DOCKER_CONFIG"' EXIT
docker login "$registry" -u "$registry_user" --password-stdin
docker compose pull backend
docker compose up -d --wait --wait-timeout 90

# A running process can still be starting Spring. Wait for a real API response.
for attempt in {1..15}; do
    if curl -fsS --max-time 3 http://127.0.0.1:8080/api/subjects; then
        exit 0
    fi
    sleep 2
done
docker compose logs --tail 50 backend
exit 1
