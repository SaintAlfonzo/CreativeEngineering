#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test of the treasure map rules (Creative Loot treasure/, creative_loot.md; lootr #3): a treasure nobody opened,
# else one only others opened, never one the player opened or has a map to; and the saved file; the areas a map remembers and the limit of its search. Also that every mixin
# target of the feature exists in the game's SRG jar.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
mkdir -p "$T/stub" "$T/out"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
X="$CP:$ROOT/development/creativeLoot/build/classes/java/main"
javac -proc:none -nowarn -cp "$T/stub:$X" -d "$T/out" tools/treasure_test/com/SaintAlfonzo/creativeloot/treasure/TreasureTest.java
java -cp "$T/stub:$T/out:$X" com.SaintAlfonzo.creativeloot.treasure.TreasureTest > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
SRG="$(ls "$L"/net/minecraft/client/1.19.2-*/client-1.19.2-*-srg.jar | head -1)"
for t in 'storage.loot.functions.ExplorationMapFunction m_7372_' 'storage.loot.functions.ExplorationMapFunction f_80524_' \
		'storage.loot.functions.ExplorationMapFunction f_80525_' 'storage.loot.functions.ExplorationMapFunction f_80526_' \
		'storage.loot.functions.ExplorationMapFunction f_80528_' 'storage.loot.LootTable m_79123_' 'chunk.ChunkGenerator m_223198_' \
		'chunk.ChunkGenerator m_223188_'; do
	set -- $t
	javap -p -cp "$SRG" "net.minecraft.world.level.$1" > "$T/members.txt"
	grep -q "$2" "$T/members.txt" || { echo "FAIL no $2 in $1"; exit 1; }
done
# the calls in Async Locator that get the limit of 5,000 blocks
AL="$(ls development/creativeCommon/libs/async-locator-forge-*.jar | head -1)"
for t in 'MerchantLogic lambda$updateMapAsync$4(net.minecraft.tags.TagKey' 'MerchantLogic lambda$updateMapAsync$6(net.minecraft.core.HolderSet' \
		'ExplorationMapFunctionLogic updateMapAsync('; do
	javap -p -c -cp "$AL" "brightspark.asynclocator.logic.${t%% *}" > "$T/members.txt"
	awk -v m="${t#* }" '/^  [a-z].*\(/ { in_ = index($0, m) > 0 } in_ && /AsyncLocator.locate:/ { hit = 1 } END { exit !hit }' "$T/members.txt" \
		|| { echo "FAIL no locate call in $t"; exit 1; }
done
grep -q '^ALL [0-9]* OK' "$T/out.txt"
