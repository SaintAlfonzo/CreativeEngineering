#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test of what eating a can gives (Creative Delight food/CanActs, CanServingsTooltip; cans/canning #20): the
# table of tools/gen_can_types.py, the acts, the suspicious stew's random effects, the tooltip lines, and that every Canned
# Goods class the effects mixin names is in its jar. Run ./gradlew :creativeDelight:build --offline first.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
CD="$ROOT/development/creativeDelight"
MIXIN="$CD/src/main/java/com/SaintAlfonzo/creativedelight/mixin/cannedgoods/CannedGoodsEffectsMixin.java"
unzip -l "$CD/upstream/CannedGoods-1.19.2-3.jar" > "$T/classes.txt"
grep -o 'net\.mcreator[A-Za-z.]*Procedure' "$MIXIN" | while read -r c; do
	grep -q "${c//.//}.class" "$T/classes.txt" || { echo "FAIL $c is not in Canned Goods"; exit 1; }
done
X="$CP:$CD/build/classes/java/main:$(ls "$ROOT"/mods/rhino-forge-*.jar | tail -1)"
mkdir -p "$T/stub" "$T/out"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$T/stub:$X" -d "$T/out" $(find tools/can_effects_test -name '*.java')
java -cp "$T/stub:$T/out:$X" com.SaintAlfonzo.creativedelight.food.CanActsTest kubejs/generation_scripts/food/can_types.json > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
