#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test of the armor bar's effect icons (Creative Equipment compat/EffectArmorPoints, effects #26): which points of
# Detail Armor Bar's list come from potion effects. Run ./gradlew :creativeEquipment:compileJava --offline first.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
X="$CP:$ROOT/development/creativeEquipment/build/classes/java/main:$(ls "$ROOT"/mods/DetailArmorBar-*.jar | tail -1)"
mkdir -p "$T/stub" "$T/out"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$T/stub:$X" -d "$T/out" $(find tools/armor_icons_test -name '*.java')
java -cp "$T/stub:$T/out:$X" com.SaintAlfonzo.creativeequipment.compat.EffectArmorPointsTest > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
