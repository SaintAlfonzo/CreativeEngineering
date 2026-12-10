#!/usr/bin/env bash
# Offline check of Shocked's rules (TODO effects #29 to #31): Creative Common's effect/ShockRules (plain Java, no game
# classes) against tools/shocked_test/ShockRulesTest.java, and the player line rules (electrified-blocks #8,
# effect/LineRules) against tools/shocked_test/LineRulesTest.java. Build first: ./gradlew :creativeCommon:compileJava --offline
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CLS="$ROOT/development/creativeCommon/build/classes/java/main"
cd "$ROOT"
javac -proc:none -cp "$CLS" -d "$T" tools/shocked_test/ShockRulesTest.java tools/shocked_test/LineRulesTest.java
java -cp "$T:$CLS" ShockRulesTest
java -cp "$T:$CLS" LineRulesTest
