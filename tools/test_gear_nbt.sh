#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of what gear keeps through an upgrade recipe (gear/tuning #4): Creative Common's util/GearNbt against
# tools/gear_nbt_test/GearNbtTest.java. Build first: ./gradlew :creativeCommon:compileJava --offline
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
mkdir -p "$T/stub" "$T/test"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$T/stub:$CP" -d "$T/test" tools/gear_nbt_test/GearNbtTest.java
java -cp "$T/stub:$T/test:$CP" GearNbtTest 2>&1 | grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error'
