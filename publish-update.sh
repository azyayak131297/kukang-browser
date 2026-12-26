#!/usr/bin/env bash
# Publish Kukang Browser update ke GitHub Releases.
# Syarat: repo PUBLIK azyayak131297/kukang-browser sudah ada dan gh sudah login.
# Repo private tidak bisa dipakai: aplikasi/STB tidak punya token GitHub.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
REPO="azyayak131297/kukang-browser"
APK="$(ls -t "$ROOT"/dist/KukangBrowser-B860H-v*-tester.apk | head -1)"
NAME="$(basename "$APK")"
VERSION_NAME="$(echo "$NAME" | sed -E 's/.*-v([0-9.]+)-tester\.apk/\1/')"
VERSION_CODE="$(grep -o 'versionCode="[0-9]*"' "$ROOT/AndroidManifest.xml" | grep -o '[0-9]*')"
SHA="$(sha256sum "$APK" | awk '{print $1}')"
NOTES="${1:-Update Kukang Browser $VERSION_NAME}"
mkdir -p "$ROOT/release"
cat > "$ROOT/release/update.json" <<JSON
{
  "versionCode": $VERSION_CODE,
  "versionName": "$VERSION_NAME",
  "apkUrl": "https://github.com/$REPO/releases/latest/download/$NAME",
  "sha256": "$SHA",
  "notes": "$NOTES"
}
JSON
echo "APK: $NAME"
echo "SHA256: $SHA"
cat "$ROOT/release/update.json"
TAG="v$VERSION_NAME"
if gh release view "$TAG" --repo "$REPO" >/dev/null 2>&1; then
  gh release upload "$TAG" "$APK" "$ROOT/release/update.json" --repo "$REPO" --clobber
else
  gh release create "$TAG" "$APK" "$ROOT/release/update.json" --repo "$REPO" \
    --title "Kukang Browser $TAG" --notes "$NOTES"
fi
echo "Release terbit: https://github.com/$REPO/releases/tag/$TAG"
echo "Aplikasi akan mengecek: https://github.com/$REPO/releases/latest/download/update.json"
