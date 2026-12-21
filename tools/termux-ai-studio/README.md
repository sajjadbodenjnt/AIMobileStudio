# AIMobileStudio X — Termux ChatGPT plan bridge

This is the first real no-API-key AI milestone. It uses OpenAI's official Sign in with ChatGPT DevKit for a locally running open-source tool. The DevKit opens the system browser, registers the local client during sign-in, requests the ChatGPT plan permission, verifies identity, refreshes tokens, and sends Responses API requests using the delegated plan token.

## Important limits
- This bridge is a local Termux process, not a public cloud service.
- Use it only for this local open-source project. OpenAI's published guidance says ChatGPT plan usage is available for open-source tools and personal projects running locally; paid or remotely hosted apps need separate approval.
- The official DevKit currently documents a macOS example and local Node.js runtime. This Android/Termux bridge is an adaptation and must be tested on the actual device. OpenAI states it has no dedicated Android SDK/sample.
- ChatGPT plan usage is separate from identity sign-in. Approve **Use your ChatGPT plan** during authorization. Eligible account/workspace and usage limits apply.
- The DevKit has a noncommercial license. Review its LICENSE before distributing or commercializing a build.
- The passphrase is a local vault passphrase, not an API key. It encrypts saved OAuth credentials using scrypt + AES-256-GCM. If you lose it, saved credentials cannot be decrypted.

## Setup in Termux
Run from the repository root:
```bash
bash tools/termux-ai-studio/setup.sh
bash tools/termux-ai-studio/start.sh
```
Keep Termux running. Open `http://127.0.0.1:8765` on the same phone.

Requirements: Node.js >=22.12, npm and git. The current user environment has Node 24, which meets the Node requirement.

## Android app connection
The native app uses the local bridge at `http://127.0.0.1:8765`. Start the Termux bridge before using ChatGPT features in the APK. The bridge binds only to loopback, never to 0.0.0.0.

## API
- GET /api/session — safe account status only; never returns tokens.
- POST /api/signin — starts official browser sign-in.
- GET /api/models — lists models when plan usage permission is enabled.
- POST /api/chat — submits one prompt to the selected account's available model.
- POST /api/disconnect — disconnects the active profile.

## Security
- Never paste ChatGPT passwords or browser cookies into the app.
- OAuth credentials are stored by the DevKit in an encrypted local profile file.
- Do not expose the bridge beyond 127.0.0.1.
- Keep the vault passphrase private. Do not commit `data/`, tokens, or secrets.
- The app UI must only display safe identity/status information, never bearer tokens.
