#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Draws the height graph (plan_cold_sweat.md 2.5, row temperature #5) from Creative Elements' own rule classes with the
# shipped defaults: feature_writeup/cold_sweat/temperature_by_height.png. Rerun after changing a [temperature] default.
# Needs development/creativeElements/build/classes (./gradlew :creativeElements:compileJava --offline first).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CP="$ROOT/development/creativeElements/build/classes/java/main"
javac -proc:none -nowarn -cp "$CP" -d "$T" "$ROOT"/tools/temperature_test/com/SaintAlfonzo/creativeelements/temperature/TempGraph.java
java -Djava.awt.headless=true -cp "$T:$CP" com.SaintAlfonzo.creativeelements.temperature.TempGraph \
	"$ROOT/feature_writeup/cold_sweat/temperature_by_height.png"
