#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline checks of the ice cave layout rules (CWG-H01; plan_cold_sweat.md 11.6, CS-172; row temperature #105):
# IceCaveMathTest runs Creative Worldgen's worldgen/icecave/IceCaveMath (packed ice inside, permafrost shell, floor
# cover depth, cryosol on raised floors, the distance transform). Needs development/creativeWorldgen/build/classes
# (./gradlew :creativeWorldgen:compileJava --offline first). No game, no Minecraft classes.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CP="$ROOT/development/creativeWorldgen/build/classes/java/main"
D="$ROOT"/tools/ice_cave_test/com/SaintAlfonzo/creativeworldgen/worldgen/icecave
javac -proc:none -nowarn -cp "$CP" -d "$T" "$D"/IceCaveMathTest.java
java -cp "$T:$CP" com.SaintAlfonzo.creativeworldgen.worldgen.icecave.IceCaveMathTest
