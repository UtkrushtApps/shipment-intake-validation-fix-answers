#!/usr/bin/env bash
set -e

cd "$(dirname "$0")"

echo "[1/7] Stopping and removing compose containers, volumes, and networks..."
docker compose down --volumes --remove-orphans || true

echo "[2/7] Removing task-related images..."
docker rmi -f $(docker images -q | grep -E 'task|java|postgres') || true

echo "[3/7] Pruning dangling Docker resources..."
docker system prune -a --volumes -f || true

echo "[4/7] Removing local build outputs..."
rm -rf target || true

echo "[5/7] Removing local Postgres data directory if present..."
rm -rf pgdata || true

echo "[6/7] Retaining the project source directory."

echo "[7/7] Cleanup steps finished."
echo "Cleanup completed successfully."
