# AIMobileStudio X

AIMobileStudio X is the next development stage of the Android-native AI app builder. It is designed for building real Android projects from a phone, with a Bengali/English natural-language workflow.

## Current repository status

This repository already contains an Android Java starter app with:
- Local project workspace and Android project scaffolding.
- OpenAI Responses API source generation.
- Project file listing and ZIP export.
- Termux build instructions.
- A GitHub Actions workflow that compiles and verifies a debug APK.

**Important:** source generation is not the same as a completed APK build. The current app does not yet embed the Android SDK/Gradle build engine, run generated projects on-device, or provide a complete signing/install workflow.

## Product direction

The goal is to grow this into a phone-first development studio with:
1. Natural-language app planning in Bengali and English.
2. Project templates and multi-file generation.
3. A real file explorer, editor, diff review, checkpoints and undo.
4. Build, test, lint and diagnostics with repair suggestions.
5. Remote GitHub Actions build jobs and downloadable APK/AAB artifacts.
6. Signing with user-controlled keystores; never commit signing credentials.
7. Android package inspection and explicit user-approved installation.
8. Git/GitHub project import, commit and push.
9. Provider configuration that clearly distinguishes consumer ChatGPT sign-in from API access.

## AI provider and billing

The current implementation uses an OpenAI API key. A ChatGPT consumer subscription is not an OpenAI API key and does not automatically include API credits. API requests may incur separate charges. Never ask users to paste a ChatGPT password or session cookie into this app.

## Build locally

Requirements: Android SDK Platform 35, Build Tools 35.0.0, JDK 17+, and Gradle 8.9.

```bash
gradle --no-daemon assembleDebug
```

The debug APK is expected at `app/build/outputs/apk/debug/app-debug.apk`.

## Termux

See `scripts/termux-build.sh`. The Android SDK and Gradle toolchain must be available in the Termux environment. The script builds an exported Android Gradle project; it does not make the current app itself a self-hosted IDE.

## CI

Pushes to `main` run `.github/workflows/android-build.yml`. The workflow builds, checks the APK package metadata, alignment and signature, then uploads the APK and SHA-256 checksum as an artifact. Emulator boot is intentionally not a blocking step because the previous hosted emulator job timed out after the APK had already built and verified.

## Security rules

- Never commit API keys, GitHub tokens, signing keys, passwords or `local.properties`.
- Do not collect ChatGPT passwords, browser cookies or session tokens.
- Generated file paths must remain inside the selected project directory.
- Review AI-generated changes before building or installing.
- Release signing must use user-owned credentials stored outside Git and injected only when explicitly configured.
