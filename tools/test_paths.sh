#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of Creative Paths' path graph and Via Romana 1.1.3 old-link reader (mod-integration #212, graph/). Compiles
# the pure classes itself; no game needed.
set -euo pipefail
cd "$(dirname "$0")/.."
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
javac -proc:none -nowarn -d "$T" development/creativePaths/src/main/java/com/SaintAlfonzo/creativepaths/graph/*.java tools/paths_test/PathGraphTest.java
java -cp "$T" PathGraphTest > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
