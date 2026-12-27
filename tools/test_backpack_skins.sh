#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test of the backpack skin recipes (Creative Equipment backpackskin/, backpack_skins.md; FT07): a skin set or
# cleared keeps the backpack's contents id, colors and name.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
mkdir -p "$T/stub" "$T/out"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
X="$CP:$ROOT/development/creativeEquipment/build/classes/java/main"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/item_copy_test/stub/net/minecraftforge/common/capabilities/ForgeCapabilities.java \
	tools/item_copy_test/stub/net/p3pp3rf1y/sophisticatedbackpacks/backpack/BackpackItem.java
javac -proc:none -nowarn -cp "$T/stub:$X" -d "$T/out" tools/item_copy_test/com/SaintAlfonzo/creativeequipment/backpackskin/BackpackSkinTest.java
java -cp "$T/stub:$T/out:$X" com.SaintAlfonzo.creativeequipment.backpackskin.BackpackSkinTest > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
