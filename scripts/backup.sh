#!/bin/sh
# Schedule on the deployment host; keep encrypted copies outside this server.
set -eu
cd "$(dirname "$0")/.."
umask 077
mkdir -p backups
stamp=$(date -u +%Y%m%dT%H%M%SZ)
docker compose --env-file .env.production -f compose.production.yml exec -T postgres sh -c 'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Fc' > "backups/$stamp.dump.tmp"
mv "backups/$stamp.dump.tmp" "backups/$stamp.dump"
docker compose --env-file .env.production -f compose.production.yml exec -T backend tar -C /app -czf - uploaded-documents > "backups/$stamp-files.tar.gz"
echo "Backup saved to backups/$stamp.*; verify restore and copy to approved encrypted offsite storage."
