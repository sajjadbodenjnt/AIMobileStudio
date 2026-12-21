#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
if [ -z "${AIMOBILESTUDIO_VAULT_PASSWORD:-}" ]; then
  read -rsp "Create/enter your local credential-vault passphrase (12+ characters): " AIMOBILESTUDIO_VAULT_PASSWORD
  echo
  export AIMOBILESTUDIO_VAULT_PASSWORD
fi
if [ "${#AIMOBILESTUDIO_VAULT_PASSWORD}" -lt 12 ]; then echo "Passphrase must be at least 12 characters."; exit 1; fi
cd "$HERE"
exec node server.mjs
