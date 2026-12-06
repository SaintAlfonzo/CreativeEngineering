#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline checks of the temperature rules (plan_cold_sweat.md 2.1 to 2.5; rows temperature #1 to #4): TempCurvesTest
# runs the pure rule classes of Creative Elements (temperature/TempScale, TempParams, TempCurves) with the shipped
# defaults. Needs development/creativeElements/build/classes (./gradlew :creativeElements:compileJava --offline first).
# No game, no Minecraft classes.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CP="$ROOT/development/creativeElements/build/classes/java/main"
javac -proc:none -nowarn -cp "$CP" -d "$T" "$ROOT"/tools/temperature_test/com/SaintAlfonzo/creativeelements/temperature/TempCurvesTest.java
java -cp "$T:$CP" com.SaintAlfonzo.creativeelements.temperature.TempCurvesTest > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
