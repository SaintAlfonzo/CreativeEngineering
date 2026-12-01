#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# r1129pf: N timed joins of the capture client on the kept Workspace copy (CQ-PF-01 / CQ-PF-04 times).
#   joins.sh GAME TAG N [--jar PATH]...     logs -> perf/runs/r1129pf/client<TAG><i>.log; exit recordings dropped
cd "$(dirname "$0")/../../../.." || exit 1
GAME=$1; TAG=$2; N=$3; shift 3
for i in $(seq 1 "$N"); do
	python3 tools/client_capture/run_captures.py serve --game "$GAME" --world WorkspaceCopy --world-src saves/Workspace \
		--option renderDistance=32 --option simulationDistance=5 --option maxFps=60 "$@" > "$GAME/serve.out" 2>&1
	tail -1 "$GAME/serve.out"
	sleep 20
	python3 tools/client_capture/run_captures.py stop --game "$GAME" > /dev/null 2>&1
	for k in $(seq 1 100); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && break; sleep 3; done
	cp "$GAME/logs/latest.log" "perf/runs/r1129pf/client$TAG$i.log"
	rm -f "$GAME/perf/exit.jfr"
	python3 tools/scratch_query/batches/r1129pf/compare_pass.py times "perf/runs/r1129pf/client$TAG$i.log" | tail -1
done
