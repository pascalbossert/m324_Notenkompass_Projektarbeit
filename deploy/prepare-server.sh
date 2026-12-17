#!/usr/bin/env bash
set -euo pipefail

docker compose version
docker info --format 'Docker server {{.ServerVersion}}'
install -d -m 700 "$HOME/grade-compass"
cd "$HOME/grade-compass"

# PostgreSQL uses this password when the volume is first created.
# Preserve it when setup is run again.
if [[ ! -e .env ]]; then
    umask 077
    password=$(openssl rand -hex 24)
    (
        set -o noclobber
        printf 'DB_PASSWORD=%s\nBACKEND_IMAGE=%s\n' "$password" \
            'ghcr.io/pascalbossert/m324_notenkompass_projektarbeit/backend:latest' > .env
    )
fi

printf 'Server directory ready: %s\n' "$PWD"
