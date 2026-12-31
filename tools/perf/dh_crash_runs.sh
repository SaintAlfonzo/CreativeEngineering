#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# Repeats the Distant Horizons benchmark to provoke the damaged-heap crash (performance-and-server #66), without a flight
# recording. EXTRA holds more Java options. Not -XX:+VerifyDuringGC: a check freezes the game for 55 s at 6 GB, and the
# benchmark takes the client for dead (r1231gc, heapcheck1).
#     [EXTRA="-XX:..."] dh_crash_runs.sh RES NAME FIRST LAST      launches NAME<FIRST> to NAME<LAST>; RES/stop ends the loop
cd "$(dirname "$0")/../.." || exit 1
R=$1
mkdir -p "$R"; rm -f "$R/stop"
for n in $(seq "$3" "$4"); do
	[ -e "$R/stop" ] && { echo "stopped before $n"; break; }
	[ "$(df -B1G --output=avail / | tail -1)" -lt 8 ] && { echo "under 8 GB free, stopped before $n"; break; }
	before=$(ls ~/.cache/ce_capture/game/hs_err*.log | wc -l)
	echo "$(date +%H:%M) $2$n start"
	CE_NO_JFR=1 CE_JVM_ARGS="$EXTRA" \
		timeout 1500 python3 tools/perf/dh_bench.py run "$R/$2$n" --world-src perf/runs/r1227dh/world_base > "$R/$2$n.out" 2>&1
	echo "$(date +%H:%M) $2$n rc=$? new crash logs: $(($(ls ~/.cache/ce_capture/game/hs_err*.log | wc -l) - before))"
	for _ in $(seq 60); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && break; sleep 2; done
done
