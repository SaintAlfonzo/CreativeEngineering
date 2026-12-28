#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Draws the height graph (plan_cold_sweat.md 2.5, row temperature #5) from Creative Atmosphere's own rule classes with the
# shipped defaults: feature_writeup/cold_sweat/temperature_by_height.png. Rerun after changing a [temperature] default.
# Needs development/creativeAtmosphere/build/classes (./gradlew :creativeAtmosphere:compileJava --offline first).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CP="$ROOT/development/creativeAtmosphere/build/classes/java/main"
javac -proc:none -nowarn -cp "$CP" -d "$T" "$ROOT"/tools/temperature_test/com/SaintAlfonzo/creativeatmosphere/temperature/TempGraph.java
java -Djava.awt.headless=true -cp "$T:$CP" com.SaintAlfonzo.creativeatmosphere.temperature.TempGraph \
	"$ROOT/feature_writeup/cold_sweat/temperature_by_height.png"
