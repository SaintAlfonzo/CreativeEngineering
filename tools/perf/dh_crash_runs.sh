#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# Repeats the Distant Horizons benchmark to provoke the damaged-heap crash (performance-and-server #66), without a flight
# recording and with Java's own heap check at every collection cycle, which prints the damaged reference.
#     dh_crash_runs.sh RES FIRST LAST      launches heapcheck<FIRST> to <LAST>; RES/stop ends the loop after a launch
cd "$(dirname "$0")/../.." || exit 1
R=$1
mkdir -p "$R"; rm -f "$R/stop"
for n in $(seq "$2" "$3"); do
	[ -e "$R/stop" ] && { echo "stopped before $n"; break; }
	[ "$(df -B1G --output=avail / | tail -1)" -lt 8 ] && { echo "under 8 GB free, stopped before $n"; break; }
	before=$(ls ~/.cache/ce_capture/game/hs_err*.log | wc -l)
	echo "$(date +%H:%M) heapcheck$n start"
	CE_NO_JFR=1 CE_JVM_ARGS="-XX:+UnlockDiagnosticVMOptions -XX:+VerifyDuringGC -Xlog:gc+verify=info,gc+marking=info:file=$PWD/$R/heapcheck$n.gc.log" \
		timeout 1500 python3 tools/perf/dh_bench.py run "$R/heapcheck$n" --world-src perf/runs/r1227dh/world_base > "$R/heapcheck$n.out" 2>&1
	echo "$(date +%H:%M) heapcheck$n rc=$? new crash logs: $(($(ls ~/.cache/ce_capture/game/hs_err*.log | wc -l) - before))"
	for _ in $(seq 60); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && break; sleep 2; done
done
