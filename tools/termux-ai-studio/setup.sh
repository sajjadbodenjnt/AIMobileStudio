#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="$(cd "$HERE/../.." && pwd)"
VENDOR="$ROOT/tools/vendor/sign-in-with-chatgpt-devkit"
mkdir -p "$ROOT/tools/vendor"
if [ ! -d "$VENDOR/.git" ]; then
  git clone --depth 1 https://github.com/openai/sign-in-with-chatgpt-devkit.git "$VENDOR"
fi
npm install --prefix "$VENDOR/packages/local" --no-save typescript @types/node
npm run build --prefix "$VENDOR/packages/local"
npm install --prefix "$HERE"
echo
echo "Setup complete. Run: bash $HERE/start.sh"
