#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of Creative Common's log acknowledger (tooling/generators-and-tests #14): the shipped rule list, the match
# and the log4j filter on a real log4j core. Console output is checked too: one note per rule, the rest gone.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"; cd "$ROOT"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
G="$HOME/.gradle/caches/modules-2/files-2.1"
CP=""
for a in org.apache.logging.log4j/log4j-api org.apache.logging.log4j/log4j-core org.slf4j/slf4j-api; do
	j="$(find "$G/$a" -name '*.jar' ! -name '*sources*' ! -name '*tests*' | sort | tail -1)"
	[ -n "$j" ] || { echo "no $a jar in the Gradle cache"; exit 1; }
	CP="$CP:$j"
done
cat > "$T/LogUtils.java" <<'J'
package com.mojang.logging;
public final class LogUtils { public static org.slf4j.Logger getLogger() { return org.slf4j.LoggerFactory.getLogger("test"); } }
J
cat > "$T/FMLPaths.java" <<'J'
package net.minecraftforge.fml.loading;
public enum FMLPaths { CONFIGDIR, GAMEDIR; public java.nio.file.Path get() { return java.nio.file.Path.of("config"); } }
J
cat > "$T/log4j2.xml" <<'X'
<Configuration status="ERROR"><Appenders><Console name="C"><PatternLayout pattern="LOG %level %msg%n"/></Console></Appenders>
<Loggers><Root level="debug"><AppenderRef ref="C"/></Root></Loggers></Configuration>
X
S=development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon
javac -proc:none -nowarn -cp "$CP" -d "$T" "$T/LogUtils.java" "$T/FMLPaths.java" $S/util/EarlyConfig.java $S/logack/*.java \
	tools/log_ack_test/com/SaintAlfonzo/creativecommon/logack/LogAckTest.java
java -cp "$T$CP" com.SaintAlfonzo.creativecommon.logack.LogAckTest \
	development/creativeCommon/src/main/resources/creativecommon_log_ack.txt "$T/logs" > "$T/out" 2> >(grep -v SLF4J >&2) || { cat "$T/out"; exit 1; }
grep -E '^(FAIL|ALL)' "$T/out"
[ "$(grep -c '^LOG .*Known, see logs/in_progress.log' "$T/out")" = 1 ] || { echo "FAIL not exactly one note"; cat "$T/out"; exit 1; }
[ "$(grep -cE '^LOG (WARN|ERROR) Known thing' "$T/out" || true)" = 0 ] || { echo "FAIL a routed line is still on the console"; exit 1; }
grep -q '^LOG WARN New problem 7' "$T/out" || { echo "FAIL a new line is gone"; exit 1; }
