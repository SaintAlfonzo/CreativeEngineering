#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of a death in the End that keeps everything (misc-gameplay #5) in Creative Compat, against
# development/creativeCompat/build/classes (run ./gradlew :creativeCompat:compileJava --offline first):
# tools/end_death_test: the rule in all its cases, and the scope in which keepInventory reads as on (nested deaths, a
# second thread, a scope left open). No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
CP="$CP:$ROOT/development/creativeCompat/build/classes/java/main"
javac -proc:none -nowarn -cp "$CP" -d "$T" $(find tools/end_death_test -name '*.java')
java -cp "$T:$CP" com.SaintAlfonzo.creativecompat.death.EndDeathTest > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
