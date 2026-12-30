#!/bin/bash
# Build Shakhawat AI APK without Gradle.
# Needs: JDK 17 (JAVA_HOME) and Android SDK (ANDROID_HOME) with build-tools 34.
set -e
export PATH="$JAVA_HOME/bin:$PATH"
BT="$ANDROID_HOME/build-tools/34.0.0"
AJAR="$ANDROID_HOME/platforms/android-34/android.jar"
APP="$(cd "$(dirname "$0")" && pwd)/app"
OUT="$(cd "$(dirname "$0")" && pwd)/build"
rm -rf "$OUT" && mkdir -p "$OUT/classes" "$OUT/gen" "$OUT/dex"
"$BT/aapt2" compile --dir "$APP/res" -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/unsigned.apk" -I "$AJAR" --manifest "$APP/AndroidManifest.xml" --java "$OUT/gen" "$OUT/res.zip"
find "$APP/src" "$OUT/gen" -name "*.java" > "$OUT/sources.txt"
javac -encoding UTF-8 -source 8 -target 8 -cp "$AJAR" -d "$OUT/classes" @"$OUT/sources.txt"
"$BT/d8" --lib "$AJAR" --output "$OUT/dex" $(find "$OUT/classes" -name "*.class")
cd "$OUT" && zip -q unsigned.apk -j dex/classes.dex
"$BT/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
# Debug signing only. Create your own debug keystore if you do not have one.
# Never commit your keystore or passwords to GitHub.
if [ ! -f "$OUT/debug.keystore" ]; then
  keytool -genkeypair -v -keystore "$OUT/debug.keystore" -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
fi
"$BT/apksigner" sign --ks "$OUT/debug.keystore" --out "$OUT/shakhawat-ai.apk" "$OUT/aligned.apk"
"$BT/apksigner" verify --verbose "$OUT/shakhawat-ai.apk"
ls -lh "$OUT/shakhawat-ai.apk"
