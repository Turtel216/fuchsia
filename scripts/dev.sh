#!/usr/bin/env bash
# Runs the local development stack until interrupted: PostgreSQL in Docker, the API and the worker
# from Gradle, and the Vite dev server. Each process's output is prefixed with its name.
set -euo pipefail
set -m # every background job gets its own process group, so it can be stopped as a whole

cd "$(dirname "$0")/.."

docker compose -f deploy/docker-compose.dev.yml up --detach --wait

stop() {
  trap - EXIT INT TERM
  for group in $(jobs -p); do
    kill -TERM -- "-$group" 2>/dev/null || true
  done
  wait
}
trap stop EXIT INT TERM

run() {
  local name=$1
  shift
  "$@" 2>&1 | sed -u "s/^/[$name] /" &
}

# Compile once up front so the two Gradle runs below do not race to build the same classes.
backend/gradlew -p backend --quiet :app:classes

run api backend/gradlew -p backend --quiet --console=plain :app:bootRun
run worker backend/gradlew -p backend --quiet --console=plain :app:bootRunWorker
run web pnpm -C frontend dev

# Stop everything as soon as any one process exits.
wait -n
