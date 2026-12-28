#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Headless checks of the Vibrant Vaults port (development/backportedVibrantVaults, mod-integration #201): the 101 kinds,
# the joining rule (one block entity type per kind), the wrench turn and the complete blockstates, models, textures, CT
# sprites, lang, loot tables and mining tag. tools/vibrant_vaults_test/VibrantVaultsTest.java against VaultKind.java,
# plain javac, no game and no Gradle. Picked up by tools/check_all.py like every tools/test_*.sh.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
cd "$ROOT"
MOD=development/backportedVibrantVaults
javac -nowarn -d "$T" "$MOD/src/main/java/net/zlt/create_vibrant_vaults/VaultKind.java" tools/vibrant_vaults_test/VibrantVaultsTest.java
java -cp "$T" VibrantVaultsTest "$MOD/src/main/resources" "$MOD/src/main/java" "$MOD/libs/create-1.19.2-0.5.1.i.jar"
