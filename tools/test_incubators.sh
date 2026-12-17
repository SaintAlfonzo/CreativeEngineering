#!/usr/bin/env bash
# Offline checks for Creative Flesh incubators (feature_writeup/creative_flesh.md section 12): IncubatorDataTest builds the
# [incubators] spec (current defaults) and checks claims, subs, counted subs, tank cap, spending, spawn records,
# promotion, a main's death, save/load and the awareness rules. Runs against development/creativeFlesh build/classes (./gradlew
# :creativeFlesh:compileJava --offline first). No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
CP="$CP:$ROOT/development/creativeFlesh/build/classes/java/main"
mkdir -p "$T/stub" "$T/test"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$T/stub:$CP" -d "$T/test" tools/incubator_test/com/SaintAlfonzo/creativeflesh/incubator/*.java 2>&1 | grep -v 'warning\|unchecked\|deprecat\|Unsafe' || true
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativeflesh.incubator.IncubatorDataTest > "$T/java.txt" 2>&1 || true
grep -E '^(ok|FAIL|skip|ALL|[0-9]+ FAILED)|Exception|Error' "$T/java.txt" || true
grep -q '^ALL [0-9]* OK' "$T/java.txt" # a FAIL line or a crash fails the script
