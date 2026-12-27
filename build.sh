#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
TOOLS="$HOME/workspace/apk-unpacker-studio/.tools"
export JAVA_HOME="$TOOLS/jdk"
export PATH="$JAVA_HOME/bin:$PATH"
JAVA="$TOOLS/jdk/bin/java"
JAVAC="$TOOLS/jdk/bin/javac"
KEYTOOL="$TOOLS/jdk/bin/keytool"
BT="$TOOLS/android-sdk/build-tools/34.0.0"
ANDROID_JAR="$TOOLS/android-sdk/platforms/android-34/android.jar"
BUILD="$ROOT/build"
DIST="$ROOT/dist"
APK="$DIST/KukangBrowser-B860H-v0.15-tester.apk"
rm -rf "$BUILD"
mkdir -p "$BUILD/classes" "$BUILD/dex" "$BUILD/res" "$DIST"

# ikon launcher: res/drawable/ic_launcher.png (wajah kukang)

"$BT/aapt2" compile --dir "$ROOT/res" -o "$BUILD/res.zip"
"$BT/aapt2" link -I "$ANDROID_JAR" --manifest "$ROOT/AndroidManifest.xml" \
  --min-sdk-version 23 --target-sdk-version 28 --version-code 15 --version-name 0.15-tester \
  -o "$BUILD/unsigned.apk" "$BUILD/res.zip"

"$JAVAC" -encoding UTF-8 -source 8 -target 8 -bootclasspath "$ANDROID_JAR" -d "$BUILD/classes" \
  "$ROOT/src/id/kukang/browser/MainActivity.java" "$ROOT/src/id/kukang/browser/UpdateFileProvider.java"
"$BT/d8" --lib "$ANDROID_JAR" --min-api 23 --output "$BUILD/dex" \
  $(find "$BUILD/classes" -name '*.class' | sort)

cp "$BUILD/unsigned.apk" "$BUILD/with-dex.apk"
(cd "$BUILD/dex" && zip -q "$BUILD/with-dex.apk" classes.dex)
"$BT/zipalign" -f 4 "$BUILD/with-dex.apk" "$BUILD/aligned.apk"

if [ ! -f "$ROOT/debug.keystore" ]; then
  "$KEYTOOL" -genkeypair -keystore "$ROOT/debug.keystore" -storepass "${KEYSTORE_PASS:-android}" -keypass "${KEYSTORE_PASS:-android}" \
    -alias kukangdebug -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Kukang Browser Tester, O=Local, C=ID" >/dev/null
fi
"$BT/apksigner" sign --ks "$ROOT/debug.keystore" --ks-pass "pass:${KEYSTORE_PASS:-android}" --key-pass "pass:${KEYSTORE_PASS:-android}" \
  --out "$APK" "$BUILD/aligned.apk"
"$BT/apksigner" verify --verbose "$APK"
"$BT/aapt2" dump badging "$APK" | head -20
ls -lh "$APK"
sha256sum "$APK"
unzip -l "$APK"
