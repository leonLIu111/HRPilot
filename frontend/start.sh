#!/usr/bin/env bash
# AI秒聘 · 仅前端 dev 启动脚本
# - 启动 Vite dev server (5173)
# - 不启动后端（需要后端时用 ../start.sh）
# Usage: ./start.sh

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

cleanup() {
  echo ""
  echo "[start.sh] shutting down…"
  if [[ -n "${FRONTEND_PID:-}" ]]; then kill "$FRONTEND_PID" 2>/dev/null || true; fi
}
trap cleanup EXIT INT TERM

if lsof -i :5173 >/dev/null 2>&1; then
  echo "[start.sh] port 5173 is in use. Stop the existing process or change Vite port." >&2
  exit 1
fi

if [[ ! -d node_modules ]]; then
  echo "[start.sh] node_modules missing, running npm install..."
  npm install
fi

echo "[start.sh] starting frontend (Vite, 5173)…"
npm run dev &
FRONTEND_PID=$!

echo ""
echo "[start.sh] URLs:"
echo "  - Frontend: http://localhost:5173"
echo ""
echo "[start.sh] PID: frontend=$FRONTEND_PID"
echo "[start.sh] Press Ctrl+C to stop."
echo ""
echo "[start.sh] Note: this script does NOT start the backend."
echo "[start.sh] To enable all 17 demo flows, run \`../start.sh\` from the project root."

wait