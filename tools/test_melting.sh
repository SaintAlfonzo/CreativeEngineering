#!/usr/bin/env bash
# Offline checks for Melting (feature_writeup/melting.md section 7): MeltingTest builds the [melting] spec (current
# defaults), checks snow by layer (heat one, salt saltMeltSnowLayers), salt products, the water rule, shared property
# copy and the melt tick delay. Runs against development/creativeAtmosphere (and creativeCompat, creativeCommon) build/classes (./gradlew :creativeAtmosphere:compileJava
# --offline first). No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
CP="$CP:$ROOT/development/creativeAtmosphere/build/classes/java/main:$ROOT/development/creativeCompat/build/classes/java/main"
mkdir -p "$T/stub" "$T/test"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$T/stub:$CP" -d "$T/test" tools/melting_test/com/SaintAlfonzo/creativeatmosphere/melting/*.java 2>&1 | grep -v 'warning\|unchecked\|deprecat\|Unsafe' || true
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativeatmosphere.melting.MeltingTest > "$T/java.txt" 2>&1 || true
grep -E '^(ok|FAIL|skip|ALL|[0-9]+ FAILED)|Exception|Error' "$T/java.txt" || true
grep -q '^ALL [0-9]* OK' "$T/java.txt" # a FAIL line or a crash fails the script
