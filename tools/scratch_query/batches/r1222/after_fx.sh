#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# r1222: after the step 8 drive r1222fx ends, run the Frostbitten launches and the client reruns (client_r1222.sh fbb rerun).
cd "$(dirname "$0")/../../../.." || exit 1
S="$1"
until python3 tools/scratch_query/qrun.py drive status r1222fx 2>&1 | head -1 | grep -qE 'done|stopped|failed|driver not running'; do sleep 60; done
for i in $(seq 120); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && break; sleep 5; done
[ -z "$(bash tools/scratch_query/game_jvms.sh)" ] || { echo "$(date +%H:%M) game JVM still up, not starting"; exit 1; }
sed -i 's|^State: idle|State: running|; s|^Run: .*|Run: r1222c2 (r1222 client fbb + reruns, scratch_run_2026-12-22.md)|' feature_writeup/testing/RUNNER.md
echo "$(date +%H:%M) client fbb + rerun start"
bash tools/scratch_query/batches/r1222/client_r1222.sh "$S" fbb rerun
echo "$(date +%H:%M) after_fx done"
