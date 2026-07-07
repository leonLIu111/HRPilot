#!/usr/bin/env bash
# 一键启动 AI秒聘 全栈 dev 环境
# - 后端 Spring Boot (8080)
# - 前端 Vite dev (5173)
# Usage: ./start.sh

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT_DIR"

cleanup() {
  echo ""
  echo "[start.sh] shutting down…"
  if [[ -n "${BACKEND_PID:-}" ]]; then kill "$BACKEND_PID" 2>/dev/null || true; fi
  if [[ -n "${FRONTEND_PID:-}" ]]; then kill "$FRONTEND_PID" 2>/dev/null || true; fi
}
trap cleanup EXIT INT TERM

if lsof -i :8080 >/dev/null 2>&1; then
  echo "[start.sh] port 8080 is in use. Stop the existing process or change backend port." >&2
  exit 1
fi
if lsof -i :5173 >/dev/null 2>&1; then
  echo "[start.sh] port 5173 is in use. Stop the existing process or change frontend port." >&2
  exit 1
fi

echo "[start.sh] starting backend (Spring Boot, 8080)…"
(cd "$ROOT_DIR/backend" && mvn -q spring-boot:run) &
BACKEND_PID=$!

echo "[start.sh] starting frontend (Vite, 5173)…"
(cd "$ROOT_DIR/frontend" && npm run dev) &
FRONTEND_PID=$!

echo ""
echo "[start.sh] URLs:"
echo "  - Frontend:    http://localhost:5173"
echo "  - Backend:     http://localhost:8080"
echo "  - Swagger UI:  http://localhost:8080/swagger-ui.html"
echo "  - Demo health: http://localhost:8080/api/v1/demo/health"
echo "  - H2 Console:  http://localhost:8080/h2-console"
echo ""
echo "[start.sh] PIDs: backend=$BACKEND_PID frontend=$FRONTEND_PID"
echo "[start.sh] Press Ctrl+C to stop both."

wait
