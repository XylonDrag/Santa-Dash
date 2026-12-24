#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
JDK=~/workspace/innerspace_apk/jdk-17.0.21.1+2/bin
BT=~/workspace/tdkr/bridge/tools/build-tools-r34/android-14
AJAR=~/workspace/butler_assistant/deps/android-34/android.jar
export PATH="$JDK:$BT:$PATH"
OUT=build/v1; rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/dex" "$OUT/gen"
aapt2 compile --dir app/src/main/res -o "$OUT/res.zip"
aapt2 link -o "$OUT/unsigned.apk" -I "$AJAR" --manifest app/src/main/AndroidManifest.xml -A app/src/main/assets --java "$OUT/gen" "$OUT/res.zip"
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$AJAR" -d "$OUT/classes" "$OUT/gen/com/jesse/santadash/R.java" app/src/main/java/com/jesse/santadash/*.java
d8 --min-api 26 --lib "$AJAR" --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')
(cd "$OUT/dex" && zip -q ../unsigned.apk classes.dex)
zipalign -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
if [ ! -f santa.keystore ]; then keytool -genkeypair -keystore santa.keystore -alias santa -keyalg RSA -keysize 2048 -validity 10000 -storepass santa-dash-v1 -keypass santa-dash-v1 -dname "CN=Santa Dash, O=Jesse, C=US"; fi
mkdir -p ~/workspace/your_files/santa-dash
apksigner sign --ks santa.keystore --ks-pass pass:santa-dash-v1 --key-pass pass:santa-dash-v1 --out ~/workspace/your_files/santa-dash/Santa_Dash_v1.apk "$OUT/aligned.apk"
apksigner verify --verbose ~/workspace/your_files/santa-dash/Santa_Dash_v1.apk
aapt2 dump badging ~/workspace/your_files/santa-dash/Santa_Dash_v1.apk | head -8
ls -lh ~/workspace/your_files/santa-dash/Santa_Dash_v1.apk; sha256sum ~/workspace/your_files/santa-dash/Santa_Dash_v1.apk
