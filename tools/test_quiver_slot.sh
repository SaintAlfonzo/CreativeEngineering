#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline checks of the quiver Curios slot rules (temperature #101): QuiverSlotRulesTest against
# development/creativeEquipment/build/classes (run ./gradlew :creativeEquipment:compileJava --offline first). The class is
# plain Java, so no Minecraft classpath is needed. No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
cd "$ROOT"
CP="$ROOT/development/creativeEquipment/build/classes/java/main"
javac -proc:none -nowarn -cp "$CP" -d "$T" tools/quiver_slot_test/com/SaintAlfonzo/creativeequipment/compat/*.java 2>&1 | grep -v 'warning\|Nullable\|annotation' || true
java -cp "$T:$CP" com.SaintAlfonzo.creativeequipment.compat.QuiverSlotRulesTest > "$T/out.txt" 2>&1 || true
grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
