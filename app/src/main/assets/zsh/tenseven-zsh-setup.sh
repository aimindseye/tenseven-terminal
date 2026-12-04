#!/usr/bin/env bash
# TenSeven Terminal: zsh setup for the machine you SSH into (macOS, Debian/Ubuntu, Fedora).
# Installs zsh, Oh My Zsh, zsh-autosuggestions, zsh-syntax-highlighting and Powerlevel10k,
# and keeps a large shared shell history. Safe to run again. Run it as your normal user.
set -euo pipefail

need() {
  local cmd="$1"
  command -v "$cmd" >/dev/null 2>&1
}

if ! need zsh || ! need git; then
  if [[ "$(uname)" == "Darwin" ]]; then
    need git || xcode-select --install || true
  elif need apt-get; then
    sudo apt-get update && sudo apt-get install -y zsh git
  elif need dnf; then
    sudo dnf install -y zsh git
  else
    echo "Install zsh and git with your package manager, then run this again." >&2
    exit 1
  fi
fi

ZSH_DIR="${ZSH:-$HOME/.oh-my-zsh}"
CUSTOM="${ZSH_CUSTOM:-$ZSH_DIR/custom}"

clone() { # clone URL DIR, or update it if it is already there
  local url="$1" dir="$2"
  if [[ -d "$dir/.git" ]]; then
    git -C "$dir" pull --ff-only --quiet || true
  else
    git clone --depth=1 --quiet "$url" "$dir"
  fi
}

clone https://github.com/ohmyzsh/ohmyzsh.git "$ZSH_DIR"
clone https://github.com/zsh-users/zsh-autosuggestions.git "$CUSTOM/plugins/zsh-autosuggestions"
clone https://github.com/zsh-users/zsh-syntax-highlighting.git "$CUSTOM/plugins/zsh-syntax-highlighting"
clone https://github.com/romkatv/powerlevel10k.git "$CUSTOM/themes/powerlevel10k"

ZSHRC="$HOME/.zshrc"
if [[ -f "$ZSHRC" ]] && ! grep -q "TenSeven Terminal zsh setup" "$ZSHRC"; then
  cp "$ZSHRC" "$ZSHRC.before-tenseven.$(date +%Y%m%d%H%M%S)"
fi
if ! grep -q "TenSeven Terminal zsh setup" "$ZSHRC" 2>/dev/null; then
  cat > "$ZSHRC" <<'RC'
# TenSeven Terminal zsh setup (your old file was saved as ~/.zshrc.before-tenseven.*)
if [[ -r "${XDG_CACHE_HOME:-$HOME/.cache}/p10k-instant-prompt-${(%):-%n}.zsh" ]]; then
  source "${XDG_CACHE_HOME:-$HOME/.cache}/p10k-instant-prompt-${(%):-%n}.zsh"
fi
export ZSH="$HOME/.oh-my-zsh"
ZSH_THEME="powerlevel10k/powerlevel10k"
plugins=(git sudo history zsh-autosuggestions zsh-syntax-highlighting)
source "$ZSH/oh-my-zsh.sh"

# History: large, shared between sessions, no duplicates, nothing typed with a leading space.
HISTFILE="$HOME/.zsh_history"
HISTSIZE=50000
SAVEHIST=50000
setopt SHARE_HISTORY HIST_IGNORE_ALL_DUPS HIST_IGNORE_SPACE HIST_REDUCE_BLANKS
# Up/Down search history for what is already typed.
bindkey '^[[A' history-beginning-search-backward
bindkey '^[[B' history-beginning-search-forward
# Accept the grey suggestion with Ctrl+F or the right arrow.
bindkey '^F' autosuggest-accept
ZSH_AUTOSUGGEST_STRATEGY=(history completion)

[[ -f "$HOME/.p10k.zsh" ]] && source "$HOME/.p10k.zsh"
RC
fi

if [[ "${SHELL##*/}" != "zsh" ]]; then
  echo "Making zsh your login shell (you may be asked for your password)."
  chsh -s "$(command -v zsh)" || echo "chsh failed; run: chsh -s $(command -v zsh)" >&2
fi

echo "Done. Reconnect, and Powerlevel10k's wizard starts. Choose 'Yes' when it asks about icons:"
echo "TenSeven Terminal already uses the MesloLGS NF font."
