#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of which damage cold lowers (temperature #191): the shipped creativeatmosphere cold_lowers damage tag with
# Creative Common's and Creative Delight's tag files, every vanilla damage constant, the mods' message ids. Needs
# development/creativeAtmosphere/build/classes and development/creativeCommon/build/classes (compileJava first).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
X="$CP:$ROOT/development/creativeAtmosphere/build/classes/java/main"
mkdir -p "$T/stub" "$T/out"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$T/stub:$X" -d "$T/out" $(find tools/cold_damage_test -name '*.java')
java -cp "$T/stub:$T/out:$X" com.SaintAlfonzo.creativecommon.damage.ColdDamageTest \
	creativecommon=development/creativeCommon/src/main/resources/data/creativecommon/damage_tags \
	creativedelight=development/creativeDelight/src/main/resources/data/creativedelight/damage_tags \
	creativeatmosphere=development/creativeAtmosphere/src/main/resources/data/creativeatmosphere/damage_tags > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
