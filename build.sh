#!/usr/bin/env bash
set -Eeuo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT"
fail() { printf '[Momentum Build] HATA: %s\n' "$*" >&2; exit 1; }

command -v java >/dev/null 2>&1 || fail 'JDK 21 bulunamadi.'
JAVA_VERSION="$(java -version 2>&1 | awk -F '"' '/version/ {print $2; exit}')"
JAVA_MAJOR="${JAVA_VERSION%%.*}"
[[ "$JAVA_MAJOR" == '21' ]] || fail "Java 21 gerekli; bulunan: ${JAVA_VERSION:-bilinmiyor}"

if [[ -x ./gradlew ]]; then
  GRADLE=(./gradlew)
elif command -v gradle >/dev/null 2>&1; then
  GRADLE=(gradle)
else
  fail 'Gradle bulunamadi. Bilgisayarda Gradle 9.2.1 kurun veya telefondan GitHub Actions > Build Fabric Mod > Run workflow adimlarini izleyin.'
fi

printf '[Momentum Build] Java %s kullaniliyor.\n' "$JAVA_VERSION"
"${GRADLE[@]}" --no-daemon --no-configuration-cache --stacktrace clean build

shopt -s nullglob
JARS=()
for file in build/libs/*.jar; do
  [[ "$file" == *-sources.jar || "$file" == *-dev.jar ]] || JARS+=("$file")
done
(( ${#JARS[@]} == 1 )) || fail "Tam olarak bir kurulabilir JAR bekleniyordu; bulunan: ${#JARS[@]}"
printf '\n[Momentum Build] Derleme tamamlandi: %s\n' "${JARS[0]}"
