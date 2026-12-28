#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline checks of the pets plan in Creative Compat (plan_pet_overhaul.md PET-58, PET-59) against
# development/creativeCompat/build/classes (run ./gradlew :creativeCompat:compileJava --offline first):
# tools/pets_test: ShareTest, what sharing puts in chat and how it is cut; ClickModesTest, the modes a click takes a cat
# through; ItemSpotsTest, where cats may push or carry an item; GuideTest, the Cat Care Guide fits its pages;
# PetGuardTest, what a click does about the wander and guard modes of other pets; ClaimStoreTest,
# the claims kept for Xaero's map. No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
CP="$CP:$ROOT/development/creativeCompat/build/classes/java/main"
mkdir -p "$T/stub" "$T/test"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$T/stub:$CP" -d "$T/test" $(find tools/pets_test -name '*.java') 2>&1 | grep -v 'warning\|annotation' || true
# the game's own language file is not in the mapped jar
mkdir -p "$T/stub/assets/minecraft/lang"
echo '{"chat.square_brackets": "[%s]"}' > "$T/stub/assets/minecraft/lang/en_us.json"
for test in share.ShareTest cats.ClickModesTest cats.ItemSpotsTest cats.GuideTest pets.PetGuardTest claims.ClaimStoreTest; do
	java -cp "$T/stub:$T/test:$CP" "com.SaintAlfonzo.creativecompat.$test" > "$T/java.txt" 2>&1 || true
	grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/java.txt" || true
	grep -q '^ALL [0-9]* OK' "$T/java.txt" # a FAIL line or a crash fails the script
done
