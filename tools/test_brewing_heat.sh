#!/usr/bin/env bash
# Headless checks of row temperature #75 (plan_cold_sweat.md 11.3, CS-73): keg heat checkpoints (BnCPackHeat) and
# Vinery's daily storage re-read (VintageClock.isNewDay), and creative-brewing #5: loaded and unloaded kegs (KegBrew). Build first: ./gradlew :creativeBrewing:compileJava --offline
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
M="$ROOT/development/creativeBrewing/members"
CP="$CP:$M/brewin/build/classes/java/main:$M/vinery/build/classes/java/main"
javac -proc:none -nowarn -cp "$CP" -d "$T" tools/brewing_heat_test/BrewingHeatTest.java
java -cp "$T:$CP" BrewingHeatTest 2>&1 | grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error'
