#!/bin/bash
# Compile Ma-Moyenne.apk (Ubuntu 24.04).
# Outils : sudo apt install default-jdk-headless aapt apksigner zipalign dalvik-exchange libandroid-23-java
# Clé de signature : ma-moyenne.jks (à garder privée, jamais sur GitHub). Usage : CLE=/chemin/ma-moyenne.jks ./build.sh
set -euo pipefail
cd "$(dirname "$0")"
VERSION_CODE=2; VERSION_NAME=1.1
CLE="${CLE:-ma-moyenne.jks}"; MDP="${MDP:-mamoyenne}"
[ -f "$CLE" ] || { echo "Clé introuvable : $CLE"; exit 1; }
JAR=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf build; mkdir -p build/classes
javac -nowarn -source 8 -target 8 -bootclasspath "$JAR" -d build/classes app/java/dz/chakib/mamoyenne/*.java
dalvik-exchange --dex --min-sdk-version=24 --output=build/classes.dex build/classes
aapt package -f -M app/AndroidManifest.xml -S app/res -A app/assets -I "$JAR" -0 arsc \
  --min-sdk-version 24 --target-sdk-version 34 --version-code $VERSION_CODE --version-name $VERSION_NAME -F build/brut.apk
(cd build && aapt add brut.apk classes.dex >/dev/null)
zipalign -f -p 4 build/brut.apk build/aligne.apk
apksigner sign --ks "$CLE" --ks-pass "pass:$MDP" --out Ma-Moyenne.apk build/aligne.apk
rm -f Ma-Moyenne.apk.idsig
echo "OK : Ma-Moyenne.apk"
