#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of the sprites made while the game loads (metal-and-materials #3 and #4, structure-contents #7): the Java
# palette swap gives the same pixels as textureswapper/palette_swap.py on the installed files, for the four recolors of
# RecolorPack and every rose gold sprite; the rose gold blockstates, models and loot tables name only files that exist, and each
# block has a name. Compiles the two pure classes itself. A source that is not installed is skipped with a line.
# Inputs: tools/recolor_test/, texturetools/, development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/recolor/, development/creativeEngineering/src/main/java/com/SaintAlfonzo/creativeengineering/decor/
set -euo pipefail
cd "$(dirname "$0")/.."
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
ANNOTATIONS="$(find "${GRADLE_USER_HOME:-$HOME/.gradle}/caches" -name 'jsr305-*.jar' ! -name '*sources*' | head -1)"
javac -proc:none -nowarn -cp "$ANNOTATIONS" -d "$T" tools/recolor_test/RecolorTest.java \
	development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/recolor/PaletteSwap.java \
	development/creativeEngineering/src/main/java/com/SaintAlfonzo/creativeengineering/decor/RoseGoldFiles.java
python3 tools/recolor_test/compare.py "$T"
