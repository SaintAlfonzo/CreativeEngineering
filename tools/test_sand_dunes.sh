#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline checks of the sand dune wave field (row biomes #30): worldgen/dune/DuneMath. Needs
# development/creativeWorldgen/build/classes (./gradlew :creativeWorldgen:compileJava --offline first). No game.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CP="$ROOT/development/creativeWorldgen/build/classes/java/main"
javac -proc:none -nowarn -cp "$CP" -d "$T" "$ROOT"/tools/dune_test/com/SaintAlfonzo/creativeworldgen/worldgen/dune/DuneMathTest.java
java -cp "$T:$CP" com.SaintAlfonzo.creativeworldgen.worldgen.dune.DuneMathTest
