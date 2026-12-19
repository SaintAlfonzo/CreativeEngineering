#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# r1218 runner D: the pair lines of client_pair.txt (own server plus capture client, qrun.py pair), then the rejoin rows
# (own launch: CQ-CMP-56a dresses, the save is copied and served again with the compass slot off, CQ-CMP-56b, CQ-CS-19).
# Server: prep_srv.sh with the same build swaps as the server drives; client: the same Common and Loot builds (--jar).
#   pairs.sh SCRATCH_DIR [pair|rejoin|all]
cd "$(dirname "$0")/../../../.." || exit 1
S="$1"; WHAT="${2:-all}"; G=$HOME/.cache/ce_capture/game; R=perf/runs/r1218c
J="--jar $R/jars/creativecommon-1.3.0.jar --jar $R/jars/creativeloot-1.0.0.jar"
B=tools/scratch_query/batches
settle() { for i in $(seq 90); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && return 0; sleep 5; done; echo "JVM still up"; return 1; }
pair() { # name group batch ids
	settle || return 1
	echo "$(date +%H:%M:%S) prep $1 group $2"
	OUT="$S/r1218c_$1"; rm -rf "$OUT"
	OVERRIDEJARS="$R/jars/creativecommon-1.3.0.jar $R/jars/creativeloot-1.0.0.jar" \
		bash tools/scratch_query/prep_srv.sh "$OUT" "r1218c_$1" "$2" > "$R/pair_$1_prep.out" 2>&1 || { echo "prep $1 failed"; return 1; }
	echo "$(date +%H:%M:%S) pair $1 start ($4)"
	CE_PAIR_XMX=5G python3 tools/scratch_query/qrun.py pair "$OUT" "$G" "$B/$3" "$R/pair/$1" --rows "$4" $J \
		--drop "DistantHorizons*" > "$R/pair_$1.out" 2>&1
	echo "$(date +%H:%M:%S) pair $1 rc=$?"
	grep -E '^\S+ \.\.\. ' "$R/pair_$1.out" | cut -c1-200
}
if [ "$WHAT" = pair ] || [ "$WHAT" = all ]; then
	pair crwe B r1211/client_pair.qb CQ-CR-112,CQ-WE-38
	pair srm A r1205/C3_pair.qb CQ-SRM-04
fi
if [ "$WHAT" = rejoin ] || [ "$WHAT" = all ]; then
	settle || exit 1
	RJ=$R/rejoin; mkdir -p "$RJ"
	echo "$(date +%H:%M:%S) rejoin 56a launch"
	python3 tools/client_capture/run_captures.py serve --xmx 6G --drop "DistantHorizons*" $J --world rejoin_a \
		> "$RJ/serve_a.log" 2>&1 || { echo "serve a failed"; exit 1; }
	python3 tools/scratch_query/qrun.py client "$G" $B/r1215/rejoin.qb "$RJ/a_res" --rows CQ-CMP-56a > "$RJ/a.out" 2>&1
	grep -E '^\S+ \.\.\. ' "$RJ/a.out" | cut -c1-200
	python3 tools/client_capture/run_captures.py stop > /dev/null 2>&1
	settle || exit 1
	rm -rf "$S/rejoin_copy"; cp -r "$G/saves/rejoin_a" "$S/rejoin_copy"
	echo "$(date +%H:%M:%S) rejoin 56b launch"
	python3 tools/client_capture/run_captures.py serve --xmx 6G --drop "DistantHorizons*" $J --world-src "$S/rejoin_copy" \
		--world rejoin_b --config config/creativeequipment-common.toml:curios:compass=false > "$RJ/serve_b.log" 2>&1 || { echo "serve b failed"; exit 1; }
	python3 tools/scratch_query/qrun.py client "$G" $B/r1215/rejoin.qb "$RJ/b_res" --rows CQ-CMP-56b,CQ-CS-19 > "$RJ/b.out" 2>&1
	grep -E '^\S+ \.\.\. ' "$RJ/b.out" | cut -c1-200
	python3 tools/client_capture/run_captures.py stop > /dev/null 2>&1
	settle
fi
echo "$(date +%H:%M:%S) pairs done"
