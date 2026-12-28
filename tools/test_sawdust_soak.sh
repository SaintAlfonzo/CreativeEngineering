#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of sawdust in the coke oven (sawmill-and-components #17): Creative Engineering's coke/SoakRules (plain Java)
# against tools/sawdust_soak_test/SoakRulesTest.java. Build first: ./gradlew :creativeEngineering:compileJava --offline
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CLS="$ROOT/development/creativeEngineering/build/classes/java/main"
cd "$ROOT"
javac -proc:none -cp "$CLS" -d "$T" tools/sawdust_soak_test/SoakRulesTest.java
java -cp "$T:$CLS" SoakRulesTest
