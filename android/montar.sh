#!/bin/bash
# Precisa de: aapt, dalvik-exchange, zipalign, apksigner, libandroid-23-java e JDK (Ubuntu)
# Uso: montar.sh [app|amigos]. Na edicao amigos so mudam o identificador, a pagina e de onde vem as novidades.
set -e; cd "$(dirname "$0")"; E=${1:-app}; J=/usr/lib/android-sdk/platforms/android-23/android.jar; O=out/$E; rm -rf $O; mkdir -p $O/c $O/gen
[ $E = app ] && { P=br.aquathur.app; T=assets; N=Aquathur.apk; } || { P=br.aquathur.amigos; T=assets-amigos; N=Aquathur-amigos.apk; }
sed "s/br.aquathur.app.cartao/$P.cartao/" AndroidManifest.xml > $O/AndroidManifest.xml
aapt package -f -J $O/gen -M $O/AndroidManifest.xml --rename-manifest-package $P -S res -A $T -I $J -0 arsc -F $O/a.apk
javac -encoding UTF-8 -nowarn -source 8 -target 8 -bootclasspath $J -d $O/c $(find src $O/gen -name '*.java') 2>&1 | grep -v warning || true
dalvik-exchange --dex --min-sdk-version=23 --output=$O/classes.dex $O/c
(cd $O && zip -q a.apk classes.dex); zipalign -f -p 4 $O/a.apk $O/b.apk
apksigner sign --ks chave.jks --ks-pass pass:aquathur --min-sdk-version 23 --out $N $O/b.apk; rm -f $N.idsig
