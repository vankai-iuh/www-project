#!/usr/bin/env bash
# Loads the shared demo data into a local PostgreSQL database and copies the demo files into backend storage.
# WARNING: replaces every row in the target database (schema and Flyway history are kept). See README.md.
#
# Usage (backend stopped, database already migrated by starting the backend once):
#   ./load-demo-data.sh                       # postgresql://postgres@localhost:5432/mealplatform, ../backend/storage
#   DB_URL=postgresql://postgres@localhost:55432/mealplatform STORAGE_DIR=/path/to/storage ./load-demo-data.sh
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
DB_URL="${DB_URL:-postgresql://postgres@localhost:5432/mealplatform}"
STORAGE_DIR="${STORAGE_DIR:-$here/../backend/storage}"
export PGCLIENTENCODING=UTF8

echo "Target database : $DB_URL"
echo "Storage folder  : $STORAGE_DIR"
echo "All existing rows in this database will be replaced by the demo data."
if [ "${1:-}" != "--yes" ]; then
  read -r -p "Type YES to continue: " answer
  [ "$answer" = "YES" ] || { echo "Cancelled."; exit 1; }
fi

migrated="$(psql "$DB_URL" -tAc "select to_regclass('public.user_account') is not null")"
if [ "$migrated" != "t" ]; then
  echo "Tables not found. Start the backend once so Flyway creates the schema, stop it, then run this script again." >&2
  exit 1
fi

# One transaction: empty every table except the Flyway history, then load the data dump.
psql "$DB_URL" -q <<SQL
\set ON_ERROR_STOP on
BEGIN;
SET session_replication_role = replica;
DO \$\$
DECLARE r record;
BEGIN
  FOR r IN SELECT tablename FROM pg_tables WHERE schemaname = 'public' AND tablename <> 'flyway_schema_history' LOOP
    EXECUTE format('TRUNCATE TABLE public.%I CASCADE', r.tablename);
  END LOOP;
END
\$\$;
\i '$here/demo-data.sql'
COMMIT;
SQL

mkdir -p "$STORAGE_DIR"
cp -R "$here/storage/." "$STORAGE_DIR/"
echo "Loaded: $(psql "$DB_URL" -tAc "select (select count(*) from supplier) || ' suppliers, ' || (select count(*) from company) || ' companies, ' || (select count(*) from meal_order) || ' orders'")"
echo "Done. Start the backend and sign in with the demo accounts listed in README.md."
