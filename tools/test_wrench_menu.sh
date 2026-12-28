#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test of the wrench menu's rules (Creative Engineering create6/WrenchMenuRules, #219; FT03): which blocks it
# opens on and which values it offers. Compiles the class itself against Create's mapped jar; no Create code runs.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
mkdir -p "$T/stub" "$T/out"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
CREATE="$(find "$HOME/.gradle/caches/forge_gradle/deobf_dependencies" -name 'create-1.19.2-0.5.1*_mapped_official_1.19.2.jar' | sort | tail -1)"
X="$CP:$CREATE:$ROOT/development/creativeEngineering/build/classes/java/main"
javac -proc:none -nowarn -cp "$T/stub:$X" -d "$T/out" tools/wrench_menu_test/com/SaintAlfonzo/creativeengineering/create6/WrenchMenuRulesTest.java
java -cp "$T/stub:$T/out:$X" com.SaintAlfonzo.creativeengineering.create6.WrenchMenuRulesTest > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
