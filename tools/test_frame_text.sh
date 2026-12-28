#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of the names and tooltips of Creative Frames (plan_creative_frames.md step 4c): the generated files are what the
# two block lists give, and the real client scripts, run in the pack's Rhino with the real item dictionary, give every item JEI
# shows a name and a tooltip, use lang keys that exist, and leave no text that names a tool or item that is gone.
set -euo pipefail
cd "$(dirname "$0")/.."
ROOT="$PWD"; L="$HOME/.local/share/atlauncher/libraries"; C="$HOME/.gradle/caches/modules-2/files-2.1"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
python3 tools/gen_frame_text.py --check "$@"   # reads feature_writeup/creative_frames_blocks.csv
source tools/java_test_cp.sh
CP="$CP:$(ls mods/rhino-forge-*.jar | head -1)"
D=development/creativeCommon/src/main/resources/kubejs_startup/creativecommon/_lib
S=kubejs/assets/creativeframes/kubejs
echo 'JSON.stringify(out)' > "$T/out.js"
javac -proc:none -cp "$CP" -d "$T" tools/frame_text_test/RunScripts.java
java -cp "$T:$CP" RunScripts tools/frame_text_test/stubs.js $D/item_dict.js $S/_frame_text.js $S/names.js $S/tooltips.js "$T/out.js" > "$T/out.txt" 2> "$T/err.txt" \
	|| { head -3 "$T/err.txt"; exit 1; }
tail -1 "$T/out.txt" | python3 tools/frame_text_test/check.py
