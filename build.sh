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
APK="$DIST/KukangBrowser-B860H-v0.3-tester.apk"
rm -rf "$BUILD"
mkdir -p "$BUILD/classes" "$BUILD/dex" "$BUILD/res" "$DIST"

python3 - <<'PY'
from PIL import Image, ImageDraw
import os
root=os.path.expanduser('~/workspace/kukang-browser-b860h')
for size,name in [(192,'ic_launcher.png')]:
    im=Image.new('RGBA',(size,size),(11,16,32,255))
    d=ImageDraw.Draw(im)
    d.rounded_rectangle([8,8,size-8,size-8],radius=36,fill=(18,61,43,255),outline=(242,181,68,255),width=6)
    # simple owl/browser mark
    d.ellipse([48,42,88,92],fill=(255,255,255,255))
    d.ellipse([104,42,144,92],fill=(255,255,255,255))
    d.ellipse([62,58,76,76],fill=(11,16,32,255))
    d.ellipse([118,58,132,76],fill=(11,16,32,255))
    d.polygon([(88,92),(104,92),(96,112)],fill=(242,181,68,255))
    d.rounded_rectangle([42,126,150,154],radius=14,fill=(23,29,51,255),outline=(123,240,174,255),width=4)
    im.save(os.path.join(root,'res/drawable',name))
PY

"$BT/aapt2" compile --dir "$ROOT/res" -o "$BUILD/res.zip"
"$BT/aapt2" link -I "$ANDROID_JAR" --manifest "$ROOT/AndroidManifest.xml" \
  --min-sdk-version 23 --target-sdk-version 28 --version-code 3 --version-name 0.3-tester \
  -o "$BUILD/unsigned.apk" "$BUILD/res.zip"

"$JAVAC" -encoding UTF-8 -source 8 -target 8 -bootclasspath "$ANDROID_JAR" -d "$BUILD/classes" \
  "$ROOT/src/id/kukang/browser/MainActivity.java"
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
