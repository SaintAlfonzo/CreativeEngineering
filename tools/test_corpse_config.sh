#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline test of the ancient corpse settings (Creative Loot corpse/AncientCorpseConfig, corpses.md; FT18): every value of
# loot_config.json's ancient_corpses block is read (a misspelled key silently keeps its default) and fits the others.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
mkdir -p "$T/stub" "$T/out"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
X="$CP:$ROOT/development/creativeLoot/build/classes/java/main"
javac -proc:none -nowarn -cp "$T/stub:$X" -d "$T/out" tools/corpse_config_test/com/SaintAlfonzo/creativeloot/corpse/AncientCorpseConfigTest.java
java -cp "$T/stub:$T/out:$X" com.SaintAlfonzo.creativeloot.corpse.AncientCorpseConfigTest kubejs/data/creativeloot/kubejs/loot/loot_config.json > "$T/out.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/out.txt" || true
grep -q '^ALL [0-9]* OK' "$T/out.txt"
