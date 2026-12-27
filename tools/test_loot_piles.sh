#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline checks of the loot pile timing rule (itemphysic/RestRule, feature_writeup/item_physics.md 11). Needs
# development/creativeAtmosphere/build/classes (./gradlew :creativeAtmosphere:compileJava --offline first). No game.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CP="$ROOT/development/creativeAtmosphere/build/classes/java/main"
javac -proc:none -nowarn -cp "$CP" -d "$T" "$ROOT"/tools/loot_piles_test/com/SaintAlfonzo/creativeatmosphere/itemphysic/RestRuleTest.java
java -cp "$T:$CP" com.SaintAlfonzo.creativeatmosphere.itemphysic.RestRuleTest
