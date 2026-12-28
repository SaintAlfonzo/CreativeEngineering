#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of the shared missing-donor chat line (development/shared/upstream/ce/shared/DonorWarning.java): its
# components and the once-per-player rule. Compiles the shared source itself against the mapped Forge jar; no game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
mkdir -p "$T/stub" "$T/test"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$T/stub:$CP" -d "$T/test" development/shared/upstream/ce/shared/DonorJars.java \
	development/shared/upstream/ce/shared/DonorWarning.java tools/donor_warning_test/DonorWarningTest.java 2>&1 | grep -v 'warning\|annotation' || true
java -cp "$T/stub:$T/test:$CP" DonorWarningTest > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
