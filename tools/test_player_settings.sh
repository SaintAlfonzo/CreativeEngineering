#!/usr/bin/env bash
# Offline check of Creative Common's playersettings/SettingsBundle: what a player's settings zip holds, and that a
# received one changes only options.txt and the pack's listed player files (TODO releases #6,
# feature_writeup/plan_update_pipeline.md R12, R14). Compiles the classes themselves, with a stand-in for Forge's FMLPaths.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
cd "$ROOT"
CP="$(find "$HOME/.gradle/caches/modules-2" -name 'slf4j-api-*.jar' ! -name '*sources*' | sort | tail -1)"
[ -n "$CP" ] || { echo "no slf4j-api jar in the Gradle cache"; exit 1; }
SRC=development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon
javac -proc:none -cp "$CP" -d "$T" tools/pack_config_test/stub/net/minecraftforge/fml/loading/FMLPaths.java \
	"$SRC/config/PackConfigApply.java" "$SRC/playersettings/SettingsBundle.java" \
	tools/pack_config_test/com/SaintAlfonzo/creativecommon/playersettings/SettingsBundleTest.java
java -Djava.io.tmpdir="$T" -cp "$T:$CP" com.SaintAlfonzo.creativecommon.playersettings.SettingsBundleTest 2> >(grep -v SLF4J >&2)
