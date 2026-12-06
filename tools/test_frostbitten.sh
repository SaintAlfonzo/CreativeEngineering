#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline checks of Frostbitten Backport's pure rules (plan_cold_sweat.md 2.8; rows temperature #20, #29 to #32):
# FrostbittenRulesTest runs FrostbittenRules (ice ball damage, throw timing and range, the powder snow conversion
# timer, the Freezing effect's frozen ticks; part B: icicle base share, WTHIT stages, segments, clusters, crevasse thick
# spots) with Minecraft 26.4-rc-1's numbers. Needs
# development/frostbittenBackport/build/classes (./gradlew :frostbittenBackport:compileJava --offline first).
# No game, no Minecraft classes.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CP="$ROOT/development/frostbittenBackport/build/classes/java/main"
D="$ROOT"/tools/frostbitten_test/com/SaintAlfonzo/frostbittenbackport
javac -proc:none -nowarn -cp "$CP" -d "$T" "$D"/FrostbittenRulesTest.java
java -cp "$T:$CP" com.SaintAlfonzo.frostbittenbackport.FrostbittenRulesTest
