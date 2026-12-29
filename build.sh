#!/bin/sh
# Builds DualVolume.apk without Gradle.
# Needs: aapt, javac, dalvik-exchange (dx), zipalign, apksigner, zip.
# Usage: ANDROID_JAR=/path/android-34.jar KEYSTORE=/path/k.jks sh build.sh
set -e
: "${ANDROID_JAR:?set ANDROID_JAR to an android.jar (API 30 or newer)}"
: "${KEYSTORE:?set KEYSTORE to your signing keystore}"
AAPT_JAR="${AAPT_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}"
rm -rf obj out gen && mkdir obj out gen
aapt package -f -M AndroidManifest.xml -S res -I "$AAPT_JAR" -J gen -F out/u.apk
javac -nowarn --release 8 -cp "$ANDROID_JAR" -d obj $(find src gen -name '*.java')
dalvik-exchange --dex --min-sdk-version=26 --output=out/classes.dex obj
(cd out && zip -q u.apk classes.dex)
zipalign -f 4 out/u.apk out/aligned.apk
apksigner sign --ks "$KEYSTORE" --out out/DualVolume.apk out/aligned.apk
