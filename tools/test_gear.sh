#!/usr/bin/env bash
# Offline checks for Creative Equipment's gear/ code: grindstone click repair (briefs/gear_grindstone.md R1 to R13) and
# renaming, the numbers of the dragon bow, crossbow and trident, magic weapon hits. Runs against build/classes (run
# ./gradlew :creativeCommon:compileJava :creativeEquipment:compileJava --offline first). No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
CP="$CP:$ROOT/development/creativeEquipment/build/classes/java/main"
mkdir -p "$T/stub" "$T/test"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$T/stub:$CP" -d "$T/test" tools/gear_test/com/SaintAlfonzo/creativeequipment/gear/*.java 2>&1 | grep -v 'warning\|unchecked\|deprecat\|Unsafe\|\^\|^Note' || true
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativeequipment.gear.GearTest > "$T/java.txt" 2>&1 || true
grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error' "$T/java.txt" || true
grep -q '^ALL [0-9]* OK' "$T/java.txt" # a FAIL line or a crash fails the script
