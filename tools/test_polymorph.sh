#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test of Polymorph's recipe choice in Engineer's Decor's lab and electrical furnace and in Create's Crafting
# Blueprint (storage-and-item-loss #5, fixes_compat.md 2.29), against development/creativeCompat/build/classes (run
# ./gradlew :creativeCompat:compileJava --offline first) and the real mod jars from mods/, through
# tools/dyeing_test/ModRuntime.java. No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
CP="$CP:$ROOT/development/creativeCompat/build/classes/java/main:$(find "$C/org.spongepowered/mixin/0.8.5" -name 'mixin-0.8.5.jar' | head -1)"
CP="$CP:$(ls "$L"/net/minecraftforge/accesstransformers/8.0.4/*.jar | head -1)"
MODS="$(ls mods/polymorph-forge*.jar mods/engineersdecor*.jar mods/create-1.19.2*.jar development/creativeCommon/libs/flywheel*.jar | tr '\n' ':')"
TSRG="$(find "$HOME/.gradle/caches/forge_gradle" -name 'srg_to_official_1.19.2.tsrg' | head -1)"
mkdir -p "$T/stub" "$T/loader" "$T/test" "$T/game/config" "$T/game/data"
javac -proc:none -nowarn -cp "$CP:$MODS" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java 2>/dev/null
javac -proc:none -nowarn -cp "$CP" -d "$T/loader" tools/dyeing_test/ModRuntime.java
javac -proc:none -nowarn -cp "$T/stub:$CP:$MODS" -d "$T/test" tools/dyeing_test/dyeing/Game.java tools/polymorph_test/dyeing/*.java > "$T/javac.txt" 2>&1 \
	|| { grep -A2 'error' "$T/javac.txt"; exit 1; }
ASM="$(ls "$L"/org/ow2/asm/{asm,asm-tree,asm-commons}/9.3/*.jar | tr '\n' ':')"
P=com.SaintAlfonzo.creativecompat.mixin
java -cp "$T/loader:$ASM" ModRuntime "$TSRG" "$T/stub:$T/test:$CP:$MODS" \
	"com.illusivesoulworks.polymorph.mixin.core.MixinPolymorphApi,$P.EdFurnacePolymorphMixin,$P.EdFurnaceMenuPolymorphMixin,$P.BlueprintMenuPolymorphMixin,$P.BlueprintEntityRecipeMixin,$P.BlueprintOverlayRecipeMixin" \
	dyeing.PolymorphTest "$T/game" > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|mixin|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" | head -40 || true
grep -q '^ALL [0-9]* OK' "$T/out.txt" # a FAIL line or a crash fails the script
