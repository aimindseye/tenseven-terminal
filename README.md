# TenSeven Terminal

[![Android CI](https://github.com/aimindseye/tenseven-terminal/actions/workflows/android.yml/badge.svg)](https://github.com/aimindseye/tenseven-terminal/actions/workflows/android.yml)
[![CodeQL](https://github.com/aimindseye/tenseven-terminal/actions/workflows/codeql.yml/badge.svg)](https://github.com/aimindseye/tenseven-terminal/actions/workflows/codeql.yml)
[![Latest release](https://img.shields.io/github/v/release/aimindseye/tenseven-terminal?include_prereleases)](https://github.com/aimindseye/tenseven-terminal/releases)
[![License: Apache 2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)
![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)
![Device: Unihertz Titan 2](https://img.shields.io/badge/device-Unihertz%20Titan%202-444)

An SSH terminal for the Unihertz Titan 2 and other phones with a physical keyboard. It is a fork of
[ConnectBot](https://github.com/connectbot/connectbot) 1.10.9 (Apache 2.0), ported from Sable Terminal in SableOS, and
belongs to the TenSeven app family with the TenSeven launcher and
[TenSeven Keyboard](https://github.com/aimindseye/tenseven-keyboard).

Package: `io.github.aimindseye.tenseven.terminal`. Install from GitHub releases only (no Play Store). Verify the
download against `SHA256SUMS`.

## What differs from ConnectBot

- Works with TenSeven Keyboard's terminal mode (below).
- Single `oss` build: no Google Play Services, no Play feature delivery. Downloadable fonts are therefore off.
- Optional **Menu as Ctrl**, for keyboards with no Ctrl or Esc key: Menu is a sticky Ctrl (once, lock, release) and
  Back with Ctrl on sends Esc. Off by default (preference `tenseven_menu_ctrl`; a settings screen for it is still to
  come).
- Signed release script and CI like the other TenSeven repos.

## Keyboard integration

The terminal view comes from ConnectBot's termlib 0.1.0, vendored in `termlib/` (Apache 2.0) so its input view can
follow TenSeven Keyboard's terminal contract:

- the field reports `TYPE_CLASS_TEXT | VISIBLE_PASSWORD | NO_SUGGESTIONS` (never `TYPE_NULL`, which makes an IME step
  aside), `NO_FULLSCREEN`, `NO_EXTRACT_UI`, `NO_PERSONALIZED_LEARNING`, and
  `privateImeOptions = io.github.aimindseye.tenseven.keyboard.terminal=1`;
- committed text goes to the session as UTF-8, delete-before sends DEL, and a composing IME's text is typed as plain
  text; the connection offers no text around the cursor and no caps mode;
- a sticky Ctrl (on screen, or Menu when that option is on) also applies to a character the keyboard commits, so
  Ctrl then `c` sends 0x03;
- with another keyboard, or none, hardware keys are handled as in ConnectBot.

Changes to the vendored code are marked `TenSeven:`.

## Status

Not yet run on a device. With TenSeven Keyboard selected, check: `ls -la` types cleanly with no bar or suggestions,
Ctrl+C interrupts, SYM+Space completes with Tab, SYM+Backspace leaves vim insert mode, holding a letter gives a
capital, `(` gives `()` with the cursor inside, SYM then Space inserts an emoji. Then repeat with Gboard and with no
on-screen keyboard.

## Build

```bash
./gradlew :app:testOssDebugUnitTest :app:lintOssDebug :app:assembleOssDebug
```

Needs JDK 21, the Android SDK, NDK and CMake 3.22.1 (the terminal emulator, libvterm, is native code).

## Release (GitHub install, signed)

Same script usage as `tenseven-keyboard`. Use the same release keystore and never commit it.

```bash
bash tools/build-release.sh KEYSTORE ALIAS VERSION [VERSION_CODE]
# example: bash tools/build-release.sh ~/tenseven-release-2.jks tenseven 0.1.0
```

It asks for the keystore password (or reads `TENSEVEN_KEYSTORE_PASSWORD`), runs tests and lint, builds the signed
release, checks the signature, package name, version and that it is not debuggable, then writes
`TenSeven-Terminal-VERSION.apk`, `SHA256SUMS` and `SOURCE_COMMIT.txt` to
`~/Downloads/tenseven-terminal-release/VERSION` and prints the `gh release create` command. VERSION_CODE defaults to
MAJOR*10000 + MINOR*100 + PATCH. Use the same key for every release: Android refuses to update an app signed with a
different one.

## Security

See [SECURITY.md](SECURITY.md). CI runs unit tests, lint and CodeQL; Dependabot and dependency review watch the
dependencies.

## License

Apache 2.0, see [LICENSE](LICENSE). ConnectBot is copyright Kenny Root and Jeffrey Sharkey; see
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). ConnectBot's own changelog is in
[docs/CONNECTBOT_CHANGELOG.md](docs/CONNECTBOT_CHANGELOG.md).
