#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
if [ -z "${AIMOBILESTUDIO_VAULT_PASSWORD:-}" ]; then
  read -rsp "Create/enter your local credential-vault passphrase (12+ characters): " AIMOBILESTUDIO_VAULT_PASSWORD
  echo
  export AIMOBILESTUDIO_VAULT_PASSWORD
fi
if [ "${#AIMOBILESTUDIO_VAULT_PASSWORD}" -lt 12 ]; then echo "Passphrase must be at least 12 characters."; exit 1; fi
TOKEN_FILE="$HERE/data/bridge-token"
mkdir -p "$HERE/data"
chmod 700 "$HERE/data"
if [ ! -s "$TOKEN_FILE" ]; then
  node -p 'require("crypto").randomBytes(32).toString("hex")' > "$TOKEN_FILE"
  chmod 600 "$TOKEN_FILE"
fi
AIMOBILESTUDIO_BRIDGE_TOKEN="$(cat "$TOKEN_FILE")"
export AIMOBILESTUDIO_BRIDGE_TOKEN
echo
echo "Local bridge token (paste into AIMobileStudio X once):"
echo "$AIMOBILESTUDIO_BRIDGE_TOKEN"
echo "Keep this token private. It is not an OpenAI API key."
echo
cd "$HERE"
exec node server.mjs
