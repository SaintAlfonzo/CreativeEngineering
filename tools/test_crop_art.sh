#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test of the crop looks built from the player's Fancy Crops, or vanilla (Creative Delight compat/art/CropArtRecipes,
# B132). With a folder as argument the made files are written there.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
GSON="$(find "$HOME/.gradle/caches/modules-2/files-2.1/com.google.code.gson/gson" -name '*.jar' ! -name '*sources*' | sort | tail -1)"
CD="$ROOT/development/creativeDelight"
A="$CD/src/main/java/com/SaintAlfonzo/creativedelight/compat/art"
javac -encoding UTF-8 -proc:none -cp "$GSON" -d "$T" "$A/Recolour.java" "$A/CropArtRecipes.java" \
	"$ROOT/tools/crop_art_test/com/SaintAlfonzo/creativedelight/compat/art/CropArtTest.java"
java -cp "$T:$GSON" com.SaintAlfonzo.creativedelight.compat.art.CropArtTest \
	"$ROOT/../../libraries/net/minecraft/client/1.19.2/client-1.19.2.jar" "$ROOT/resourcepacks/Fancy Crops v1.2.zip" \
	"$CD/members/vintage/src/main/resources" "$CD/members/delightful/src/main/resources" "$@" | tee "$T/out.txt"
grep -q '^ALL [0-9]* OK' "$T/out.txt"
