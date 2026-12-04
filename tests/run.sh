#!/usr/bin/env bash
# Static checks that need no Android SDK: shell scripts, XML resources, and a scan for files that must never be
# committed (keys, keystores, local SDK paths). CI runs this in .github/workflows/checks.yml.
set -euo pipefail
cd "$(dirname "$0")/.."

fail=0

echo "== shellcheck"
mapfile -t scripts < <(git ls-files '*.sh')
if ((${#scripts[@]})); then
    shellcheck "${scripts[@]}" || fail=1
fi

echo "== xmllint"
mapfile -t xml < <(git ls-files '*.xml' ':!:termlib/src/main/cpp/**')
for f in "${xml[@]}"; do
    xmllint --noout "$f" || fail=1
done

echo "== forbidden files"
if git ls-files | grep -E '(^|/)(keystore\.properties|local\.properties)$|\.(jks|keystore|p12|pem)$'; then
    echo "A key, keystore or local SDK file is tracked; remove it from git." >&2
    fail=1
fi

echo "== no backup of hosts or keys"
if ! grep -q 'android:allowBackup="false"' app/src/main/AndroidManifest.xml; then
    echo "allowBackup must stay false: hosts, known hosts and private keys must not leave the phone." >&2
    fail=1
fi

exit "$fail"
