#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Headless check of the Yuushya Modelling backport's Text Block text field (PORT_NOTES.md section 4):
# tools/yuushya_text_test/ against the compiled StyledMultilineTextField (development/backportedYuushyaModelling/build/classes,
# so build it once first). Picked up by tools/check_all.py.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
BUILT="$ROOT/development/backportedYuushyaModelling/build/classes/java/main"
[ -d "$BUILT/com/yuushya" ] || { echo "FAIL: $BUILT missing (./gradlew :backportedYuushyaModelling:build --offline)"; exit 1; }
CPY="$L/com/google/code/gson/gson/2.8.9/gson-2.8.9.jar:$CP:$BUILT"
javac -proc:none -nowarn -cp "$CPY" -d "$T" tools/yuushya_text_test/yuushyatest/TextFieldTest.java 2>&1 | grep -v '^Note' || true
java -cp "$T:$CPY" yuushyatest.TextFieldTest > "$T/java.txt" 2>&1 || true
grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error' "$T/java.txt" || true
grep -q '^ALL OK' "$T/java.txt" # a FAIL line or a crash fails the script
