#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test of the effect lines on foods (Creative Delight food/FoodEffectTooltip, hostile-delight #10): which tooltip
# lines count as an effect's own, so none is drawn twice. Run ./gradlew :creativeDelight:compileJava --offline first.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
X="$CP:$ROOT/development/creativeDelight/build/classes/java/main"
mkdir -p "$T/stub/assets/minecraft/lang" "$T/out"
# the mapped jar has no assets; Language reads this at class load
cat > "$T/stub/assets/minecraft/lang/en_us.json" <<'JSON'
{"effect.minecraft.speed": "Speed", "effect.minecraft.slowness": "Slowness", "potion.withAmplifier": "%s %s",
 "potion.withDuration": "%s (%s)", "potion.potency.1": "II", "potion.potency.2": "III",
 "fruitsdelight.tooltip.chance": "%1$s with %2$s%% chance", "tooltip.creativedelight.can.chance": "%s (%s%%)",
 "creativedelight.flavor.line": "%s: %s"}
JSON
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$T/stub:$X" -d "$T/out" $(find tools/food_effect_lines_test -name '*.java')
java -cp "$T/stub:$T/out:$X" com.SaintAlfonzo.creativedelight.food.FoodEffectLinesTest > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
