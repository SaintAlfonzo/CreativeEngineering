#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline checks of small rules in Creative Compat, against development/creativeCompat/build/classes (run
# ./gradlew :creativeCompat:compileJava --offline first). tools/compat_rules_test: Nether fog, stored distant terrain, JEI mod shortcuts, the
# "Smelts N items" line, hits on empty corpses, the line after a death in the End, tools that break waystones,
# WTHIT lines that need goggles, the title panorama's pick, record and pictures, the packet tag of items with contents.
# No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
CP="$CP:$ROOT/development/creativeCompat/build/classes/java/main"
mkdir -p "$T/stub" "$T/test"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java \
	tools/compat_rules_test/stub/net/minecraftforge/network/NetworkInstance.java
javac -proc:none -nowarn -cp "$T/stub:$CP" -d "$T/test" $(find tools/compat_rules_test/com -name '*.java') 2>&1 | grep -E "error" -A2 || true
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativecompat.CompatRulesTest > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt" # a FAIL line or a crash fails the script
