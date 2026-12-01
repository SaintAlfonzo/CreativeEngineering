#!/usr/bin/env bash
# Offline checks for the T3 world generation and lighting hooks (feature_writeup/perf.md 3.10): PerfGenTest runs Creative
# Common's perf classes with a real JFR recording: thread-safe tables, per-id strides, flags following the recording,
# biome lookups at the outermost call, light batches with the block and sky passes apart, nested noise parts with self
# times, the density function spike (names gone from the router RandomState builds) and the timed wrapper; then
# tools/perf/perf_tests_t3.py renders the World generation and Lighting report sections from a synthetic parse cache. Runs against
# development/creativeCommon/build/classes (./gradlew :creativeCommon:compileJava --offline first). No game needed.
# Inputs: development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/perf/*, tools/perf_hooks_test/*,
#   tools/perf/report_t3.py, tools/perf/report_md.py, tools/perf/perf_tests_t3.py
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
mkdir -p "$T/stub" "$T/test"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$T/stub:$CP" -d "$T/test" tools/perf_hooks_test/com/SaintAlfonzo/creativecommon/perf/PerfGenTest.java 2>&1 | grep -v 'warning\|unchecked\|deprecat\|Unsafe' || true
java -cp "$T/stub:$T/test:$CP" com.SaintAlfonzo.creativecommon.perf.PerfGenTest > "$T/gen.txt" 2>&1 || true
grep -E '^(ok|FAIL|skip|info|ALL|[0-9]+ FAILED)|Exception|Error' "$T/gen.txt" | sed "s|^$T/||" || true
grep -q '^ALL [0-9]* OK' "$T/gen.txt"
python3 tools/perf/perf_tests_t3.py | grep -v '^ok'
