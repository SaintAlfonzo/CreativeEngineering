#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline checks of the dropped item weights (rows item-physics #28, #29): the rules (itemphysic/WeightRules) and the
# table feature_writeup/item_weights.csv, which must give every item family a weight. Needs
# development/creativeAtmosphere/build/classes (./gradlew :creativeAtmosphere:compileJava --offline first). No game.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CP="$ROOT/development/creativeAtmosphere/build/classes/java/main"
javac -proc:none -nowarn -cp "$CP" -d "$T" "$ROOT"/tools/item_weight_test/com/SaintAlfonzo/creativeatmosphere/itemphysic/WeightRulesTest.java
FAMILIES=$(ls "$ROOT"/kubejs/data/creativeatmosphere/tags/items/physics/family/ | sed 's/\.json$//')
java -cp "$T:$CP" com.SaintAlfonzo.creativeatmosphere.itemphysic.WeightRulesTest "$ROOT/feature_writeup/item_weights.csv" $FAMILIES
