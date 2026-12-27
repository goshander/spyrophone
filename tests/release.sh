#!/bin/sh
set -eu
sdk=${ANDROID_HOME:-$HOME/.android/sdk}
PATH="$sdk/build-tools/35.0.0:$PATH"
apk=${1:-out/spyrophone.apk}
expected=b0630a6ddfbee3a8a291d1043fbbbbbaa6da6a14ff2bd39d478cf0cd70a8767d
signature=$(apksigner verify --min-sdk-version 10 --verbose --print-certs "$apk")
fingerprint=$(printf '%s\n' "$signature" | sed -n 's/^Signer #[0-9][0-9]* certificate SHA-256 digest: //p')
if [ "$fingerprint" != "$expected" ]; then
    echo "This certificate cannot update the installed Spyrophone release" >&2
    exit 1
fi
printf '%s\n' "$signature" | grep -Fq 'Verified using v1 scheme (JAR signing): true'
info=$(aapt dump badging "$apk")
if ! printf '%s\n' "$info" | grep -Fq "package: name='local.kids' versionCode='5' versionName='3.2' "; then
    echo "Expected the production Spyrophone 3.2 package" >&2
    exit 1
fi
printf '%s\n' "$info" | grep -Fxq "sdkVersion:'10'"
printf '%s\n' "$info" | grep -Fxq "targetSdkVersion:'10'"
manifest=$(aapt dump xmltree "$apk" AndroidManifest.xml)
printf '%s\n' "$manifest" | grep -Fq 'android.intent.category.HOME'
if printf '%s\n' "$manifest" | grep -Fq 'E: uses-permission'; then
    echo "Unexpected Android permission in release" >&2
    exit 1
fi
printf '%s\n' "Verified Spyrophone 3.2 release identity, API 10 signature and permission-free Home manifest"
