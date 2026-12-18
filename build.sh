#!/bin/bash
set -euo pipefail
T=${GC_TOOLS:-/tmp/gcbuild}
export LD_LIBRARY_PATH=$T/bin/usr/lib/aarch64-linux-gnu/android:$T/bin/usr/lib/aarch64-linux-gnu:$T/bin/usr/lib
export PATH=$T/bin/usr/bin:$PATH
K=$HOME/.local/share/gc-callguard
mkdir -p "$K" build/classes
chmod 700 "$K"
if [ ! -e "$K/release.p12" ]; then
 (umask 077; openssl rand -hex 32 > "$K/pass")
 keytool -genkeypair -keystore "$K/release.p12" -storepass:file "$K/pass" -alias gc -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=GC CALLGUARD'
fi
# Reassemble the original artwork before packaging the WebView assets.
cat artwork/gear.*.b64 | base64 --decode > assets/gear.png
aapt package -f -M AndroidManifest.xml -A assets -S res -I "$T/res.jar" -F build/base.apk
javac -encoding UTF-8 --release 8 -cp "$T/android.jar" -d build/classes src/gc/callguard/*.java
java -Xmx512m -cp "$T/r8.jar" com.android.tools.r8.D8 --lib "$T/android.jar" --min-api 29 --output build build/classes/gc/callguard/*.class
(cd build; zip -q base.apk classes.dex)
zipalign -f 4 build/base.apk build/aligned.apk
sign(){ java -cp "$T/bin/usr/share/java/*" com.android.apksigner.ApkSignerTool "$@"; }
sign sign --ks "$K/release.p12" --ks-pass file:"$K/pass" --out GC-CALLGUARD.apk build/aligned.apk
sign verify --verbose GC-CALLGUARD.apk
