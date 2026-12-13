#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline checks of the temperature rules (plan_cold_sweat.md 2.1 to 2.6; rows temperature #1 to #4, #6, #27, #33):
# TempCurvesTest runs the pure rule classes of Creative Elements (temperature/TempScale, TempParams, TempCurves) and
# EffectRulesTest the phase 3 ones (EffectRules, EffectParams), ClothingRulesTest the phase 4 ones (ClothingRules: clothing,
# insulation, Hearth, acclimation, food, spicy; surface/SnowPileMath deep snow frost pieces), HeatRulesTest the phase 5 ones (HeatRules: water, sources, fluids, lava, wetness, waterskins,
# cauldrons, soul fire, kegs) and MobRulesTest the phase 6 ones (MobRules: mob ranges, kinds, spawn acclimation, the
# mob table feature_writeup/cold_sweat/mob_temperature.csv) and FreezeRulesTest the phase 7 ones (FreezeRules: water freezing
# and thawing edges, climates, frozen ocean patches, cost) and CueRulesTest the visible body cues (CueRules, row
# temperature #96) with the shipped defaults. Needs development/creativeElements/build/classes (./gradlew :creativeElements:compileJava --offline first).
# No game, no Minecraft classes.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CP="$ROOT/development/creativeElements/build/classes/java/main"
D="$ROOT"/tools/temperature_test/com/SaintAlfonzo/creativeelements/temperature
javac -proc:none -nowarn -cp "$CP" -d "$T" "$D"/TempCurvesTest.java "$D"/EffectRulesTest.java "$D"/ClothingRulesTest.java "$D"/HeatRulesTest.java "$D"/MobRulesTest.java "$D"/FreezeRulesTest.java "$D"/CueRulesTest.java
ok=0
for t in TempCurvesTest EffectRulesTest ClothingRulesTest HeatRulesTest MobRulesTest FreezeRulesTest CueRulesTest; do
	java -cp "$T:$CP" com.SaintAlfonzo.creativeelements.temperature.$t "$ROOT/feature_writeup/cold_sweat/mob_temperature.csv" > "$T/$t.txt" 2>&1 || true
	echo "$t:"; grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error' "$T/$t.txt" || true
	grep -q '^ALL [0-9]* OK' "$T/$t.txt" || ok=1
done
exit $ok
