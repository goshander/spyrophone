#!/bin/sh
set -eu

fail() {
    printf '%s\n' "$*" >&2
    exit 1
}

case "$#:${1:-}" in
    0:) ;;
    1:--remove-check) ;;
    *) fail "Используйте ./install.sh или ./install.sh --remove-check" ;;
esac
remove_check=${1:-}

cd "$(dirname "$0")"
sdk=${ANDROID_HOME:-$HOME/.android/sdk}
PATH="$sdk/build-tools/35.0.0:$sdk/platform-tools:$PATH"

serial=${SPYROPHONE_SERIAL:-${ANDROID_SERIAL:-}}
apk=out/spyrophone.apk
check_apk=out/check/spyrophone.apk

device() {
    adb -s "$serial" "$@"
}

device_text() {
    result=$(device "$@") || return 1
    printf '%s\n' "$result" | tr -d '\r'
}

package_name() {
    sed -n "s/^package: name='\([^']*\)'.*/\1/p"
}

package_path() {
    path_result=$(device_text shell pm path "$1") || return 1
    case "$path_result" in
        package:/*) path_result=${path_result#package:} ;;
        *) return 1 ;;
    esac
    case "$path_result" in
        *[!a-zA-Z0-9_./-]*) return 1 ;;
        *.apk) printf '%s\n' "$path_result" ;;
        *) return 1 ;;
    esac
}

for tool in adb aapt apksigner; do
    command -v "$tool" >/dev/null 2>&1 || fail "Не найдена команда $tool. Проверьте Android SDK"
done
[ -f "$apk" ] || fail "Сначала соберите Spyrophone командой sh build.sh"
badging=$(aapt dump badging "$apk") || fail "Не удалось прочитать $apk"
name=$(printf '%s\n' "$badging" | package_name)
[ "$name" = local.kids ] || fail "В $apk должен быть пакет local.kids"
printf '%s\n' "$badging" | grep -Fxq "sdkVersion:'10'" || fail "APK должен поддерживать API 10"
printf '%s\n' "$badging" | grep -Fxq "targetSdkVersion:'10'" || fail "APK должен быть собран для API 10"
manifest=$(aapt dump xmltree "$apk" AndroidManifest.xml) || fail "Не удалось прочитать манифест $apk"
case "$manifest" in
    *android.intent.category.HOME*) ;;
    *) fail "APK должен содержать домашний экран Spyrophone" ;;
esac
apksigner verify --min-sdk-version 10 "$apk" || fail "Подпись APK не прошла проверку для API 10"

if [ -z "$serial" ]; then
    detected_serial=$(adb get-serialno) || fail "Connect one device or set SPYROPHONE_SERIAL or ANDROID_SERIAL"
    serial=$(printf '%s\n' "$detected_serial" | tr -d '\r')
    case "$serial" in
        ''|unknown|*[[:space:]]*) fail "Could not detect a device serial. Set SPYROPHONE_SERIAL or ANDROID_SERIAL" ;;
    esac
fi
[ "$(device_text get-state)" = device ] || fail "Подключите телефон $serial с включенной отладкой по USB"
[ "$(device_text get-serialno)" = "$serial" ] || fail "Серийный номер телефона не совпадает"
[ "$(device_text shell getprop ro.product.model)" = GT-S6102 ] || fail "Требуется Samsung GT-S6102"
[ "$(device_text shell getprop ro.build.version.release)" = 2.3.6 ] || fail "Требуется Android 2.3.6"
[ "$(device_text shell getprop ro.build.version.sdk)" = 10 ] || fail "Требуется Android API 10"

installed=$(device_text install -r "$apk") || fail "Установка Spyrophone не удалась"
printf '%s\n' "$installed" | grep -Fxq Success || fail "Установка Spyrophone не подтверждена: $installed"
package_path local.kids >/dev/null || fail "Телефон не подтвердил наличие пакета local.kids"
printf '%s\n' "Спайрофон установлен с сохранением данных"
printf '%s\n' "Если при нажатии Home появится выбор, отметьте использование по умолчанию и выберите «Спайрофон»"

[ -n "$remove_check" ] || exit 0
packages=$(device_text shell pm list packages local.kids.check) || fail "Не удалось проверить наличие тестовой сборки"
if ! printf '%s\n' "$packages" | grep -Fxq 'package:local.kids.check'; then
    unexpected=$(printf '%s\n' "$packages" | sed '/^package:[a-zA-Z0-9_.]*$/d')
    [ -z "$unexpected" ] || fail "Не удалось подтвердить наличие тестовой сборки: $unexpected"
    exit 0
fi
[ -f "$check_apk" ] || fail "Для удаления тестовой сборки нужен ее точный локальный APK: $check_apk"
check_badging=$(aapt dump badging "$check_apk") || fail "Не удалось прочитать $check_apk"
check_name=$(printf '%s\n' "$check_badging" | package_name)
[ "$check_name" = local.kids.check ] || fail "Локальный тестовый APK содержит другой пакет"
apksigner verify --min-sdk-version 10 "$check_apk" || fail "Подпись тестового APK не прошла проверку"
check_path=$(package_path local.kids.check) || fail "Не удалось определить путь тестовой сборки на телефоне"
scratch=$(mktemp -d)
trap 'rm -f "$scratch/installed.apk"; rmdir "$scratch"' EXIT
device pull "$check_path" "$scratch/installed.apk" >/dev/null || fail "Не удалось получить тестовый APK с телефона"
cmp -s "$check_apk" "$scratch/installed.apk" || fail "Тестовый APK на телефоне отличается от локального"
removed=$(device_text uninstall local.kids.check) || fail "Не удалось удалить тестовую сборку"
printf '%s\n' "$removed" | grep -Fxq Success || fail "Телефон не подтвердил удаление тестовой сборки: $removed"
printf '%s\n' "Тестовая сборка удалена"
