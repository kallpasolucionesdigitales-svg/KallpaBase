#!/usr/bin/env bash
# Ejecuta los tests instrumentados en el emulador de CI con diagnostico.
#
# La accion `reactivecircus/android-emulator-runner` ejecuta cada linea del
# input `script` en un `sh -c` distinto, por eso la logica vive en este archivo
# y el workflow lo invoca como una sola linea: `bash .github/scripts/instrumented-tests.sh`.
set -uo pipefail

WORKSPACE="${GITHUB_WORKSPACE:-$(pwd)}"
LOGCAT_FILE="$WORKSPACE/logcat-instrumented.txt"

# El runner de Android aborta el test culpable a los 3 minutos; el timeout
# externo acota el job completo si el cuelgue es del runner o del emulador.
adb logcat -c || true
adb logcat -v threadtime \
  "TestRunner:V" "ActivityManager:I" "ActivityTaskManager:I" "AndroidRuntime:V" "*:W" \
  > "$LOGCAT_FILE" 2>&1 &
LOGCAT_PID=$!

STATUS=0
timeout --signal=INT --kill-after=60s 1800 \
  ./gradlew --no-daemon connectedAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.timeout_msec=180000 || STATUS=$?

kill "$LOGCAT_PID" 2>/dev/null || true
wait "$LOGCAT_PID" 2>/dev/null || true

if [ "$STATUS" -ne 0 ]; then
  timeout 60 adb shell ps -A > "$WORKSPACE/device-ps.txt" 2>&1 || true
  timeout 60 adb shell dumpsys activity activities > "$WORKSPACE/device-activities.txt" 2>&1 || true
fi

# Deja en el log de GitHub el nombre del ultimo test ejecutado, para no depender
# de descargar el artefacto con el logcat completo.
if [ -f "$LOGCAT_FILE" ]; then
  echo "::group::Ultimos eventos TestRunner"
  grep -a "TestRunner" "$LOGCAT_FILE" | tail -n 40 || true
  echo "::endgroup::"
fi

exit "$STATUS"
