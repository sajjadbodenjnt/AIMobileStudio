# Repository instructions for coding agents

- Work on the existing Android app; do not delete user repositories or rewrite unrelated projects.
- Keep minSdk 24 and Java 17 compatibility unless a documented migration is approved.
- Prefer native Android APIs; this repository currently avoids AndroidX dependencies.
- Never commit API keys, passwords, OAuth tokens, cookies, signing keystores or local.properties.
- Do not describe a source-generation result as a built APK.
- Generated project paths must be canonicalized and constrained to the selected workspace.
- AI changes must be reviewable and reversible before a build/install action.
- Keep build verification independent from emulator boot availability.
- Run the GitHub Actions APK build and inspect the uploaded artifact before claiming success.
- Explain that ChatGPT consumer sign-in does not grant OpenAI API access.
