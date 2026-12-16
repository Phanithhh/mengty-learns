#!/bin/sh
# One command: creates random local passwords once, then builds and starts everything.
set -eu
cd "$(dirname "$0")"
secret() { od -An -N18 -tx1 /dev/urandom | tr -d ' \n'; }
if [ ! -f .env ]; then
  umask 077
  for name in DB_OWNER_PASSWORD DB_APP_PASSWORD KEYCLOAK_ADMIN_PASSWORD DEMO_PASSWORD; do
    echo "$name=$(secret)"
  done > .env
fi
docker compose up --build --detach --wait
echo "API: http://localhost:8080/api/v1   Login server: http://localhost:8081"
