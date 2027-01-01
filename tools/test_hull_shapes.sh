#!/usr/bin/env bash
# Offline check of the train hull and boiler hitboxes (row decor-and-framed-blocks #8, Creative Compat compat/HullShapes):
# the voxel shapes against the cross sections of the models in the installed Create Deco and Design n' Decor jars, and
# which part of a large boiler each of its structure blocks carries. No game and no Gradle build needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
mkdir -p "$T/stub" "$T/test"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$CP" -d "$T/test" development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/HullShapes.java \
  tools/hull_shape_test/com/SaintAlfonzo/creativecompat/compat/HullShapesTest.java 2>&1 | grep -v '^Note' || true
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativecompat.compat.HullShapesTest \
  "$(ls mods/createdeco-*.jar | head -1)" "$(ls mods/design_decor-*.jar | head -1)" > "$T/java.txt" 2>&1 || true
grep -E '^(ok|FAIL|ALL|     |[0-9]+ FAILED)|Exception|Error|at com' "$T/java.txt" || true
grep -q '^ALL [0-9]* OK' "$T/java.txt" # a FAIL line or a crash fails the script
