#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test of the lunchbox recipes (Creative Delight lunchbox/, lunchboxes.md; FT06): upgrade, shaped, skin, dye
# and soap keep the food, name, dye and skin; the eating order (kitchen #43). Spice of Life's item is the real one, from the jar Creative Delight builds against.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
mkdir -p "$T/stub" "$T/out"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
SOL="$(find "$HOME/.gradle/caches/forge_gradle/deobf_dependencies" -name 'solapplepie-*_mapped_official_1.19.2.jar' | sort | tail -1)"
X="$CP:$SOL:$ROOT/development/creativeDelight/build/classes/java/main"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/item_copy_test/stub/net/minecraftforge/common/capabilities/ForgeCapabilities.java
javac -proc:none -nowarn -cp "$T/stub:$X" -d "$T/out" tools/item_copy_test/com/SaintAlfonzo/creativedelight/lunchbox/LunchboxRecipesTest.java
java -cp "$T/stub:$T/out:$X" com.SaintAlfonzo.creativedelight.lunchbox.LunchboxRecipesTest > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
