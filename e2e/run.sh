#!/usr/bin/env bash
# בדיקת האמולטור: מתקין את האפליקציה ואת בדיקת ה-Compose ומריץ אותה.
# שימוש: e2e/run.sh <תיקיית ה-APKs>
set -uo pipefail
DIR="$(realpath "$1")"
ROOT="$(cd "$(dirname "$0")" && pwd)"
OUT="$ROOT/out"
PKG=com.ibfix.sixtytwo
rm -rf "$OUT" && mkdir -p "$OUT"

adb wait-for-device
until [ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = "1" ]; do sleep 2; done
adb shell input keyevent 82 || true

adb install -r -g "$DIR/app-debug.apk" || exit 1
adb install -r -g "$DIR/app-debug-androidTest.apk" || exit 1
adb logcat -c || true
adb logcat > "$OUT/logcat.txt" 2>&1 &
LOGPID=$!

adb shell am instrument -w -r -e class "$PKG.SmokeTest" "$PKG.test/androidx.test.runner.AndroidJUnitRunner" | tee "$OUT/instrument.txt"

adb exec-out screencap -p > "$OUT/final.png" || true
adb pull "/sdcard/Android/data/$PKG/files/shots" "$OUT/shots" > /dev/null 2>&1 || true
kill $LOGPID 2>/dev/null || true

if grep -q "OK (1 test)" "$OUT/instrument.txt"; then
  echo "E2E PASSED"
  exit 0
fi
echo "E2E FAILED"
exit 1
