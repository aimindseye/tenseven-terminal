# Contributing

TenSeven Terminal is ConnectBot tuned for the Unihertz Titan 2 and TenSeven Keyboard. The most useful contributions
are fixes found on a real device and tests for them. Keep the diff from ConnectBot small where you can, so upstream
fixes can still be merged.

## Workflow

1. Branch from `main`; one change per pull request.
2. Before you push:
   - `bash tests/run.sh`
   - `./gradlew :app:testOssDebugUnitTest :app:lintOssDebug :app:detekt :app:ktlintCheck -Ptenseven.strictQuality=true`
3. The CI workflows run on the pull request (Android, Checks, CodeQL, Security, Dependency review, SonarCloud).
   Docs-only changes skip the build.
4. TenSeven code lives in `app/src/main/java/org/connectbot/tenseven`. Changes to ConnectBot code elsewhere, and to the
   vendored `termlib/`, are marked with a `TenSeven:` comment.

## Code style

- `.editorconfig` is authoritative. Kotlin keeps ConnectBot's `android_studio` ktlint style (with the Compose rules),
  so the fork stays mergeable with upstream; ktlint 1.8.0 and the ktlint Gradle plugin are the same as the other
  TenSeven repos.
- detekt uses SableOS's `config/detekt.yml` unchanged (provenance in `config/DETEKT_PROVENANCE.env`) plus
  `config/detekt-tenseven.yml`. Findings in the ConnectBot code are in `config/detekt-baseline.xml` and Android Lint's
  in `app/lint-baseline.xml`. Never add to a baseline; remove entries as code is touched.
- `termlib/` keeps upstream's style and is outside the detekt and ktlint gates.

## Rules that do not bend

- No analytics, crash reporting, ads or update checks. Network use is the connections the user opens.
- No new permission or exported component without a line in `SECURITY.md` and in the permission list in
  `.github/workflows/android.yml`.
- `allowBackup` stays false and backup rules exclude everything.
- No keys, keystores, device identifiers or personal data in the repository. Releases are signed locally with
  `tools/build-release.sh`.
- Code from another project comes in only with a compatible licence and a line in `THIRD_PARTY_NOTICES.md`.
