#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of Creative Common's privacy/ModContacts (privacy #3): blocked lookups fail as if offline in both of
# Java's HTTP clients, everything else connects. Sends nothing outside (blocked requests go to a closed local port).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"; cd "$ROOT"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
cat > "$T/LogUtils.java" <<'J'
package com.mojang.logging;
public final class LogUtils { public static org.slf4j.Logger getLogger() { return org.slf4j.LoggerFactory.getLogger("test"); } }
J
cat > "$T/FMLPaths.java" <<'J'
package net.minecraftforge.fml.loading;
public enum FMLPaths { CONFIGDIR; public java.nio.file.Path get() { return java.nio.file.Path.of("config"); } }
J
CP="$(find "$HOME/.gradle/caches/modules-2" -name 'slf4j-api-*.jar' ! -name '*sources*' | sort | tail -1)"
[ -n "$CP" ] || { echo "no slf4j-api jar in the Gradle cache"; exit 1; }
P=development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/privacy
javac -proc:none -nowarn -cp "$CP" -d "$T" "$T/LogUtils.java" "$T/FMLPaths.java" \
	$P/ModContacts.java $P/MojangReporting.java $P/../util/EarlyConfig.java tools/mod_contacts_test/com/SaintAlfonzo/creativecommon/privacy/ModContactsTest.java
java -cp "$T:$CP" com.SaintAlfonzo.creativecommon.privacy.ModContactsTest 2> >(grep -v SLF4J >&2)
