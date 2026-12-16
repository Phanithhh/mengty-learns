#!/bin/sh
# Creates the restricted login before the first migration grants rights to it.
set -eu
psql -v ON_ERROR_STOP=1 -v pw="$APP_PASSWORD" --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<'SQL'
CREATE ROLE minibank_app LOGIN PASSWORD :'pw';
SQL
