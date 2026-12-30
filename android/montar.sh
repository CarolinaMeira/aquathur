#!/bin/bash
# Precisa de: aapt, dalvik-exchange, zipalign, apksigner, libandroid-23-java e JDK (Ubuntu)
set -e; cd "$(dirname "$0")"; J=/usr/lib/android-sdk/platforms/android-23/android.jar; rm -rf out; mkdir -p out/c out/gen
aapt package -f -J out/gen -M AndroidManifest.xml -S res -A assets -I $J -0 arsc -F out/a.apk
javac -nowarn -source 8 -target 8 -bootclasspath $J -d out/c $(find src out/gen -name '*.java') 2>&1 | grep -v warning || true
dalvik-exchange --dex --min-sdk-version=23 --output=out/classes.dex out/c
(cd out && zip -q a.apk classes.dex); zipalign -f -p 4 out/a.apk out/b.apk
apksigner sign --ks chave.jks --ks-pass pass:aquathur --min-sdk-version 23 --out Aquathur.apk out/b.apk; rm -f Aquathur.apk.idsig
