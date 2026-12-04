# TenSeven Terminal

[![Android](https://github.com/aimindseye/tenseven-terminal/actions/workflows/android.yml/badge.svg)](https://github.com/aimindseye/tenseven-terminal/actions/workflows/android.yml)
[![Checks](https://github.com/aimindseye/tenseven-terminal/actions/workflows/checks.yml/badge.svg)](https://github.com/aimindseye/tenseven-terminal/actions/workflows/checks.yml)
[![CodeQL](https://github.com/aimindseye/tenseven-terminal/actions/workflows/codeql.yml/badge.svg)](https://github.com/aimindseye/tenseven-terminal/actions/workflows/codeql.yml)
[![Security](https://github.com/aimindseye/tenseven-terminal/actions/workflows/security.yml/badge.svg)](https://github.com/aimindseye/tenseven-terminal/actions/workflows/security.yml)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=aimindseye_tenseven-terminal&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=aimindseye_tenseven-terminal)
[![License: Apache 2.0](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Platform: Android 7+](https://img.shields.io/badge/Platform-Android_7+-167C80.svg)](#status)
[![Device: Unihertz Titan 2](https://img.shields.io/badge/Device-Unihertz_Titan_2-555.svg)](#status)

An SSH terminal for the Unihertz Titan 2 and other phones with a physical keyboard. It is a fork of
[ConnectBot](https://github.com/connectbot/connectbot) 1.10.9 (Apache 2.0), ported from Sable Terminal in SableOS, and
belongs to the TenSeven app family with the TenSeven launcher and
[TenSeven Keyboard](https://github.com/aimindseye/tenseven-keyboard).

Package: `io.github.aimindseye.tenseven.terminal`. Install from GitHub releases only (no Play Store). Verify the
download against `SHA256SUMS`.

## What differs from ConnectBot

- Works with TenSeven Keyboard's terminal mode (below).
- Single `oss` build: no Google Play Services, no Play feature delivery. Downloadable fonts are therefore off, and
  the default font is **MesloLGS NF**, a Nerd Font bundled in the APK, so Powerlevel10k and Oh My Zsh icons render.
- **TenSeven colour themes**: TenSeven Dark (the default), TenSeven OLED Amber, Green Phosphor, Catppuccin Mocha,
  Tokyo Night, One Dark and High Contrast, next to ConnectBot's own (its old default is now "Classic").
- Optional **Menu as Ctrl** (Settings, TenSeven), for keyboards with no Ctrl or Esc key: Menu is a sticky Ctrl (once,
  lock, release) and Back with Ctrl on sends Esc. Off by default.
- Optional **command history** per host (Settings, TenSeven, Remember commands; console menu, Command history). Off
  by default and kept only on the phone. See [Command history](#command-history).
- **Zsh setup** help page with a script for the hosts you connect to. See [Zsh, autosuggestions and
  Powerlevel10k](#zsh-autosuggestions-and-powerlevel10k).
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

## Zsh, autosuggestions and Powerlevel10k

The prompt, grey autosuggestions, syntax colours and shell history all come from the shell on the machine you SSH
into, so each Mac or Linux host needs them once; the app cannot add them over SSH. Help, Zsh setup shows a script with
a Copy button. It is also in this repo at
[`app/src/main/assets/zsh/tenseven-zsh-setup.sh`](app/src/main/assets/zsh/tenseven-zsh-setup.sh). Run it on the
host as your normal user:

```sh
bash tenseven-zsh-setup.sh
```

It installs zsh and git if needed (Homebrew/Xcode tools on macOS, `apt-get` or `dnf` on Linux), clones Oh My Zsh,
zsh-autosuggestions, zsh-syntax-highlighting and Powerlevel10k, writes a `~/.zshrc` (the old one is kept as
`~/.zshrc.before-tenseven.*`) with a large shared history and Up/Down prefix search, and makes zsh the login shell.
It is safe to run again. Reconnect and Powerlevel10k's wizard starts; the app already uses MesloLGS NF, so answer yes
to the icon questions. oh-my-posh works as well, as a replacement for Powerlevel10k.

For zsh on the phone itself, install Termux, run `pkg install openssh zsh git`, start `sshd`, and connect to
`localhost` port 8022.

## Command history

Off by default. When on, the app keeps the command lines you type, per host, in its private storage on the phone
(never backed up, never sent anywhere), newest first, up to 200 per host. Console menu, Command history: tap a command
to put it on the command line, or the send button to run it. Settings, TenSeven, Clear command history removes all.

The app sees keystrokes, not the shell, so it is careful: a line is kept only if it was typed plainly (no arrows,
Tab, Esc or other control keys), shows on screen as typed (so text at a password prompt, which is not echoed, is
skipped), does not follow a password, passphrase, PIN, token or code prompt, and does not start with a space. Anything
you type visibly is still kept, so leave it off if you type secrets into commands. The shell's own history (Up arrow,
Ctrl+R) works whether this is on or off.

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

## Quality and CI

| Workflow | What it checks |
| --- | --- |
| Android | Unit tests, debug and release builds, Android Lint, detekt, ktlint, Kover coverage, and that the release APK is not debuggable and asks only for the expected permissions |
| Checks | `tests/run.sh`: shellcheck, XML, no tracked keys or `local.properties`, backups stay off |
| CodeQL | GitHub code scanning for Kotlin and Java (security-and-quality queries), weekly and on code changes |
| Security | Gitleaks over the whole history and a MobSF source scan, weekly and on every change |
| Dependency review | Blocks a pull request that adds a dependency with a known high or critical vulnerability |
| SonarCloud | Quality gate with Kover coverage and Lint, once `SONAR_TOKEN` is set |

Dependabot opens weekly updates for Gradle and GitHub Actions. Every action is pinned to a commit. detekt uses
SableOS's configuration unchanged. Findings already in the ConnectBot code are in `config/detekt-baseline.xml` and
`app/lint-baseline.xml`, and new code may not add to them. Run the same gates locally:

```sh
bash tests/run.sh
./gradlew :app:testOssDebugUnitTest :app:lintOssDebug :app:detekt :app:ktlintCheck -Ptenseven.strictQuality=true
```

See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).

## License

Apache 2.0, see [LICENSE](LICENSE). ConnectBot is copyright Kenny Root and Jeffrey Sharkey; see
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). ConnectBot's own changelog is in
[docs/CONNECTBOT_CHANGELOG.md](docs/CONNECTBOT_CHANGELOG.md).
