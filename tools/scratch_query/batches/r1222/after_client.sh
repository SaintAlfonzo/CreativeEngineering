#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# r1222: start the step 8 retest drive (r1222fx) once the client steps (unit r1222c-client) end and no game JVM is up.
cd "$(dirname "$0")/../../../.." || exit 1
while systemctl --user is-active --quiet r1222c-client; do sleep 30; done
for i in $(seq 120); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && break; sleep 5; done
[ -z "$(bash tools/scratch_query/game_jvms.sh)" ] || { echo "$(date +%H:%M) game JVM still up, not starting"; exit 1; }
sed -i 's|^Run: .*|Run: r1222fx (r1222 step 8, scratch_run_2026-12-22.md)|' feature_writeup/testing/RUNNER.md
echo "$(date +%H:%M) starting r1222fx"
python3 tools/scratch_query/qrun.py drive start r1222fx --plan-json perf/runs/r1222/step8.plan.json &
sleep 60
python3 tools/scratch_query/scratch_timer.py start r1222fx
wait
