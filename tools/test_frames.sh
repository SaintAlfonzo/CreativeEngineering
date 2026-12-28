#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of Creative Frames (plan_creative_frames.md, decor-and-framed-blocks #16): the block table, the mixin
# switches, and the conversion of old framed and copycat blocks, stacks, templates and contraptions. No game needed.
set -euo pipefail
cd "$(dirname "$0")/.."
ROOT="$PWD"; L="$HOME/.local/share/atlauncher/libraries"; C="$HOME/.gradle/caches/modules-2/files-2.1"
source "$ROOT/tools/java_test_cp.sh"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
S=development/creativeFrames/src/main
P=$S/java/com/SaintAlfonzo/creativeframes
javac -proc:none -nowarn -cp "$CP" -d "$T" $P/table/*.java $P/convert/{FrameConverter,NbtBlocks,FrameStacks}.java $P/FramesSwitches.java tools/frames_test/*.java
for t in "FrameTableTest" "FrameConverterTest tools/frames_test/states.csv"; do
	java -cp "$T:$CP:$S/resources" $t > "$T/out.txt" 2>&1 || true
	grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error' "$T/out.txt" || true
	grep -q '^ALL [0-9]* OK' "$T/out.txt"
done
