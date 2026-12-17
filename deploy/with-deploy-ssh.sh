#!/usr/bin/env bash
set -euo pipefail

: "${SSH_PRIVATE_KEY:?Set SSH_PRIVATE_KEY}"
: "${SSH_KNOWN_HOSTS:?Set SSH_KNOWN_HOSTS}"
: "${SSH_HOST:?Set SSH_HOST}"
: "${SSH_USER:?Set SSH_USER}"

# Keep key files readable by this runner user and remove them on exit.
umask 077
credentials=$(mktemp -d)
trap 'rm -rf -- "$credentials"' EXIT
printf '%s\n' "$SSH_PRIVATE_KEY" > "$credentials/key"
printf '%s\n' "$SSH_KNOWN_HOSTS" > "$credentials/known_hosts"

ssh_options=(-i "$credentials/key" -o IdentitiesOnly=yes -o BatchMode=yes
    -o "UserKnownHostsFile=$credentials/known_hosts" -o StrictHostKeyChecking=yes
    -o ConnectTimeout=10)
server="$SSH_USER@$SSH_HOST"
case "$1" in
    check)
        ssh "${ssh_options[@]}" "$server" 'hostname && whoami'
        ;;
    setup)
        ssh "${ssh_options[@]}" "$server" 'bash -s' < deploy/prepare-server.sh
        ;;
    *)
        printf 'Unknown SSH operation: %s\n' "$1" >&2
        exit 2
        ;;
esac
