#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test of the flavor cap and the Grill's meats (Creative Delight food/Flavors, members/barbeques GrillMeats;
# food/seasoning #3, #22): plain, salted, grilled and grilled salted food against the cap, food of older worlds.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
mkdir -p "$T/stub" "$T/out"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
CD="$ROOT/development/creativeDelight"
X="$CP:$CD/build/classes/java/main:$CD/members/barbeques/build/classes/java/main"
javac -proc:none -nowarn -cp "$T/stub:$X" -d "$T/out" tools/flavor_cap_test/com/SaintAlfonzo/creativedelight/barbeques/recipe/FlavorCapTest.java
java -cp "$T/stub:$T/out:$X" com.SaintAlfonzo.creativedelight.barbeques.recipe.FlavorCapTest > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
