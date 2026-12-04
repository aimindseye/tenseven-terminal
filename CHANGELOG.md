# Changelog

## 0.1.0 (unreleased)

- First version: ConnectBot 1.10.9 fork, renamed TenSeven Terminal (`io.github.aimindseye.tenseven.terminal`).
- Removed the Google Play flavor; GitHub-install only.
- Vendored termlib 0.1.0 and made its input view follow TenSeven Keyboard's terminal contract.
- Passphrase-protected keys are stored with AES-256-GCM and PBKDF2-HMAC-SHA256 instead of ConnectBot's AES-128-CBC.
- Optional Menu-as-Ctrl / Back-as-Esc keys ported from Sable Terminal (off by default).
- Bundled MesloLGS NF (Nerd Font) as the default terminal font, so Powerlevel10k / Oh My Zsh icons render offline.
- TenSeven colour themes: TenSeven Dark (new default), OLED Amber, Green Phosphor, Catppuccin Mocha, Tokyo Night,
  One Dark, High Contrast. ConnectBot's old default is listed as "Classic".
- Help, Zsh setup: a copy-paste script that installs zsh, Oh My Zsh, zsh-autosuggestions, zsh-syntax-highlighting and
  Powerlevel10k on the host.
- Optional per-host command history, off by default, stored only on the phone.
- Settings, TenSeven: switches for Menu as Ctrl and command history.
