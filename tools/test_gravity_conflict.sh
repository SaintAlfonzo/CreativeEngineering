#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check that Forge refuses to start with both Creative Atmosphere and Create: Gravity (misc-gameplay #20, ruling L45
# of feature_writeup/plan_1.4.0_leftovers.md) and says why, on the error screen and in the log. Runs Forge 43.3.9's own mod
# sorter on development/creativeAtmosphere/build/resources (run ./gradlew :creativeAtmosphere:processResources --offline
# first). Also: no mixin of ours still targets the mod and no script fills its tags. No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
A="$L/org/apache/logging/log4j"
# a real logger first, to read Forge's own log line
CP="$L/org/slf4j/slf4j-api/1.8.0-beta4/slf4j-api-1.8.0-beta4.jar:$A/log4j-slf4j18-impl/2.17.0/log4j-slf4j18-impl-2.17.0.jar:$A/log4j-api/2.17.0/log4j-api-2.17.0.jar:$A/log4j-core/2.17.0/log4j-core-2.17.0.jar:$CP"
CP="$CP:$L/net/minecraftforge/accesstransformers/8.0.4/accesstransformers-8.0.4.jar"
TOML="$ROOT/development/creativeAtmosphere/build/resources/main/META-INF/mods.toml"
[ -f "$TOML" ] || { echo "FAIL not built: $TOML"; exit 1; }
unzip -p "$L/net/minecraftforge/forge/1.19.2-43.3.9/forge-1.19.2-43.3.9-universal.jar" assets/forge/lang/en_us.json > "$T/en_us.json"
mkdir -p "$T/out" "$T/work"
javac -proc:none -nowarn -cp "$CP" -d "$T/out" tools/gravity_conflict_test/GravityConflictTest.java
java --add-opens java.base/java.lang.invoke=ALL-UNNAMED --add-opens java.base/java.util.jar=ALL-UNNAMED -cp "$T/out:$CP" \
	GravityConflictTest "$T/work" "$TOML" "$T/en_us.json" > "$T/java.txt" 2>&1 || true
grep -E '^(FAIL|ALL|screen:|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/java.txt" || true
grep -q '^ALL [0-9]* OK' "$T/java.txt"
grep -q "Expected range: '\[not being installed: Creative Atmosphere implements these gravity rules itself" "$T/java.txt" \
	|| { echo "FAIL the log line does not explain the conflict"; tail -20 "$T/java.txt"; exit 1; }

if grep -rln "de\.cadentem\.create_gravity\|\"create_gravity\"" --include='*.java' development/creative*/src development/shared 2>/dev/null; then
	echo "FAIL code still names Create: Gravity"; exit 1
fi
if grep -rln "create_gravity:" kubejs/data kubejs/server_scripts kubejs/startup_scripts 2>/dev/null; then
	echo "FAIL a script still names Create: Gravity's ids"; exit 1
fi
echo "no code or script of ours names Create: Gravity"
