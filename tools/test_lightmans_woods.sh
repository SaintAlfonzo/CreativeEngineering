#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test that Lightman's Currency's removed woods load as oak and keep what they hold (plan_1.4.0_build.md B160,
# wood-recipes #11). Two games one after the other: the first registers the Quark and driftwood blocks and saves a chunk
# section, block entities, traders and items; the second runs our mixin and the swap lists and reads them. The real mod jar
# from mods/, through tools/dyeing_test/ModRuntime.java. No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
COMMON="$ROOT/development/creativeCommon"
CP="$CP:$COMMON/src/main/resources:$(find "$C/org.spongepowered/mixin/0.8.5" -name 'mixin-0.8.5.jar' | head -1)"
CP="$CP:$(ls "$L"/net/minecraftforge/accesstransformers/8.0.4/*.jar | head -1)"
MODS="$(ls mods/lightmanscurrency*.jar | tr '\n' ':')"
TSRG="$(find "$HOME/.gradle/caches/forge_gradle" -name 'srg_to_official_1.19.2.tsrg' | head -1)"
mkdir -p "$T/stub" "$T/loader" "$T/test"
javac -proc:none -nowarn -cp "$CP:$MODS" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java 2>/dev/null
javac -proc:none -nowarn -cp "$CP" -d "$T/loader" tools/dyeing_test/ModRuntime.java
javac -proc:none -nowarn -cp "$T/stub:$CP:$MODS" -d "$T/test" tools/dyeing_test/dyeing/Game.java tools/lightmans_woods_test/dyeing/*.java > "$T/javac.txt" 2>&1 \
	|| { grep -A2 'error' "$T/javac.txt"; exit 1; }
ASM="$(ls "$L"/org/ow2/asm/{asm,asm-tree,asm-commons}/9.3/*.jar | tr '\n' ':')"
status=0
for phase in before after; do
	mkdir -p "$T/$phase/config" "$T/$phase/data"
	mixin=""; [ "$phase" = before ] || mixin="com.SaintAlfonzo.creativecommon.mixin.LightmansWoodCutMixin"
	java -cp "$T/loader:$ASM" ModRuntime "$TSRG" "$T/stub:$T/test:$CP:$MODS" "$mixin" dyeing.LightmansWoodsTest \
		"$phase" "$T/$phase" "$T/save.nbt" "$COMMON/src/main/resources/data/creativecommon/swaps" config/lightmanscurrency/MasterCoinList.json > "$T/$phase.txt" 2>&1 || true
	echo "$phase:"
	grep -E '^(FAIL|ALL|read|mixin|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/$phase.txt" | head -30 || true
	grep -q '^ALL [0-9]* OK' "$T/$phase.txt" || status=1 # a FAIL line or a crash fails the script
done
exit $status
