#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline checks of the snow drift column rules (plan_cold_sweat.md 6.6.3 and 6.6.4; rows biomes #18, #19):
# DriftMathTest runs Creative Worldgen's worldgen/drift/DriftMath (flat and trap columns, digging whole ground blocks,
# hollow fill, the one-block wall cap, cryosol or permafrost by depth, rim falloff and wobble) against the
# cross-section of 6.6.3. Needs development/creativeWorldgen/build/classes (./gradlew :creativeWorldgen:compileJava
# --offline first). No game, no Minecraft classes.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CP="$ROOT/development/creativeWorldgen/build/classes/java/main"
D="$ROOT"/tools/snow_drift_test/com/SaintAlfonzo/creativeworldgen/worldgen/drift
javac -proc:none -nowarn -cp "$CP" -d "$T" "$D"/DriftMathTest.java
java -cp "$T:$CP" com.SaintAlfonzo.creativeworldgen.worldgen.drift.DriftMathTest
