#!/bin/sh
set -eu
cd "$(dirname "$0")"
sdk=${ANDROID_HOME:-$HOME/.android/sdk}
PATH="$sdk/build-tools/35.0.0:$PATH"
jar="$sdk/platforms/android-34/android.jar"
out=out
manifest=AndroidManifest.xml
case "${1:-}" in
    --check)
        out=out/check
        mkdir -p "$out"
        manifest="$out/AndroidManifest.xml"
        sed '/category.HOME/d; /category.DEFAULT/d' AndroidManifest.xml > "$manifest"
        set -- --rename-manifest-package local.kids.check
        ;;
    "") set -- ;;
    *) echo "Use build.sh or build.sh --check" >&2; exit 1 ;;
esac
mkdir -p "$out"
store=${SPYROPHONE_KEYSTORE:-}
alias_name=${SPYROPHONE_KEY_ALIAS:-androiddebugkey}
if [ -z "$store" ]; then
    store=$HOME/.android/debug.keystore
    if [ -f .signing/debug.keystore ] || [ ! -f "$store" ]; then
        store=.signing/debug.keystore
    fi
    if [ ! -f "$store" ]; then
        mkdir -p -m 700 .signing
        keytool -genkeypair -keystore "$store" -alias androiddebugkey -keyalg RSA \
            -keysize 2048 -validity 10000 -storepass android -keypass android \
            -dname "CN=Android Debug,O=Android,C=US"
    fi
fi
case "$store" in /*) ;; *) store="$PWD/$store" ;; esac
export SPYROPHONE_KS_PASS=${SPYROPHONE_KS_PASS:-android}
classes=$(mktemp -d "$out/classes.XXXXXX")
trap 'find "$classes" -depth -delete' EXIT
aapt package -f -M "$manifest" -A assets -S res -I "$jar" -J "$out" -F "$out/raw.apk" "$@"
javac --release 8 -Xlint:-options -encoding UTF-8 -cp "$jar" -d "$classes" ./*.java "$out/R.java"
d8 --min-api 10 --lib "$jar" --output "$out" "$classes"/local/kids/*.class
(
    cd "$out"
    aapt add raw.apk classes.dex
    zipalign -f 4 raw.apk aligned.apk
    apksigner sign --ks "$store" --ks-pass env:SPYROPHONE_KS_PASS --ks-key-alias "$alias_name" --out spyrophone.apk aligned.apk
    apksigner verify --min-sdk-version 10 spyrophone.apk
    ls -lh spyrophone.apk
)
