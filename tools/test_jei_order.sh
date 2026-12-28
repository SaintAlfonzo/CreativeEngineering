#!/usr/bin/env bash
# Offline check of the pack's JEI ingredient order (feature_writeup/jei_ordering.md 14): the real definition
# (kubejs/startup_scripts/jei/) in the pack's Rhino with the real dicts, then Creative Compat's placement and sort key
# (compat/jei/PackOrderTree) over every id of kubejs/exported. "list" prints what each section holds, per mod;
# "order" prints every ingredient in order with its node (tab-separated, to compare two orders).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"; L="$HOME/.local/share/atlauncher/libraries"; C="$HOME/.gradle/caches/modules-2/files-2.1"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
cd "$ROOT"
python3 tools/gen_jei_mod_homes.py --check
python3 tools/gen_frame_jei.py --check   # reads development/creativeFrames/src/main/resources/creativeframes/blocks.json
source tools/java_test_cp.sh
CP="$CP:$(ls mods/rhino-forge-*.jar | head -1):$(find "$C/org.jetbrains/annotations" -name '*.jar' ! -name '*sources*' | sort | tail -1)"
javac -proc:none -cp "$CP" -d "$T" development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/jei/PackOrderTree.java \
	tools/jei_order_test/com/SaintAlfonzo/creativecompat/compat/jei/JeiOrderTest.java
java -cp "$T:$CP" com.SaintAlfonzo.creativecompat.compat.jei.JeiOrderTest "$ROOT" "$@"
