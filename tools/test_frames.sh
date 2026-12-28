#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of Creative Frames' block table and mixin switches (plan_creative_frames.md, decor-and-framed-blocks #16).
# Compiles the pure classes itself; no game needed.
set -euo pipefail
cd "$(dirname "$0")/.."
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
GSON="$(find "$HOME/.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson" -name 'gson-2.8.9.jar' | head -1)"
S=development/creativeFrames/src/main
javac -proc:none -nowarn -cp "$GSON" -d "$T" $S/java/com/SaintAlfonzo/creativeframes/table/*.java \
	$S/java/com/SaintAlfonzo/creativeframes/FramesSwitches.java tools/frames_test/FrameTableTest.java
java -cp "$T:$GSON:$S/resources" FrameTableTest > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
