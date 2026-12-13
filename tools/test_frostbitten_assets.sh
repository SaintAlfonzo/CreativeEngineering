#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# FBB-H04: Frostbitten Backport's 26.4 asset cache built offline (AssetCacheTest). Usage:
#   tools/test_frostbitten_assets.sh [CLIENT_JAR [OBJECTS_DIR]]
# Defaults: the launcher's newest 26.4 client jar and its assets/objects (ATLauncher layout, two folders above the
# instance). The reference is the assets the jar shipped before the cache, removed from git history on 2026-12-12
# (creative-split #17) and kept untracked in frostbittenbackport_assets/reference/shipped_assets_6d710f11b/. Needs
# development/frostbittenBackport/build/classes (./gradlew :frostbittenBackport:compileJava --offline first).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
LAUNCHER="$(cd "$ROOT/../.." && pwd)"
JAR="${1:-$(ls -1 "$LAUNCHER"/libraries/net/minecraft/client/26.4*/client-26.4*.jar 2>/dev/null | sort | tail -1 || true)}"
OBJ="${2:-$LAUNCHER/assets/objects}"
[ -f "$JAR" ] || { echo "SKIP: no 26.4 client jar (pass one as the first argument)"; exit 0; }
[ -d "$OBJ" ] || { echo "SKIP: no assets/objects folder"; exit 0; }
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
CP="$ROOT/development/frostbittenBackport/build/classes/java/main:$ROOT/development/frostbittenBackport/build/resources/main"
GSON="$(find "$HOME/.gradle/caches" -name 'gson-2.*.jar' ! -name '*sources*' 2>/dev/null | sort | tail -1)"
REF="$ROOT/frostbittenbackport_assets/reference/shipped_assets_6d710f11b/development/frostbittenBackport/src/main/resources/assets/frostbittenbackport"
[ -d "$REF" ] || { echo "SKIP: no reference assets (frostbittenbackport_assets/reference/, untracked)"; exit 0; }
D="$ROOT"/tools/frostbitten_test/com/SaintAlfonzo/frostbittenbackport
javac -proc:none -nowarn -cp "$CP:$GSON" -d "$T/cls" "$D"/AssetCacheTest.java
echo "jar: $(basename "$JAR")"
java -cp "$T/cls:$CP:$GSON" com.SaintAlfonzo.frostbittenbackport.AssetCacheTest "$JAR" "$OBJ" "$REF" "$T/work"
