#!/usr/bin/env bash
set -e

cd "$(dirname "$0")"

echo "[1/4] Starting PostgreSQL via docker compose..."
docker compose up -d

echo "[2/4] Waiting for PostgreSQL to become healthy..."
ATTEMPTS=0
MAX_ATTEMPTS=30
until docker compose exec -T postgres pg_isready -U routeforge -d routeforge_shipments >/dev/null 2>&1; do
    ATTEMPTS=$((ATTEMPTS + 1))
    if [ "$ATTEMPTS" -ge "$MAX_ATTEMPTS" ]; then
        echo "ERROR: PostgreSQL did not become ready in time."
        docker compose logs postgres || true
        exit 1
    fi
    echo "  ...waiting ($ATTEMPTS/$MAX_ATTEMPTS)"
    sleep 2
done
echo "  PostgreSQL is ready."

echo "[3/4] Resolving Maven dependencies..."
mvn -q -DskipTests dependency:go-offline

echo "[4/4] Compiling and testing the project..."
mvn -q test

echo "Environment is ready. The project compiles, tests pass, and the database is seeded."
exit 0
