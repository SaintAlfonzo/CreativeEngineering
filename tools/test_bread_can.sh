#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of the one bread can (dishes/jams #3, rulings L41 and L46 of feature_writeup/plan_1.4.0_leftovers.md): runs
# canning.js in the pack's own Rhino (tools/cd_food_test) with every mod and with no other food mod, then
# tools/bread_can_test: six loaves of any kind, mixed, make Canned Bread; the golden, Adzuki Bun and Sweet Roll cans keep
# theirs; the swap lists (development/creativeDelight/src) turn every id of the merged cans into Canned Bread in one step;
# nothing in kubejs/data/creativedelight, kubejs/generation_scripts/food or development/creativeCommon/src names one.
# No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
cd "$ROOT"
RHINO="$(ls mods/rhino-forge-*.jar | head -1)"; GSON="$L/com/google/code/gson/gson/2.8.9/gson-2.8.9.jar"
javac -proc:none -cp "$RHINO:$GSON" -d "$T" tools/cd_food_test/FfhRun.java
CANS="$(cat kubejs/generation_scripts/food/can_types.json)"
run() { # NAME ABSENT_MODS_JSON
	{ echo "var CAN_TYPES = $CANS;"; echo "var ABSENT = $2;"; cat tools/bread_can_test/setup.js; } > "$T/$1.js"
	java -cp "$T:$RHINO:$GSON" FfhRun "$ROOT" tools/cd_food_test/prelude.js \
		"$(realpath --relative-to="$ROOT/kubejs/data/creativedelight/kubejs" "$T/$1.js")" creativedelight/canning.js > "$T/$1.txt"
}
run full '[]'
run vanilla '["neapolitan","delightful","veggiesdelight","corn_delight","buzzier_bees","pneumaticcraft"]'
python3 tools/bread_can_test/bread_can_test.py "$ROOT" "$T/full.txt" "$T/vanilla.txt"
