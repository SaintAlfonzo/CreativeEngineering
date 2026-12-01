#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# r1129pf SQ-PF-21: normal-level cost of the worldgen hooks. Per variant a fresh group B world (seed 8675309), boot,
# Chunky square radius 200 at 3000 3000, Chunky's own total time; variant "off" sets the eight T3 normal events
# (ChunkStatusStats .. LightStats) to enabled=false in the scratch server's perf/ce-server.jfc.
#   ab_worldgen.sh OUTBASE VARIANT...      e.g. ab_worldgen.sh $SCRATCH/abw on off on    -> one CSV line per variant
cd "$(dirname "$0")/../../../.." || exit 1
BASE=$1; shift
echo "variant,chunks,total_time,boot_done_s"
n=0
for v in "$@"; do
	n=$((n + 1)); OUT=$BASE/$n
	NOSWAP=1 bash tools/scratch_query/prep_srv.sh "$OUT" "abw$n" B difficulty=normal > "$OUT.prep.log" 2>&1 || { echo "$v,prep failed"; continue; }
	if [ "$v" = off ]; then
		for e in ChunkStatusStats ChunkQueueStats FeatureStats CarverStats StructureStats SurfaceStats BiomeLookupStats LightStats; do
			sed -i -E "s|(<event name=\"creativecommon\.$e\"><setting name=\"enabled\">)true|\1false|" "$OUT/srv/perf/ce-server.jfc"
		done
	fi
	bash tools/creative_labels_test/scratch_server.sh boot "$OUT" > /dev/null 2>&1
	for k in $(seq 1 200); do grep -qE 'Done \(|Crash report|Failed to start' "$OUT/srv/logs/latest.log" 2>/dev/null && break; sleep 3; done
	done_s=$(grep -oE 'Done \([0-9.]+s\)' "$OUT/srv/logs/latest.log" | grep -oE '[0-9.]+')
	C="bash tools/creative_labels_test/scratch_server.sh cmd $OUT"
	for c in "chunky shape square" "chunky world minecraft:overworld" "chunky center 3000 3000" "chunky radius 200" "chunky start"; do $C "$c" > /dev/null; done
	for k in $(seq 1 400); do grep -q 'Task finished' "$OUT/srv/logs/latest.log" && break; sleep 3; done
	line=$(grep -m1 'Task finished' "$OUT/srv/logs/latest.log")
	chunks=$(echo "$line" | grep -oE 'Processed: [0-9]+' | grep -oE '[0-9]+'); tt=$(echo "$line" | grep -oE 'Total time: [0-9:]+' | sed 's/Total time: //')
	echo "$v,$chunks,$tt,$done_s"
	bash tools/creative_labels_test/scratch_server.sh stop "$OUT" > /dev/null 2>&1
	for k in $(seq 1 100); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && break; sleep 2; done
	rm -rf "${OUT:?}/srv/abw$n"
done
