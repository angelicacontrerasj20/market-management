#!/usr/bin/env bash
set -euo pipefail

# If the first argument is a direct DB client command (psql or mysql), forward the command
# This allows running: docker-compose run --rm runner psql -h db -U user -d dbname -c "..."
if [[ "${1:-}" == "psql" || "${1:-}" == "mysql" ]]; then
  exec "$@"
fi

SCRIPT_PATH=${1:-/scripts/queries.sql}

# Determine DB type via env or heuristics
DB_TYPE=${DB_TYPE:-}

if [[ ! -f "$SCRIPT_PATH" ]]; then
  echo "ERROR: Script not found: $SCRIPT_PATH"
  exit 2
fi

# If DB_TYPE not provided, try to detect by DB_PORT or DB_URL
if [[ -z "$DB_TYPE" ]]; then
  if [[ -n "${PGHOST:-}" || -n "${PGPORT:-}" || "${DB_URL:-}" == *"postgres"* ]]; then
    DB_TYPE=postgres
  elif [[ -n "${MYSQL_HOST:-}" || -n "${MYSQL_PORT:-}" || "${DB_URL:-}" == *"mysql"* ]]; then
    DB_TYPE=mysql
  else
    # default to postgres
    DB_TYPE=postgres
  fi
fi

case "$DB_TYPE" in
  postgres)
    PGHOST=${PGHOST:-${DB_HOST:-localhost}}
    PGPORT=${PGPORT:-${DB_PORT:-5432}}
    PGUSER=${PGUSER:-${DB_USER:-postgres}}
    PGPASSWORD=${PGPASSWORD:-${DB_PASS:-}}
    PGDATABASE=${PGDATABASE:-${DB_NAME:-postgres}}

    # If PGSCHEMA is provided, set PGOPTIONS to configure search_path so psql runs in that schema
    if [[ -n "${PGSCHEMA:-}" ]]; then
      # Preserve any existing PGOPTIONS
      if [[ -n "${PGOPTIONS:-}" ]]; then
        export PGOPTIONS="${PGOPTIONS} -c search_path=${PGSCHEMA}"
      else
        export PGOPTIONS="-c search_path=${PGSCHEMA}"
      fi
      echo "Using PGSCHEMA=${PGSCHEMA} (PGOPTIONS='${PGOPTIONS}')"
    fi

    if [[ -z "$PGPASSWORD" ]]; then
      echo "Warning: PGPASSWORD not set; psql may prompt for password"
    fi

    export PGPASSWORD

    echo "Running psql against $PGHOST:$PGPORT database $PGDATABASE as $PGUSER"

    # Wait for DB to be ready (pg_isready) with retries. Configurable via DB_WAIT_RETRIES and DB_WAIT_SLEEP.
    DB_WAIT_RETRIES=${DB_WAIT_RETRIES:-30}
    DB_WAIT_SLEEP=${DB_WAIT_SLEEP:-1}

    echo "Waiting for database $PGHOST:$PGPORT (max $DB_WAIT_RETRIES attempts)..."
    attempt=1
    while [ $attempt -le $DB_WAIT_RETRIES ]; do
      if command -v pg_isready >/dev/null 2>&1; then
        if pg_isready -h "$PGHOST" -p "$PGPORT" >/dev/null 2>&1; then
          echo "Database is ready"
          break
        fi
      else
        # Fallback: try a quick psql connection check
        if PGPASSWORD="$PGPASSWORD" psql -h "$PGHOST" -p "$PGPORT" -U "$PGUSER" -d "$PGDATABASE" -c '\q' >/dev/null 2>&1; then
          echo "Database is ready (psql)"
          break
        fi
      fi
      echo "  - waiting for DB... ($attempt/$DB_WAIT_RETRIES)"
      attempt=$((attempt+1))
      sleep "$DB_WAIT_SLEEP"
    done

    # Final verification
    if command -v pg_isready >/dev/null 2>&1; then
      if ! pg_isready -h "$PGHOST" -p "$PGPORT" >/dev/null 2>&1; then
        echo "ERROR: database $PGHOST:$PGPORT is not ready after $DB_WAIT_RETRIES attempts"
        exit 4
      fi
    else
      if ! PGPASSWORD="$PGPASSWORD" psql -h "$PGHOST" -p "$PGPORT" -U "$PGUSER" -d "$PGDATABASE" -c '\q' >/dev/null 2>&1; then
        echo "ERROR: database $PGHOST:$PGPORT is not ready after $DB_WAIT_RETRIES attempts"
        exit 4
      fi
    fi

    # Debug: print search_path, current_schema, DB/user and list tables in public
    echo "--- schema debug ---"
    PGPASSWORD="$PGPASSWORD" psql -h "$PGHOST" -p "$PGPORT" -U "$PGUSER" -d "$PGDATABASE" -c "SHOW search_path; SELECT current_schema(); SELECT current_database() AS db, current_user AS user; SELECT inet_server_addr() AS server_addr, version() AS server_version; SELECT table_schema, table_name FROM information_schema.tables WHERE table_schema='public' ORDER BY table_name;" || true
    echo "--- end schema debug ---"

    psql -h "$PGHOST" -p "$PGPORT" -U "$PGUSER" -d "$PGDATABASE" -f "$SCRIPT_PATH"
    ;;
  mysql)
    MYSQL_HOST=${MYSQL_HOST:-${DB_HOST:-localhost}}
    MYSQL_PORT=${MYSQL_PORT:-${DB_PORT:-3306}}
    MYSQL_USER=${MYSQL_USER:-${DB_USER:-root}}
    MYSQL_PASSWORD=${MYSQL_PASSWORD:-${DB_PASS:-}}
    MYSQL_DATABASE=${MYSQL_DATABASE:-${DB_NAME:-}}

    if [[ -z "$MYSQL_PASSWORD" ]]; then
      echo "Warning: MYSQL_PASSWORD not set; mysql may prompt for password"
    fi

    echo "Running mysql against $MYSQL_HOST:$MYSQL_PORT database $MYSQL_DATABASE as $MYSQL_USER"
    if [[ -n "$MYSQL_DATABASE" ]]; then
      mysql -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE" < "$SCRIPT_PATH"
    else
      mysql -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" < "$SCRIPT_PATH"
    fi
    ;;
  *)
    echo "Unknown DB_TYPE: $DB_TYPE"
    exit 3
    ;;
esac

exit 0
