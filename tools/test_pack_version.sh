#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test of the pack version check on join (Creative Common packversion/PackVersion, deploy.md; FT01): an
# older client is disconnected, so the compare is run over every released version. Needs creativeCommon's build/classes.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
mkdir -p "$T/stub" "$T/out"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
CL=kubejs/assets/creativecommon/changelog
VERSIONS="$(ls "$CL" | grep -E '^[0-9][0-9.]*\.md$' | sed 's/\.md$//' | sort -V)"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/pack_version_test/stub/net/minecraftforge/network/NetworkRegistry.java
javac -proc:none -nowarn -cp "$T/stub:$CP" -d "$T/out" tools/pack_version_test/com/SaintAlfonzo/creativecommon/packversion/PackVersionTest.java
# shellcheck disable=SC2086
java -Djava.io.tmpdir="$T" -cp "$T/stub:$T/out:$CP" com.SaintAlfonzo.creativecommon.packversion.PackVersionTest kubejs/pack_version.txt $VERSIONS > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
