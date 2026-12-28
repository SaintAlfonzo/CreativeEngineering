#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline checks for the wood removals (feature_writeup/perf.md 11.4, performance-and-server #53):
#   1. block_cuts_test.py: the generator's list checks, every cut id swapped, no script reads a removed dict key
#   2. BlockCutsTest: saved block entities take the oak block's type, track curve materials, which woods the lists cut
# The Java part runs against development/creativeCommon/build/classes and its resources
# (./gradlew :creativeCommon:compileJava --offline first). No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
CP="$CP:$ROOT/development/creativeCommon/src/main/resources"
status=0
python3 tools/block_cuts_test/block_cuts_test.py || status=1
mkdir -p "$T/stub" "$T/test"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$T/stub:$CP" -d "$T/test" tools/block_cuts_test/com/SaintAlfonzo/creativecommon/swap/*.java 2>&1 | grep -v 'warning\|unchecked\|deprecat\|Unsafe' || true
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativecommon.swap.BlockCutsTest > "$T/java.txt" 2>&1 || true
grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error' "$T/java.txt" || true
grep -q '^ALL [0-9]* OK' "$T/java.txt" || status=1 # a FAIL line or a crash fails the script
exit $status
