#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of the AppleSkin rows and the Food Dictionary's lists: alcohol shanks (tooltips #42), a can's servings
# (ui/tooltips #2), removed foods (food-tuning #91), the CUSTOM order (food-tuning #15). tools/food_tooltip_test against
# development/creativeDelight/build/classes and development/solRaspberryPie/build/classes (compileJava --offline first),
# the mixin targets in AppleSkin and Carrot Edition, Brewin' and Chewin's shank art, and tools/gen_food_dict_order.py
# --check (reads kubejs/exported/food/ and kubejs/startup_scripts/jei/). No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
CP="$CP:$ROOT/development/creativeDelight/build/classes/java/main:$ROOT/development/solRaspberryPie/build/classes/java/main:$(ls mods/rhino-forge-*.jar | tail -1)"
CARROT="$(ls "$HOME"/.gradle/caches/forge_gradle/deobf_dependencies/local/SoL-Carrot-*/*/SoL-Carrot-*_mapped_official_*.jar | grep -v sources | tail -1)"
CP="$CP:$CARROT"
mkdir -p "$T/out"
javac -proc:none -nowarn -cp "$CP" -d "$T/out" $(find tools/food_tooltip_test -name '*.java')
java -cp "$T/out:$CP" com.SaintAlfonzo.creativedelight.compat.FoodTooltipTest > "$T/java.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/java.txt" || true
grep -q '^ALL [0-9]* OK' "$T/java.txt"

python3 tools/mixin_audit.py creativeDelight solRaspberryPie --jar "$(ls development/solRaspberryPie/libs/SoL-Carrot-*.jar | tail -1)" > "$T/audit.txt" 2>&1 || true
want() { [ "$(grep -c "^ok .*/$1.java" "$T/audit.txt")" = "$2" ] || { echo "FAIL mixin target of $1"; grep "$1" "$T/audit.txt"; exit 1; }; }
want AppleSkinCanRowMixin 3; want AppleSkinTooltipRendererMixin 7; want CarrotFoodItemsMixin 1
want CarrotStatListMixin 1; want CarrotProgressGraphMixin 1
python3 - <<'PY'
import glob, io, json, re, sys, zipfile
bad = []
fields = zipfile.ZipFile(glob.glob('mods/appleskin-forge-*.jar')[0]).read('squeek/appleskin/client/TooltipOverlayHandler$FoodTooltip.class')
bad += [f'AppleSkin field {f}' for f in ('itemStack', 'hungerBars', 'hungerBarsText', 'saturationBars') if f.encode() not in fields]
art = set()
for jar in glob.glob('mods/creativebrewing-*.jar'):
	z = zipfile.ZipFile(jar)
	for n in z.namelist():
		if re.search(r'jarjar/.*[Bb]rewin.*\.jar$', n):
			art |= set(zipfile.ZipFile(io.BytesIO(z.read(n))).namelist())
bad += [f'Brewin art food_{p}_intoxication.png' for p in ('empty', 'half', 'full')
		if f'assets/brewinandchewin/textures/gui/sprites/hud/food_{p}_intoxication.png' not in art]
print('AppleSkin fields and shank art OK' if not bad else 'FAIL missing: ' + ', '.join(bad))
sys.exit(bool(bad))
PY
python3 tools/gen_food_dict_order.py --check
