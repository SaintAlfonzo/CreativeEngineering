#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test of what refills a salt lick (Hearth and Harvest member salt/SaltLick), against the classes of
# development/creativeDelight/members/hearth/build/classes (run ./gradlew :creativeDelight:build --offline first). No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
CP="$CP:$ROOT/development/creativeDelight/members/hearth/build/classes/java/main"
mkdir -p "$T/stub" "$T/out"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$T/stub:$CP" -d "$T/out" $(find tools/salt_lick_test -name '*.java')
java -cp "$T/stub:$T/out:$CP" com.SaintAlfonzo.creativedelight.hearth.salt.SaltLickTest > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
