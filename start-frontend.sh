#!/usr/bin/env bash
# 一键只启动 AI秒聘 前端 dev 环境
# - 前端 Vite dev (5173)
# - 不启动后端，默认期望后端已在 8080 运行
# Usage: ./start-frontend.sh

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
FRONTEND_DIR="$ROOT_DIR/frontend"

cleanup() {
  echo ""
  echo "[start-frontend.sh] shutting down…"
  if [[ -n "${FRONTEND_PID:-}" ]]; then
    kill "$FRONTEND_PID" 2>/dev/null || true
  fi
}
trap cleanup EXIT INT TERM

if lsof -i :5173 >/dev/null 2>&1; then
  HOLD_PID="$(lsof -iTCP:5173 -sTCP:LISTEN -t 2>/dev/null | head -1 || true)"
  if [[ -n "${HOLD_PID:-}" ]]; then
    echo "[start-frontend.sh] 5173 occupied by PID=${HOLD_PID}, killing..."
    kill "$HOLD_PID" 2>/dev/null || true
    sleep 1
    if lsof -i :5173 >/dev/null 2>&1; then
      echo "[start-frontend.sh] still occupied, force kill -9..."
      lsof -iTCP:5173 -sTCP:LISTEN -t 2>/dev/null | xargs -r kill -9 2>/dev/null || true
      sleep 1
    fi
  fi
fi

if ! [[ -d "$FRONTEND_DIR" ]]; then
  echo "[start-frontend.sh] frontend dir not found: $FRONTEND_DIR" >&2
  exit 1
fi

if [[ ! -d "$FRONTEND_DIR/node_modules" ]]; then
  echo "[start-frontend.sh] node_modules missing. Installing..."
  (cd "$FRONTEND_DIR" && npm install)
fi

echo "[start-frontend.sh] starting frontend (Vite, 5173)…"
echo "[start-frontend.sh] backend expected at http://localhost:8080 (run separately via start.sh or IDE)."
echo ""

(cd "$FRONTEND_DIR" && npm run dev) &
FRONTEND_PID=$!

echo "[start-frontend.sh] URLs:"
echo "  - Frontend:    http://localhost:5173"
echo "  - Backend:     http://localhost:8080 (must be running separately)"
echo ""
echo "[start-frontend.sh] PID: frontend=$FRONTEND_PID"
echo "[start-frontend.sh] Press Ctrl+C to stop."

wait
