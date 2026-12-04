#!/usr/bin/env bash
# Verifies the legacy migration test cases against a real JDK 8 and JDK 25.
#   JAVA8_HOME=/path/to/jdk8 JAVA25_HOME=/path/to/jdk25 scripts/verify-legacy.sh
# Expected: every file compiles on 8; syntax/removedapi files fail on 25;
# runtime cases are all OK on 8 and BROKEN on 25; deprecated cases fail with -Werror on 25.
set -uo pipefail

: "${JAVA8_HOME:?set JAVA8_HOME}"
: "${JAVA25_HOME:?set JAVA25_HOME}"
cd "$(dirname "$0")/.."
SRC=src/main/java/com/demo/shop/legacy
OUT=$(mktemp -d)
mkdir -p "$OUT/c"   # javac 8 does not create the -d directory
FAILS=0

check() { # name expected actual
  if [ "$2" = "$3" ]; then echo "  PASS  $1"; else echo "  FAIL  $1 (expected $2, got $3)"; FAILS=$((FAILS + 1)); fi
}
compiles() { # javac_home extra-args files...
  local home=$1; shift; local args=$1; shift
  "$home/bin/javac" -encoding UTF-8 -nowarn $args -d "$OUT/c" "$@" >/dev/null 2>&1 && echo yes || echo no
}

echo "== Java 8 compiles everything"
check "all legacy sources on javac 8" yes "$(compiles "$JAVA8_HOME" "" $(find $SRC -name '*.java'))"

echo "== Java 25 rejects syntax and removed-API cases"
for f in $SRC/syntax/*.java $SRC/removedapi/*.java; do
  check "$(basename "$f") on javac 25" no "$(compiles "$JAVA25_HOME" "" "$f")"
done

echo "== Java 25 compiles deprecated cases, but not with -Werror"
check "DeprecatedButCompiles on javac 25" yes "$(compiles "$JAVA25_HOME" "" $SRC/deprecated/*.java)"
check "DeprecatedButCompiles on javac 25 -Xlint:all -Werror" no \
  "$("$JAVA25_HOME/bin/javac" -encoding UTF-8 -Xlint:all -Werror -d "$OUT/c" $SRC/deprecated/*.java >/dev/null 2>&1 && echo yes || echo no)"

echo "== Runtime cases (compiled once with javac 8)"
mkdir -p "$OUT/r"
"$JAVA8_HOME/bin/javac" -encoding UTF-8 -nowarn -d "$OUT/r" $SRC/runtime/*.java >/dev/null 2>&1
r8=$("$JAVA8_HOME/bin/java" -cp "$OUT/r" com.demo.shop.legacy.runtime.RuntimeBreakages 2>/dev/null | grep -c "BROKEN")
r25=$("$JAVA25_HOME/bin/java" -cp "$OUT/r" com.demo.shop.legacy.runtime.RuntimeBreakages 2>/dev/null | grep -c "BROKEN")
check "runtime cases broken on Java 8" 0 "$r8"
check "runtime cases broken on Java 25" 9 "$r25"

echo "== JVM flags"
check "legacy flags start on Java 8" 0 "$("$JAVA8_HOME/bin/java" -XX:MaxPermSize=256m -XX:+UseConcMarkSweepGC -XX:+UseParNewGC -XX:+AggressiveOpts -XX:+PrintGCDateStamps -version >/dev/null 2>&1; echo $?)"
check "legacy flags refused on Java 25" 1 "$("$JAVA25_HOME/bin/java" -XX:+UseConcMarkSweepGC -version >/dev/null 2>&1; echo $?)"

rm -rf "$OUT"
echo
[ "$FAILS" -eq 0 ] && echo "All checks passed." || { echo "$FAILS check(s) failed."; exit 1; }
