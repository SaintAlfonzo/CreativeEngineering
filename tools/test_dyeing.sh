#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test of dye and soap on placed blocks (feature_writeup/dyeing.md 3) with the real blocks and block entities of
# the pack's mods, taken from mods/: contents, owner, stock and both halves stay, nothing drops, one item per change.
# tools/dyeing_test/ModRuntime.java loads the jars beside the Forge patched game classes and puts our mixins, and those
# of our other mods on the same methods, in place. Every dye and soap result of the loaded mods is checked too.
# Set DYEING_KEEP to an empty folder to keep the classes and the output. No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="${DYEING_KEEP:-$(mktemp -d)}"; [ -n "${DYEING_KEEP:-}" ] || trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
CP="$CP:$ROOT/development/creativeCompat/build/classes/java/main:$ROOT/development/creativeCompat/build/resources/main"
CP="$CP:$ROOT/development/creativeEngineering/members/creativeoxidation/build/classes/java/main"
CP="$CP:$ROOT/development/creativeAtmosphere/build/classes/java/main:$(find "$C/org.spongepowered/mixin/0.8.5" -name 'mixin-0.8.5.jar' | head -1)"
CP="$CP:$(ls "$L"/net/minecraftforge/accesstransformers/8.0.4/*.jar | head -1)"
MODS="$(ls mods/{moonlight,supplementaries,suppsquared,create-1,createdeco,createframed,"(Forge)GlowInkPlus",lightmanscurrency,waystones,balm,cookingforblockheads,domesticationinnovation,citadel,well-,twigs,"Tinted Campfires",BotanyPots,Bookshelf,unlitcampfire}*.jar | tr '\n' ':')"
TSRG="$(find "$HOME/.gradle/caches/forge_gradle" -name 'srg_to_official_1.19.2.tsrg' | head -1)"
mkdir -p "$T/game/config" "$T/game/data" "$T/stub" "$T/loader" "$T/test" "$T/nested"
for j in $(unzip -l mods/create-1*.jar | grep -oE 'META-INF/jarjar/[^ ]*jar'); do unzip -qoj mods/create-1*.jar "$j" -d "$T/nested"; done
NESTED="$(ls "$T"/nested/*.jar | tr '\n' ':')"
cp config/supplementaries-common.toml defaultconfigs/unlitcampfire-server.toml "$T/game/config/" # the pack's own values, read from a copy
javac -proc:none -nowarn -cp "$CP:$NESTED$MODS" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java tools/dyeing_test/stub/*.java 2>/dev/null
javac -proc:none -nowarn -cp "$CP" -d "$T/loader" tools/dyeing_test/ModRuntime.java
javac -proc:none -nowarn -cp "$T/stub:$CP:$NESTED$MODS" -d "$T/test" $(find tools/dyeing_test/dyeing -name '*.java') > "$T/javac.txt" 2>&1 \
	|| { grep -A2 'error' "$T/javac.txt"; exit 1; }
P=com.SaintAlfonzo.creativecompat.mixin
MIXINS="$P.BlockStateSwapMixin,$P.SupplementariesSoapUndyedMixin,$P.SupplementariesSoapBehaviorMixin,$P.SupplementariesDyeBlocksMixin,$P.LcTraderItemAccessor,$P.CreateNoFreeDyeMixin,$P.CreateSailDyeMixin,$P.TintedCampfiresNoOwnDyeMixin,cech12.unlitcampfire.mixin.CampfireBlockMixin,cech12.unlitcampfire.mixin.CampfireBlockEntityMixin,com.SaintAlfonzo.creativeoxidation.mixin.SoapWashableHelperMixin,com.SaintAlfonzo.creativeatmosphere.mixin.MeltingBlockStateMixin,com.SaintAlfonzo.creativeatmosphere.mixin.LevelChunkPassMixin"
ASM="$(ls "$L"/org/ow2/asm/{asm,asm-tree,asm-commons}/9.3/*.jar | tr '\n' ':')"
java -cp "$T/loader:$ASM" ModRuntime "$TSRG" "$T/stub:$T/test:$CP:$NESTED$MODS" "$MIXINS" dyeing.DyeingTest kubejs/data/creativecompat/kubejs/tags/blocktags.js "$T/game" > "$T/out.txt" 2>&1 || true
grep -E '^(ok|FAIL|ALL|mixin|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt" # a FAIL line or a crash fails the script
