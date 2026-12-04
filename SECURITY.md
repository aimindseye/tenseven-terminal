# Security

Please report a vulnerability privately through GitHub: **Security > Report a vulnerability** on
https://github.com/aimindseye/tenseven-terminal (private vulnerability reporting must be switched on under
Settings > Code security). Do not open a public issue for it. Expect a first reply within a week. Only the latest
release is supported.

## What the app holds and how it is protected

TenSeven Terminal is an SSH client (a fork of ConnectBot), so it handles the most sensitive things on the phone after
the lock screen: private keys, host lists, known-host fingerprints and everything that crosses a session.

- **Terminal data (PTY).** Session output and what you type exist only in memory, in the terminal buffer of a running
  session, and are not written to disk or logs, unless you turn on command history (below). Release builds strip debug logging (R8) and are not debuggable
  (checked in CI on the release APK).
- **Typed input.** The terminal field asks keyboards for no suggestions, no learning and no fullscreen editor, and asks
  TenSeven Keyboard for its terminal mode (see README). A third-party keyboard still sees what it is given to type.
- **SSH keys.** Generated or imported private keys are stored in the app's private database. A key with a passphrase
  is stored encrypted with it (AES-256-GCM, key from PBKDF2-HMAC-SHA256, 210,000 rounds); a key without one is stored in clear inside the app sandbox. Biometric unlock gates
  use of a key in the UI. Keys never leave the app unless you export them.
- **Command history (opt-in, off by default).** When on, typed command lines are stored per host in the app's private
  SharedPreferences (`tenseven_command_history`), never backed up and never sent anywhere. Lines that were edited
  with control keys, not echoed (password prompts), typed after a password/passphrase/PIN/token/code prompt, or that
  start with a space are skipped; text typed visibly is kept. It can be cleared per host or all at once.
- **Hosts and known_hosts.** Stored in the app's private database. A changed host key is shown and must be accepted.
- **Backups.** `allowBackup="false"`, and the backup and data-extraction rules exclude everything, so cloud backup and
  device-to-device transfer copy nothing (checked in `tests/run.sh`). Host export is an explicit, user-started action.
- **Network.** INTERNET is used only for the connections you open (SSH, Telnet) and port forwards you configure. No
  analytics, crash reporting, ads or update checks. ACCESS_NETWORK_STATE and NEARBY_WIFI_DEVICES are only used to
  reconnect sessions when the network changes.
- **Exported components.** Only the main activity is exported: launcher, shortcut creation, host picking and
  `ssh://` / `telnet://` links. A link only fills in a host to connect to; it never connects without you, and never
  carries credentials into a session.
- **Permissions.** CI fails the build if the release APK requests a permission not in the list in
  `.github/workflows/android.yml`; add one there and here on purpose, with the reason.

## Checks

CodeQL (security and quality queries), Gitleaks over the full history, a MobSF source scan, dependency review on pull
requests, Dependabot, Android Lint, detekt and ktlint. Releases are signed with the TenSeven key, published on GitHub
only, and shipped with `SHA256SUMS`.

## Scope

In scope: anything that could leak keys, passphrases, host lists or session data; components or intents other apps
can reach; the keyboard contract; the build, signing and CI configuration. Problems in ConnectBot, sshlib or termlib
are also worth reporting upstream. Out of scope: bugs in Android or in other apps.
