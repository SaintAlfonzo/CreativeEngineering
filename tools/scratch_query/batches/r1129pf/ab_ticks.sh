#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# r1129pf SQ-PF-16: normal-level cost of the server tick hooks. Per variant a fresh group B world (seed 8675309),
# four survival bots standing around spawn, 60 s settle, then `forge tps` every 10 s for 240 s; prints the mean of the
# overworld mean tick times. Variant "off" sets the eleven T2 normal events (RandomTickStats .. RunConditions) to
# enabled=false in the scratch server's perf/ce-server.jfc.
#   ab_ticks.sh OUTBASE VARIANT...      e.g. ab_ticks.sh $SCRATCH/abt on off on off   -> one CSV line per variant
cd "$(dirname "$0")/../../../.." || exit 1
BASE=$1; shift
echo "variant,samples,mean_tick_ms,min_ms,max_ms"
n=0
for v in "$@"; do
	n=$((n + 1)); OUT=$BASE/$n
	NOSWAP=1 bash tools/scratch_query/prep_srv.sh "$OUT" "abt$n" B difficulty=normal spawn-monsters=true spawn-animals=true > "$OUT.prep.log" 2>&1 || { echo "$v,prep failed"; continue; }
	if [ "$v" = off ]; then
		for e in RandomTickStats WeatherStats SpawnStats FunctionStats CommandBlockStats ScheduledTickStats NeighborUpdateStats ListenerStats PathfindStats PerfLevel RunConditions; do
			sed -i -E "s|(<event name=\"creativecommon\.$e\"><setting name=\"enabled\">)true|\1false|" "$OUT/srv/perf/ce-server.jfc"
		done
	fi
	bash tools/creative_labels_test/scratch_server.sh boot "$OUT" > /dev/null 2>&1
	for k in $(seq 1 200); do grep -qE 'Done \(|Crash report|Failed to start' "$OUT/srv/logs/latest.log" 2>/dev/null && break; sleep 3; done
	C="bash tools/creative_labels_test/scratch_server.sh cmd $OUT"
	i=0
	for p in "40 0" "-40 0" "0 40" "0 -40"; do
		i=$((i + 1)); set -- $p
		$C "pbot spawn ab$i $1 100 $2 minecraft:overworld survival" > /dev/null
	done
	sleep 5
	for i in 1 2 3 4; do $C "spreadplayers 0 0 0 60 false ab$i" > /dev/null; done
	$C "effect give @a minecraft:resistance 1000 4 true" > /dev/null
	sleep 60
	mark=$(wc -l < "$OUT/srv/logs/latest.log")
	for k in $(seq 1 24); do $C "forge tps minecraft:overworld" > /dev/null; sleep 10; done
	tail -n +"$mark" "$OUT/srv/logs/latest.log" | grep -oE 'Mean tick time: [0-9.]+' | grep -oE '[0-9.]+' > "$OUT.ticks"
	python3 -c "import sys; v=[float(x) for x in open(sys.argv[1]).read().split()]; print('%s,%d,%.2f,%.2f,%.2f' % (sys.argv[2], len(v), sum(v)/len(v), min(v), max(v)) if v else sys.argv[2]+',0')" "$OUT.ticks" "$v"
	bash tools/creative_labels_test/scratch_server.sh stop "$OUT" > /dev/null 2>&1
	for k in $(seq 1 100); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && break; sleep 2; done
	rm -rf "${OUT:?}/srv/abt$n"
done
