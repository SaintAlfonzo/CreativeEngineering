#!/usr/bin/env bash
# Offline check of Creative Compat's JEI search cache (row performance-and-server #13): the file format
# (compat/jei/SearchTextStore) and which changes to the game folder make it stale (compat/jei/FolderState).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
cd "$ROOT"
SRC=development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/jei
javac -proc:none -d "$T" "$SRC/SearchTextStore.java" "$SRC/FolderState.java" \
	tools/jei_cache_test/com/SaintAlfonzo/creativecompat/compat/jei/SearchTextStoreTest.java
java -Djava.io.tmpdir="$T" -cp "$T" com.SaintAlfonzo.creativecompat.compat.jei.SearchTextStoreTest
