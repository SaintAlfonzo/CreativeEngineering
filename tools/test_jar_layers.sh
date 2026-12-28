#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of the jar layer math (Creative Compat compat/JarLayers, items/jars #2): 36 dusts at 3 per layer, the
# level, lossless packing, the part of a sprite dust is drawn with. Build first: ./gradlew :creativeCompat:compileJava --offline
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CLS="$ROOT/development/creativeCompat/build/classes/java/main"
cd "$ROOT"
javac -proc:none -cp "$CLS" -d "$T" tools/jar_layers_test/JarLayersTest.java
java -cp "$T:$CLS" JarLayersTest
