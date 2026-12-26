#!/bin/sh
set -eu

fixture=$(mktemp -d)
trap 'rm -rf "$fixture"' EXIT
cp "$(dirname "$0")/../install.sh" "$fixture/install.sh"
export ANDROID_HOME="$fixture/sdk"
export LOG="$fixture/adb.log"
unset SPYROPHONE_SERIAL ANDROID_SERIAL
mkdir -p "$ANDROID_HOME/build-tools/35.0.0" "$ANDROID_HOME/platform-tools" "$fixture/out/check"
printf '%s\n' production > "$fixture/out/spyrophone.apk"
printf '%s\n' check > "$fixture/out/check/spyrophone.apk"

cat > "$ANDROID_HOME/build-tools/35.0.0/aapt" <<'MOCK'
#!/bin/sh
case "$2/$3" in
    badging/out/check/spyrophone.apk) printf "%s\n" "package: name='local.kids.check'" ;;
    badging/out/spyrophone.apk)
        app=local.kids
        [ "$SCENARIO" != wrong-package ] || app=local.kids.check
        printf "%s\n" "package: name='$app'" "sdkVersion:'10'" "targetSdkVersion:'10'"
        ;;
    xmltree/out/spyrophone.apk) printf "%s\n" 'android.intent.category.HOME' ;;
    *) exit 99 ;;
esac
MOCK
cat > "$ANDROID_HOME/build-tools/35.0.0/apksigner" <<'MOCK'
#!/bin/sh
[ "$*" = "verify --min-sdk-version 10 $4" ] && [ "$SCENARIO" != unsigned ]
MOCK
cat > "$ANDROID_HOME/platform-tools/adb" <<'MOCK'
#!/bin/sh
set -eu
if [ "$*" = get-serialno ]; then
    printf '%s\n' 'autodetect get-serialno' >> "$LOG"
    case "$SCENARIO" in
        multiple|no-device) exit 1 ;;
        unknown-serial) printf 'unknown\n' ;;
        *) printf 'test-device\r\n' ;;
    esac
    exit 0
fi
[ "$1" = -s ] && [ "$2" = test-device ] || exit 99
shift 2
printf '%s\n' "$*" >> "$LOG"
case "$*" in
    get-state)
        case "$SCENARIO" in
            offline) exit 1 ;;
            unauthorized) printf 'unauthorized\n' ;;
            *) printf 'device\n' ;;
        esac
        ;;
    get-serialno)
        if [ "$SCENARIO" = wrong-serial ]; then
            printf 'OTHER\n'
        else
            printf 'test-device\r\n'
        fi
        ;;
    'shell getprop ro.product.model')
        [ "$SCENARIO" = wrong-model ] && printf 'OTHER\r\n' || printf 'GT-S6102\r\n'
        ;;
    'shell getprop ro.build.version.release')
        [ "$SCENARIO" = wrong-release ] && printf '2.3.5\r\n' || printf '2.3.6\r\n'
        ;;
    'shell getprop ro.build.version.sdk')
        [ "$SCENARIO" = wrong-sdk ] && printf '11\r\n' || printf '10\r\n'
        ;;
    'install -r out/spyrophone.apk')
        [ "$SCENARIO" != install-error ] || exit 1
        if [ "$SCENARIO" = install-failure ]; then
            printf 'Failure [INSTALL_FAILED_UPDATE_INCOMPATIBLE]\r\n'
        else
            printf '100%% copied\r\nSuccess\r\n'
        fi
        ;;
    'shell pm path local.kids')
        [ "$SCENARIO" != production-missing ] || exit 0
        printf 'package:/data/app/local.kids-1.apk\r\n'
        ;;
    'shell pm list packages local.kids.check')
        [ "$SCENARIO" != check-absent ] || exit 0
        printf 'package:local.kids.check\r\n'
        ;;
    'shell pm path local.kids.check') printf 'package:/data/app/local.kids.check-1.apk\r\n' ;;
    'pull /data/app/local.kids.check-1.apk '*)
        if [ "$SCENARIO" = check-mismatch ]; then
            printf 'different\n' > "$3"
        else
            cp "$ANDROID_HOME/../out/check/spyrophone.apk" "$3"
        fi
        ;;
    'uninstall local.kids.check')
        [ "$SCENARIO" = uninstall-failure ] && printf 'Failure\r\n' || printf 'Success\r\n'
        ;;
    *) exit 99 ;;
esac
MOCK
chmod +x "$ANDROID_HOME"/build-tools/35.0.0/* "$ANDROID_HOME/platform-tools/adb"

run() {
    expected=$1
    export SCENARIO=$2
    shift 2
    : > "$LOG"
    status=0
    "$fixture/install.sh" "$@" > "$fixture/output" 2>&1 || status=$?
    if [ "$status" -ne "$expected" ]; then
        printf '%s: expected exit %s, got %s\n' "$SCENARIO" "$expected" "$status" >&2
        cat "$fixture/output" >&2
        exit 1
    fi
}

assert_absent() {
    if grep "$@" >&2; then
        printf '%s: unexpected output\n' "$SCENARIO" >&2
        exit 1
    fi
}

for scenario in wrong-package unsigned; do
    run 1 "$scenario" --remove-check
    test ! -s "$LOG"
done

for scenario in multiple no-device unknown-serial offline unauthorized wrong-serial wrong-model wrong-release wrong-sdk; do
    run 1 "$scenario" --remove-check
    assert_absent -E '^(install|uninstall) ' "$LOG"
done

(
    export SPYROPHONE_SERIAL=test-device ANDROID_SERIAL=other-device
    run 0 multiple
    assert_absent '^autodetect ' "$LOG"
)

(
    export ANDROID_SERIAL=test-device
    run 0 multiple
    assert_absent '^autodetect ' "$LOG"
)

for scenario in install-error install-failure production-missing; do
    run 1 "$scenario" --remove-check
    grep -Fxq 'install -r out/spyrophone.apk' "$LOG"
    assert_absent local.kids.check "$LOG"
done

run 0 success
grep -Fxq 'autodetect get-serialno' "$LOG"
grep -Fxq 'shell pm path local.kids' "$LOG"
grep -q 'Спайрофон установлен' "$fixture/output"
assert_absent local.kids.check "$LOG"

run 0 check-absent --remove-check
grep -Fxq 'shell pm list packages local.kids.check' "$LOG"
assert_absent -E '^(pull|uninstall) ' "$LOG"

run 1 check-mismatch --remove-check
grep -q '^pull /data/app/local.kids.check-1.apk ' "$LOG"
assert_absent '^uninstall ' "$LOG"

run 1 uninstall-failure --remove-check
grep -Fxq 'uninstall local.kids.check' "$LOG"
assert_absent 'Тестовая сборка удалена' "$fixture/output"

run 0 success --remove-check
install_line=$(grep -nFx 'install -r out/spyrophone.apk' "$LOG" | cut -d: -f1)
verify_line=$(grep -nFx 'shell pm path local.kids' "$LOG" | cut -d: -f1)
cleanup_line=$(grep -nFx 'uninstall local.kids.check' "$LOG" | cut -d: -f1)
test "$install_line" -lt "$verify_line"
test "$verify_line" -lt "$cleanup_line"
grep -q 'Тестовая сборка удалена' "$fixture/output"
printf '%s\n' 'Installer mock checks passed'
