#!/usr/bin/env bash
# Build the Kotlin framework for Xcode, but skip Gradle when the framework is
# already newer than every Kotlin/build input. This keeps Swift-only and
# asset-only iOS builds fast.
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."
. scripts/env.sh

case "$SDK_NAME" in
  iphoneos*) ARCH=iosArm64 ;;
  *) ARCH=iosSimulatorArm64 ;;
esac
CONFIG=debug
[ "${CONFIGURATION:-Debug}" = "Release" ] && CONFIG=release
case "$ARCH:$CONFIG" in
  iosArm64:debug) TASK=":composeApp:linkDebugFrameworkIosArm64" ;;
  iosArm64:release) TASK=":composeApp:linkReleaseFrameworkIosArm64" ;;
  iosSimulatorArm64:debug) TASK=":composeApp:linkDebugFrameworkIosSimulatorArm64" ;;
  *) TASK=":composeApp:linkReleaseFrameworkIosSimulatorArm64" ;;
esac

FRAMEWORK="composeApp/build/bin/$ARCH/${CONFIG}Framework/BihuaKit.framework"
BINARY="$FRAMEWORK/BihuaKit"

if [ -f "$BINARY" ]; then
  newer=$(find composeApp/src \
    composeApp/build.gradle.kts build.gradle.kts settings.gradle.kts \
    gradle/libs.versions.toml gradle.properties \
    -type f -newer "$BINARY" -print -quit 2>/dev/null || true)
  if [ -z "$newer" ]; then
    echo "BihuaKit is current; skipping Gradle."
    exit 0
  fi
fi

# Worktrees share ~/.gradle. Serialize Gradle starts so parallel Xcode builds
# do not race the journal cache, and retry once after a stale lock.
LOCK="/tmp/bihua-gradle-build.lock"
for _ in $(seq 1 300); do
  if mkdir "$LOCK" 2>/dev/null; then
    trap 'rmdir "$LOCK" 2>/dev/null || true' EXIT
    break
  fi
  sleep 2
done
for attempt in 1 2 3; do
  if ./gradlew "$TASK" --console=plain; then
    exit 0
  fi
  echo "Gradle attempt $attempt failed; retrying after lock release." >&2
  sleep 20
done
exit 1
