#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of the AFK test's puzzle in Creative Compat (misc-gameplay #11, afk/AfkPuzzle): nine items, two to four of
# one kind, answer bits exactly those. Compiles the one pure class itself; no game needed.
set -euo pipefail
cd "$(dirname "$0")/.."
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
javac -proc:none -nowarn -d "$T" development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/afk/AfkPuzzle.java tools/afk_test/AfkPuzzleTest.java
java -cp "$T" AfkPuzzleTest > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
