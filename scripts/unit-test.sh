#!/usr/bin/env bash
# Запуск модульных тестов JUnit 5 без Gradle/Maven.
set -euo pipefail
cd "$(dirname "$0")/.."

CLI_JAR="lib/kotlinx-cli-jvm-0.3.6.jar"
JUNIT_JAR="lib/junit-platform-console-standalone-1.12.2.jar"

# Windows использует ';' в classpath, Linux/macOS — ':'.
case "$(uname -s 2>/dev/null || echo unknown)" in
  MINGW*|MSYS*|CYGWIN*) CP_SEP=';' ;;
  *) CP_SEP=':' ;;
esac

if [[ ! -f "$CLI_JAR" ]]; then
  echo "Не найден $CLI_JAR. Проверьте наличие библиотеки в папке lib/." >&2
  exit 1
fi
if [[ ! -f "$JUNIT_JAR" ]]; then
  echo "Не найден $JUNIT_JAR. Поместите JUnit Console Standalone в lib/." >&2
  exit 1
fi

mkdir -p build
kotlinc src/Main.kt tests/MainTest.kt \
  -cp "${CLI_JAR}${CP_SEP}${JUNIT_JAR}" \
  -include-runtime -d build/tests.jar

java -jar "$JUNIT_JAR" execute \
  --class-path "build/tests.jar${CP_SEP}${CLI_JAR}" \
  --scan-class-path \
  --details=tree
