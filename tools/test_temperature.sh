#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline checks of the temperature rules (plan_cold_sweat.md 2.1 to 2.6; rows temperature #1 to #4, #6, #27, #33):
# TempCurvesTest runs the pure rule classes of Creative Atmosphere (temperature/TempScale, TempParams, TempCurves) and
# EffectRulesTest the phase 3 ones (EffectRules, EffectParams), ClothingRulesTest the phase 4 ones (ClothingRules: clothing,
# insulation, Hearth, acclimation, food, spicy; surface/SnowPileMath deep snow frost pieces), HeatRulesTest the phase 5 ones (HeatRules: water, sources, fluids, lava, wetness, waterskins,
# cauldrons, soul fire, kegs) and MobRulesTest the phase 6 ones (MobRules: mob ranges, kinds, spawn acclimation, the
# mob table feature_writeup/cold_sweat/mob_temperature.csv) and FreezeRulesTest the phase 7 ones (FreezeRules: water freezing
# and thawing edges, climates, frozen ocean patches, cost) and CueRulesTest the visible body cues (CueRules, row
# temperature #96) and RoomRulesTest roofs and rooms (RoomRules, row temperature #136) with the shipped defaults. PrecipTable (the rain-or-snow sweep tools/gen_weather_table.py runs for
# feature_writeup/weather_by_biome.md, CS-210) must compile and give frozen snow all year, tropical never, the fixed
# snowlines (temperate 320, cold 192, frozen -64, warm 448) and temperate snow in Mid Winter. Needs development/creativeAtmosphere/build/classes (./gradlew :creativeAtmosphere:compileJava --offline first).
# No game, no Minecraft classes.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CP="$ROOT/development/creativeAtmosphere/build/classes/java/main"
D="$ROOT"/tools/temperature_test/com/SaintAlfonzo/creativeatmosphere/temperature
javac -proc:none -nowarn -cp "$CP" -d "$T" "$D"/TempCurvesTest.java "$D"/EffectRulesTest.java "$D"/ClothingRulesTest.java "$D"/HeatRulesTest.java "$D"/MobRulesTest.java "$D"/FreezeRulesTest.java "$D"/CueRulesTest.java "$D"/RoomRulesTest.java "$D"/PrecipTable.java
ok=0
for t in TempCurvesTest EffectRulesTest ClothingRulesTest HeatRulesTest MobRulesTest FreezeRulesTest CueRulesTest RoomRulesTest; do
	java -cp "$T:$CP" com.SaintAlfonzo.creativeatmosphere.temperature.$t "$ROOT/feature_writeup/cold_sweat/mob_temperature.csv" > "$T/$t.txt" 2>&1 || true
	echo "$t:"; grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error' "$T/$t.txt" || true
	grep -q '^ALL [0-9]* OK' "$T/$t.txt" || ok=1
done
: > "$T/precip_overrides.txt"
java -cp "$T:$CP" com.SaintAlfonzo.creativeatmosphere.temperature.PrecipTable "$T/precip_overrides.txt" 8 24000 1 600 > "$T/precip.csv" 2>&1 || true
echo "PrecipTable:"
if awk -F, '
	$1=="FROZEN" && $4!=$3 {bad=1} $1=="TROPICAL" && $4!=0 {bad=1} $1=="TEMPERATE" && $2==10 && $4!=$3 {bad=1}
	$1=="TEMPERATE" && $2==4 && $4!=0 {bad=1}
	$1=="line" {L[$2]=$3}
	END {if (bad || L["TEMPERATE"]!="320.0" || L["COLD"]!="192.0" || L["FROZEN"]!="-64.0" || L["TROPICAL"]!="448.0") exit 1}
' "$T/precip.csv"; then echo "ALL OK"; else echo "FAIL PrecipTable (rain or snow sweep)"; head -5 "$T/precip.csv"; ok=1; fi
exit $ok
