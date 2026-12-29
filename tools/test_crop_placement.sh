#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test of where crops can be planted and where they stay standing (farming/crops #25, #45, melons-and-stems #4):
# melon, pumpkin and mini fruit plants, and the End plants, against ten grounds.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
mkdir -p "$T/stub" "$T/out"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
M="$ROOT/development/creativeDelight/members"
X="$CP:$M/delightful/build/classes/java/main:$M/ends/build/classes/java/main"
javac -proc:none -nowarn -cp "$T/stub:$X" -d "$T/out" tools/crop_placement_test/CropPlacementTest.java
java -cp "$T/stub:$T/out:$X" CropPlacementTest > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
# the river plants that need a jungle beside the river (wild-crops #26, plan_1.4.0_build.md B138)
Y="$CP:$ROOT/development/creativeDelight/build/classes/java/main:$ROOT/development/creativeAtmosphere/build/classes/java/main"
javac -proc:none -nowarn -cp "$T/stub:$Y" -d "$T/out" tools/crop_placement_test/com/SaintAlfonzo/creativedelight/crops/BiomeNearbyTest.java
java -cp "$T/stub:$T/out:$Y" com.SaintAlfonzo.creativedelight.crops.BiomeNearbyTest > "$T/out2.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out2.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out2.txt"
