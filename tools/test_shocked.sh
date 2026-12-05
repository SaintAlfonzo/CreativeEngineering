#!/usr/bin/env bash
# Offline check of Shocked's rules (TODO effects #29 to #31): Creative Common's effect/ShockRules (plain Java, no game
# classes) against tools/shocked_test/ShockRulesTest.java. Build first: ./gradlew :creativeCommon:compileJava --offline
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CLS="$ROOT/development/creativeCommon/build/classes/java/main"
cd "$ROOT"
javac -proc:none -cp "$CLS" -d "$T" tools/shocked_test/ShockRulesTest.java
java -cp "$T:$CLS" ShockRulesTest
