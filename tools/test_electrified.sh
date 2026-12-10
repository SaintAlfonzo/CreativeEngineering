#!/usr/bin/env bash
# Offline check of the electrified row rules (TODO electrified-blocks #1, #4; R102 split rows, R104 gates): Creative Engineering's electrified/RowRules (plain Java, no game
# classes) against tools/electrified_test/RowRulesTest.java. Build first: ./gradlew :creativeEngineering:compileJava --offline
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CLS="$ROOT/development/creativeEngineering/build/classes/java/main"
cd "$ROOT"
javac -proc:none -cp "$CLS" -d "$T" tools/electrified_test/RowRulesTest.java
java -cp "$T:$CLS" RowRulesTest
