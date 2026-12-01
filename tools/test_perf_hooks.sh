#!/usr/bin/env bash
# Offline checks for the T2 server tick hooks (feature_writeup/perf.md 3.8): PerfHooksTest runs Creative Common's perf
# classes with a real JFR recording: nested timers and self time, per-second tables, flags following the recording,
# RandomTickStats / NeighborUpdateStats written with ids, the deep level from a second recording (its events land in the
# main recording, PerfLevel marks and cost), the Forge event bus wrapping (eventbus 6.0.3 as in the pack: calls timed,
# unregister still works, late listeners wrapped) and the cost of a hook with recording off. PerfLoadTest covers the T5
# loading hooks (perf.md 3.9): stages, reload listeners, KubeJS scripts, saved data and data fixes, JEI. PerfFramesTest
# covers the T4 client frame hooks (perf.md 3.11): sections and self times, frame parts, renderers, client listeners. Runs against
# development/creativeCommon/build/classes (./gradlew :creativeCommon:compileJava --offline first). No game needed.
# Inputs: development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/perf/*, tools/perf_hooks_test/*
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
# the pack runs eventbus 6.0.3 (instance.json); the shared recipe has 6.0.5
CP="$(echo "$CP" | tr ':' '\n' | grep -v '/eventbus/' | paste -sd:):$(ls "$L"/net/minecraftforge/eventbus/6.0.3/*.jar | grep -v sources | head -1)"
# PerfLoadTest reads @MixinMerged (the data fixer mixins are named from it)
CP="$CP:$(ls "$L"/org/spongepowered/mixin/0.8.4/mixin-0.8.4.jar)"
mkdir -p "$T/stub" "$T/test"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$T/stub:$CP" -d "$T/test" tools/perf_hooks_test/com/SaintAlfonzo/creativecommon/perf/*.java 2>&1 | grep -v 'warning\|unchecked\|deprecat\|Unsafe' || true
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativecommon.perf.PerfHooksTest > "$T/java.txt" 2>&1 || true
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativecommon.perf.PerfLoadTest > "$T/load.txt" 2>&1 || true
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativecommon.perf.PerfFramesTest > "$T/frames.txt" 2>&1 || true
grep -E '^(ok|FAIL|skip|info|ALL|[0-9]+ FAILED)|Exception|Error' "$T/java.txt" "$T/load.txt" "$T/frames.txt" | sed "s|^$T/||" || true
grep -q '^ALL [0-9]* OK' "$T/java.txt" # a FAIL line or a crash fails the script
grep -q '^ALL [0-9]* OK' "$T/load.txt"
grep -q '^ALL [0-9]* OK' "$T/frames.txt"
