#!/usr/bin/env bash
# Offline check of Creative Common's config/PackConfigApply: pack files, player files and the per-file version that
# replaces a player file once (TODO releases #7, feature_writeup/plan_update_pipeline.md R4). Compiles the class itself,
# with a stand-in for Forge's FMLPaths; needs the slf4j jars of the Gradle cache.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
cd "$ROOT"
CP="$(find "$HOME/.gradle/caches/modules-2" -name 'slf4j-api-*.jar' ! -name '*sources*' | sort | tail -1)"
[ -n "$CP" ] || { echo "no slf4j-api jar in the Gradle cache"; exit 1; }
javac -proc:none -cp "$CP" -d "$T" tools/pack_config_test/stub/net/minecraftforge/fml/loading/FMLPaths.java \
	development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/config/PackConfigApply.java \
	development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/playersettings/SettingsBundle.java \
	tools/pack_config_test/com/SaintAlfonzo/creativecommon/config/PackConfigApplyTest.java
java -cp "$T:$CP" com.SaintAlfonzo.creativecommon.config.PackConfigApplyTest 2> >(grep -v SLF4J >&2)
