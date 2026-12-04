# Changelog

## 0.1.0 (unreleased)

- First version: ConnectBot 1.10.9 fork, renamed TenSeven Terminal (`io.github.aimindseye.tenseven.terminal`).
- Removed the Google Play flavor; GitHub-install only.
- Vendored termlib 0.1.0 and made its input view follow TenSeven Keyboard's terminal contract.
- Passphrase-protected keys are stored with AES-256-GCM and PBKDF2-HMAC-SHA256 instead of ConnectBot's AES-128-CBC.
- Optional Menu-as-Ctrl / Back-as-Esc keys ported from Sable Terminal (off by default).
