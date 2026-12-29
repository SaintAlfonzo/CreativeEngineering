#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test of the wood textures made on the client (Creative Delight compat/art/WoodArt, plan_wood_kitchen.md): every one
# must equal what the texture kit (texturetools/specs/wood_kit_kitchen.json) makes, pixel for pixel.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
A="$ROOT/development/creativeDelight/src/main/java/com/SaintAlfonzo/creativedelight/compat/art"
cd "$ROOT"
python3 -m texturetools.cli.wood_kit texturetools/specs/wood_kit_kitchen.json "$T/kit" >/dev/null
javac -encoding UTF-8 -proc:none -d "$T/classes" "$A/Recolour.java" "$A/ArtRecipes.java" "$A/WoodRules.java" "$A/WoodArt.java" \
	tools/wood_art_test/com/SaintAlfonzo/creativedelight/compat/art/WoodArtTest.java
java -cp "$T/classes" com.SaintAlfonzo.creativedelight.compat.art.WoodArtTest "$T/kit" \
	minecraft="$ROOT/../../libraries/net/minecraft/client/1.19.2/client-1.19.2.jar" \
	farmersdelight=development/creativeDelight/libs/FarmersDelight-1.19.2-1.2.4.jar \
	vinery=upstream/letsdo-vinery-fabric-1.5.5.jar quark="$(echo mods/Quark-3*.jar)" \
	cookingforblockheads="$(echo mods/cookingforblockheads-*.jar)" botania="$(echo mods/Botania-*.jar)" \
	immersiveengineering="$(echo mods/ImmersiveEngineering-*.jar)" upgrade_aquatic="$(echo mods/upgrade_aquatic-*.jar)" \
	architects_palette="$(echo mods/Architects-Palette-*.jar)" | tee "$T/out.txt"
grep -q '^ALL [0-9]* OK' "$T/out.txt"
