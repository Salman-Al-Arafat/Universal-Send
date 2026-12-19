#!/usr/bin/env bash
# Build Universal Send APK without Gradle.
# Tools: Android SDK build-tools 34.0.0 (aapt2/apksigner/zipalign), javac, D8 (r8 jar).
set -euo pipefail
export PATH="$HOME/workspace/jdk17/bin:$PATH"

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
APP="$ROOT/android"
SDK="$HOME/workspace/android-sdk"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
BT="$SDK/build-tools/34.0.0"
R8_JAR="$HOME/workspace/saa-remote/tools/r8-8.7.18.jar"
KEYSTORE="${KEYSTORE:-$ROOT/universalsend.keystore}"
: "${KEYSTORE_PASSWORD:?Set KEYSTORE_PASSWORD}"
OUT_APK="$HOME/workspace/your_files/Universal-Send-v10.0.apk"
BUILD="$APP/build"

rm -rf "$BUILD"
mkdir -p "$BUILD/res" "$BUILD/gen" "$BUILD/classes" "$BUILD/dex" "$(dirname "$OUT_APK")"

# 1) Compile + link resources, generate R.java and unsigned APK
"$BT/aapt2" compile --dir "$APP/res" -o "$BUILD/res/res.zip"
"$BT/aapt2" link \
  -o "$BUILD/unsigned.apk" \
  -I "$ANDROID_JAR" \
  --manifest "$APP/AndroidManifest.xml" \
  --java "$BUILD/gen" \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 101 --version-name 10.0 \
  "$BUILD/res/res.zip"

# 2) Compile Java against android.jar (Java 8 source level)
find "$APP/src" "$BUILD/gen" -name '*.java' > "$BUILD/sources.txt"
javac -encoding UTF-8 -source 8 -target 8 \
  -bootclasspath "$ANDROID_JAR" \
  -d "$BUILD/classes" @"$BUILD/sources.txt"

# 3) Dex with D8
java -cp "$R8_JAR" com.android.tools.r8.D8 \
  --lib "$ANDROID_JAR" --min-api 26 \
  --output "$BUILD/dex" \
  $(find "$BUILD/classes" -name '*.class')

# 4) Add classes.dex, zipalign, sign
cp "$BUILD/unsigned.apk" "$BUILD/with-dex.apk"
(cd "$BUILD/dex" && zip -q "$BUILD/with-dex.apk" classes.dex)
"$BT/zipalign" -f -p 4 "$BUILD/with-dex.apk" "$BUILD/aligned.apk"

if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -keystore "$KEYSTORE" -alias universalsend \
    -storepass "$KEYSTORE_PASSWORD" -keypass "$KEYSTORE_PASSWORD" \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Salman Al Arafat, O=Universal Send, C=BD"
fi

# v1+v2+v3 all enabled: some OEM installers report "corrupted" when v1 (JAR)
# signing is missing even though v2/v3 verify. v4 off so no .idsig sidecar.
rm -f "$OUT_APK" "$OUT_APK.idsig"
"$BT/apksigner" sign \
  --ks "$KEYSTORE" --ks-key-alias universalsend \
  --ks-pass "$KEYSTORE_PASSWORD" --key-pass "$KEYSTORE_PASSWORD" \
  --v1-signing-enabled false --v2-signing-enabled true \
  --v3-signing-enabled true --v4-signing-enabled false \
  --out "$OUT_APK" "$BUILD/aligned.apk"
rm -f "$OUT_APK.idsig"

"$BT/apksigner" verify --verbose --print-certs "$OUT_APK"
"$BT/aapt" dump badging "$OUT_APK" | head -n 20
ls -lh "$OUT_APK"
echo "Built: $OUT_APK"
