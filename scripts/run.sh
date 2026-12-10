#!/usr/bin/env bash
# Запуск: ./run.sh --login alice --password qwerty --action read --resource A.B --volume 10
cd "$(dirname "$0")/.."
[ -f app.jar ] || ./scripts/build.sh >&2
java -jar app.jar "$@"
exit $?
