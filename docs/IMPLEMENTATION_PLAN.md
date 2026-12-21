# AIMobileStudio X — implementation plan

## Product goal
A phone-first Android development studio that turns Bengali or English app descriptions into reviewable Android projects, builds them, diagnoses failures, and prepares installable APK/AAB artifacts.

## Current baseline (verified from source)
- Native Java Android app, minSdk 24, targetSdk 35.
- Project scaffold creation and local project storage.
- OpenAI Responses API client (API key, not ChatGPT consumer login).
- Structured JSON file generation and project ZIP export.
- Gradle-based debug APK workflow exists.
- Latest inspected CI run: APK compilation and signature/package verification succeeded; the hosted emulator failed to boot, causing the job to fail and artifact upload to be skipped.

## Milestone 1 — reliable build pipeline
- Keep compilation and APK verification independent of emulator boot availability.
- Upload APK and SHA-256 checksum after successful verification.
- Run on push, pull request and manual dispatch.
- Do not claim a build succeeded unless the workflow artifact exists.

## Milestone 2 — safer AI project generation
- Validate every generated path against the canonical project root.
- Reject absolute paths, traversal segments, duplicate paths and oversized files.
- Show proposed file changes before applying them.
- Save a checkpoint before each AI edit and support undo.
- Parse structured output strictly and surface malformed responses.

## Milestone 3 — editor and project tools
- File tree, syntax-aware editor, search, diff view and project settings.
- Android Java/Kotlin/XML/Gradle templates first.
- Web project support (HTML/CSS/JS) as a separate project type.
- Git status, commit, branch and GitHub import/export.

## Milestone 4 — build and diagnostics
- Remote GitHub Actions build with live status and downloadable artifacts.
- Build APK and AAB; capture Gradle logs and classify common failures.
- AI repair suggestions must be reviewable before file changes are applied.
- Add dependency/license and manifest checks.

## Milestone 5 — signing and device install
- User-owned keystore import/create flow.
- Store passwords using Android Keystore-backed encryption.
- Never store signing secrets in Git, logs, project ZIPs or build artifacts.
- Verify package name, SDK levels, APK signature and SHA-256.
- Installation must use Android's system package installer and require user confirmation.

## Provider and account safety
- A ChatGPT consumer account login is not API access and must not be represented as such.
- Never request ChatGPT passwords, cookies or session tokens.
- The current OpenAI API integration requires a separately configured API key and may incur API charges.
- Future provider support can add Gemini and OpenAI-compatible endpoints with clear cost labels.

## Release acceptance checklist
- [ ] Debug APK builds successfully in GitHub Actions.
- [ ] APK signature and package metadata verify.
- [ ] Artifact upload is available and checksum matches.
- [ ] App launches on a physical Android device.
- [ ] AI file generation rejects unsafe paths and malformed output.
- [ ] File review, checkpoint and undo work.
- [ ] Generated sample app builds from a clean project.
- [ ] Release signing and AAB flow are tested with user-owned credentials.
