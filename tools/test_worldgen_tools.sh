#!/usr/bin/env bash
# Offline checks for the worldgen tools (feature_writeup/structure_tuning.md section 6):
#   1. GroundMatchTest: ground matching (Creative Common worldgen/GroundMatch)
#   2. MassPlacerTest (Creative Devtools): /cdevplace filters, rows on the real structure_tags.json, signs, alignment; WorldgenConfig defaults
#   3. EarthFillTest: earth-fill and water-fill counting, template earth and water through rotation, pool elements, overrides, seabed
#   4. node: CEConfig [worldgen.debug] structureDensity scales every set's rate exactly (tools/structure_density_check.js)
#   5. TerrainAdaptationTest: template trim (kinds, columns, real ported templates), tag precedence, distance fields, soft beard vs vanilla
#  5b. the witch village override: the mod's own file but for the terrain carving
#   6. MetaTest: meta structures (codec on the real meta_structures.json and bad input, the anchor's frequency roll, reach and clearance)
#   7. FitTest: biome fits (the node sim's staged fits parsed by StructureBiomeFits, bad input, fit unions, value-based membership)
#  7b. SurfaceMinTest: structures that prefer high ground (surface_min in structure_groups.json) and the roll for lower ground
#  7c. BiomeChanceTest: biome_chance in structure_groups.json and its roll; WetGround (ground under swamp streets, water around
#      sunk structures)
#   8. LocateTest: locate counters (misses before a hit, stages, batch capture) and Distant Horizons' fake seabed roll
#   9. tools/check_worldgen_json.py: kubejs/data worldgen JSON has the keys 1.19.2's codecs require (ported 1.20 data)
#  10. PoolTunerTest: canonical pool order, processor lists of pieces added in code rebound to the world's registry
#  11. BiomeLayoutCacheTest: the biome tuner's disk cache (hit, wrong key, corrupt file, edited input)
#  13. SkyAndOreTest: floating island heights, the old refinery's ore pile by depth (the shipped processor list)
# Java parts run against development/creativeCommon/build/classes, and test 2 also development/creativeDevtools/build/classes
# (run ./gradlew build first). No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
mkdir -p "$T/stub" "$T/test"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$T/stub:$CP" -d "$T/test" tools/worldgen_test/com/SaintAlfonzo/creativeworldgen/worldgen/*.java 2>&1 | grep -v 'warning\|unchecked\|deprecat' || true
# /cdevplace is Creative Devtools' (feature_writeup/creative_devtools.md 2): its test compiles against the Devtools classes too
DT="$ROOT/development/creativeDevtools/build/classes/java/main"
javac -proc:none -nowarn -cp "$T/stub:$DT:$CP" -d "$T/test" tools/worldgen_test/com/SaintAlfonzo/creativedevtools/cdevplace/*.java 2>&1 | grep -v 'warning\|unchecked\|deprecat' || true
status=0
# Step 11 (five full biome solves, about 55 s, single-threaded) runs in the background while steps 1-10 and 12 run;
# its output and status print in its place below (process #18). Each step reads the repo and writes only its own temp.
# BiomeLayoutTuner asks ModList which optional biome mods are loaded; without FML that is null, so a stub goes first
mkdir -p "$T/modlist"
javac -proc:none -nowarn -d "$T/modlist" tools/worldgen_test/modlist_stub/net/minecraftforge/fml/ModList.java
(
	if java -cp "$T/modlist:$T/stub:$T/test:$CP" com.SaintAlfonzo.creativeworldgen.worldgen.BiomeLayoutCacheTest "$ROOT" 2>&1 | grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error'; then
		echo 0 > "$T/step11.rc"
	else
		echo 1 > "$T/step11.rc"
	fi
) > "$T/step11.out" &
step11=$!
echo "== 1. ground matching"
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativeworldgen.worldgen.GroundMatchTest 2>&1 | grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error' || status=1
echo "== 2. /cdevplace + WorldgenConfig"
java -cp "$T/stub:$T/test:$DT:$CP" com.SaintAlfonzo.creativedevtools.cdevplace.MassPlacerTest "$ROOT" 2>&1 | grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED| +T&T)|Exception|Error' || status=1
echo "== 2b. Structure Catalogue rules and layout"
java -cp "$T/stub:$T/test:$DT:$CP" com.SaintAlfonzo.creativedevtools.cdevplace.StructureCatalogueTest "$ROOT" 2>&1 | grep -E '^(ok|note|FAIL|ALL|[0-9]+ FAILED)|Exception|Error' || status=1
echo "== 3. earth fill"
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativeworldgen.worldgen.EarthFillTest 2>&1 | grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error' || status=1
echo "== 4. debug structure density"
node tools/structure_density_check.js || status=1
echo "== 5. terrain adaptation + template trim"
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativeworldgen.worldgen.TerrainAdaptationTest "$ROOT" 2>&1 | grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error' || status=1
echo "== 5b. witch village: Villages & Pillages' own structure file without the carving"
python3 - <<'PY' || status=1
import glob, json, sys, zipfile
ours = json.load(open('development/creativeWorldgen/src/main/resources/packs/villagesandpillages/data/villagesandpillages/worldgen/structure/village_witch.json'))
mod = json.loads(zipfile.ZipFile(glob.glob('mods/villagesandpillages-*.jar')[0]).read('data/villagesandpillages/worldgen/structure/village_witch.json'))
ours.pop('__comment')
none = ours.pop('enhanced_terrain_adaptation') == {'type': 'yungsapi:none'}
mod.pop('enhanced_terrain_adaptation')
ok = none and ours == mod and ours['start_height'] == {'absolute': 68}
print('ok   no carving, height 68, the rest as in the mod' if ok else 'FAIL the override differs from the mod\'s file in more than the carving')
sys.exit(not ok)
PY
echo "== 6. meta structures"
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativeworldgen.worldgen.MetaTest "$ROOT" 2>&1 | grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error' || status=1
echo "== 7. biome fits"
node tools/structure_tuning_sim.js "$T/fits_report.md" "$T/fits" > /dev/null
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativeworldgen.worldgen.FitTest "$T/fits/fits.json" 2>&1 | grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error' || status=1
echo "== 7b. surface minimum (the underground bunker)"
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativeworldgen.worldgen.SurfaceMinTest "$T/fits/rules_surface_min.json" 2>&1 | grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error' || status=1
echo "== 7c. chances per biome, streets and sunk structures in shallow water"
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativeworldgen.worldgen.BiomeChanceTest "$T/fits/rules_biome_chance.json" 2>&1 | grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error' || status=1
echo "== 8. locate"
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativeworldgen.worldgen.LocateTest 2>&1 | grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error' || status=1
echo "== 9. worldgen JSON shape (1.19.2 codecs)"
python3 tools/check_worldgen_json.py || status=1
echo "== 10. pool order + processor rebind"
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativeworldgen.worldgen.PoolTunerTest 2>&1 | grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error' || status=1
python3 - <<'PY' || status=1
import json, os, sys
sys.path.insert(0, 'tools')
import structure_render as S
bad = 0
for pool, rows in json.load(open('kubejs/generation_scripts/worldgen/pool_additions.json'))['pools'].items():
	for r in rows:
		ns, name = r['processors'].split(':')
		own = os.path.exists(f'development/creativeWorldgen/src/main/resources/data/{ns}/worldgen/processor_list/{name}.json')
		got = S.template(r['piece'])
		if not got or not own or r['weight'] < 1: bad += 1; print('FAIL', pool, r)
print('FAIL pool_additions.json' if bad else 'ok   pool_additions.json: every piece has a template, every processor list is ours')
sys.exit(bad > 0)
PY
echo "== 11. biome tuner disk cache"
wait "$step11" || true
cat "$T/step11.out"
[ "$(cat "$T/step11.rc" 2>/dev/null)" = 0 ] || status=1
echo "== 12. ocean geode floor patch"
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativeworldgen.worldgen.OceanGeodesTest 2>&1 | grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error' || status=1
echo "== 13. sky island heights + ore pile by depth"
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativeworldgen.worldgen.SkyAndOreTest "$ROOT" 2>&1 | grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error' || status=1
exit $status
