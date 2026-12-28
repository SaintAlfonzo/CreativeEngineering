#!/usr/bin/env bash
# Offline check of the loading screen tips (feature_writeup/loading_tips.md; TODO interface #33, #44, #45, #48): Creative
# Common's loadingtips/ classes on sample files (malformed ones, config, operator and dimension gates, config values,
# key placeholders, weights over 1000 draws), then every tip file the pack ships: ids, config keys, key names, length.
# Tip files: development/creativeCommon/, development/creativeCompat/ and development/creativeDelight/ resources,
# kubejs/assets/creativetips/. Classes: development/creativeCommon/build/classes. Classpath: tools/java_test_cp.sh.
# Build first: ./gradlew :creativeCommon:compileJava --offline
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
mkdir -p "$T/stub/assets/minecraft/lang" "$T/test"
# the mapped jar has no assets; Language reads this at class load
echo '{"key.categories.inventory": "Inventory"}' > "$T/stub/assets/minecraft/lang/en_us.json"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$T/stub:$CP" -d "$T/test" tools/loading_tips_test/com/SaintAlfonzo/creativecommon/loadingtips/*.java
java -Djava.io.tmpdir="$T" -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativecommon.loadingtips.LoadingTipsTest "$ROOT" > "$T/java.txt" 2>&1 || true
grep -E '^(FAIL|note|ALL|[0-9]+ FAILED)|Exception|Error|^	at com|^Caused' "$T/java.txt" | grep -v 'skipped' || true
grep -q '^ALL [0-9]* OK' "$T/java.txt"
