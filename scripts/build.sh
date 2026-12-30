#!/usr/bin/env bash
set -euo pipefail

echo "Building BlendFuel debug APK..."
bash scripts/check_secrets.sh
gradle assembleDebug --no-daemon --max-workers=2

APK_PATH="app/build/outputs/apk/debug/app-debug.apk"
if [[ -f "$APK_PATH" ]]; then
  echo "SUCCESS: APK generated at $APK_PATH"
  ls -lh "$APK_PATH"
else
  echo "ERROR: APK not found at $APK_PATH" >&2
  exit 1
fi
