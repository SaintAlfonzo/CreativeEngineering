#!/usr/bin/env bash
# Offline tests for the perf report (feature_writeup/perf.md 3.7): the Markdown report on a synthetic parse cache
# (causes, slow ticks, missing-event reasons, loading timeline, drill-down, nothing quoted from a log line with a
# token) and PerfParse on a real JFR recording of a tiny JVM (types.tsv, no token argument in the output).
# Inputs: tools/perf/perf_report.py, tools/perf/report_md.py, tools/perf/PerfParse.java, tools/perf/perf_tests.py
set -euo pipefail
cd "$(dirname "$0")/.."
python3 tools/perf/perf_tests.py
