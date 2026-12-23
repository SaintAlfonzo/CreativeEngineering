#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# r1223 client steps (scratch_run_2026-12-23.md), cut down from r1222/client_r1223.sh.
#   client_r1223.sh SCRATCH_DIR [jars] [list] [fbb] [pairs]    (no step: all, in this order)
# jars:  frozen copies of every build jar newer than mods/          -> perf/runs/r1223c/jars/
# list:  CQ-ATC-02, CQ-CBW-01, CQ-CFS-01, CQ-GAP-02 on one launch   -> perf/runs/r1223c/client_list/
# fbb:   FBB-35 (L3 offline, no cache), bare Frostbitten serve in its own game dir (r1212fbb/client.qb header)
# pairs: CQ-FTW-01 (B), prep_srv.sh then qrun.py pair, own server plus client
cd "$(dirname "$0")/../../../.." || exit 1
S="$1"; shift
[ -n "$S" ] || { echo "usage: client_r1223.sh SCRATCH_DIR [steps]"; exit 2; }
R=perf/runs/r1223c; G=$HOME/.cache/ce_capture/game; B=tools/scratch_query/batches
mkdir -p "$R"
L=development
JARS=($L/creativeCommon/build/libs/creativecommon-1.3.0.jar $L/creativeCompat/build/libs/creativecompat-1.1.0.jar
	$L/creativeAtmosphere/build/libs/creativeatmosphere-1.0.0.jar $L/creativeLoot/build/libs/creativeloot-1.0.0.jar
	$L/creativeDelight/build/libs/creativedelight-1.1.0.jar $L/creativeBrewing/build/libs/creativebrewing-1.0.0.jar
	$L/creativeDevtools/build/libs/creativedevtools-1.0.0.jar
	$L/backportedPowerGrid/build/libs/backportedPowerGrid-0.6.2-ce-19.2-20.jar)
J=(); OV=""
for j in "${JARS[@]}"; do J+=(--jar "$R/jars/$(basename "$j")"); OV="$OV $R/jars/$(basename "$j")"; done
steps=("$@"); [ ${#steps[@]} -eq 0 ] && steps=(jars list fbb pairs)
settle() { for i in $(seq 90); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && return 0; sleep 5; done; echo "JVM still up"; return 1; }
chunk() { # name list serve-args...
	local name=$1 list=$2; shift 2
	[ -s "$list" ] || { echo "$(date +%H:%M) $name: empty list, skipped"; return 0; }
	settle || return 1
	mkdir -p "$R/client_$name"
	echo "$(date +%H:%M) $name start"
	python3 tools/scratch_query/client_chunks.py "$list" "$R/client_$name" --chunk 12 -- "$@" > "$R/chunks_$name.out" 2>&1
	echo "$(date +%H:%M) $name rc=$?"
	grep -E '^\S+ \.\.\. ' "$R/client_$name/chunks.log" | cut -c1-220
}
pair() { # name group batch ids
	settle || return 1
	echo "$(date +%H:%M:%S) prep $1 group $2"
	local OUT="$S/r1223c_$1"; rm -rf "$OUT"
	OVERRIDEJARS="${OV# }" bash tools/scratch_query/prep_srv.sh "$OUT" "r1223c_$1" "$2" > "$R/pair_$1_prep.out" 2>&1 \
		|| { echo "prep $1 failed"; return 1; }
	echo "$(date +%H:%M:%S) pair $1 start ($4)"
	CE_PAIR_XMX=5G python3 tools/scratch_query/qrun.py pair "$OUT" "$G" "$B/$3" "$R/pair/$1" --rows "$4" "${J[@]}" \
		--drop "DistantHorizons*" > "$R/pair_$1.out" 2>&1
	echo "$(date +%H:%M:%S) pair $1 rc=$?"
	grep -E '^\S+ \.\.\. ' "$R/pair_$1.out" | cut -c1-200
	rm -rf "$OUT/srv/world" "$OUT/srv/libraries"
}
for s in "${steps[@]}"; do
	case $s in
	jars) mkdir -p "$R/jars"; for j in "${JARS[@]}"; do cp -p "$j" "$R/jars/"; done
		echo "$(date +%H:%M) jars frozen: $(ls "$R/jars" | tr '\n' ' ')" ;;
	list) printf '%s\n' "$B/r1222/c5_client.qb CQ-ATC-02,CQ-CBW-01,CQ-CFS-01" "$B/r1201d/rows/GAP.qb CQ-GAP-02" > "$R/list_main.txt"
		chunk list "$R/list_main.txt" --xmx 6G --drop "DistantHorizons*" "${J[@]}" ;;
	fbb) FG=$HOME/.cache/ce_capture/fbb_game
		DRV=development/creativeDevtools/members/capture/build/libs/cdevcapture-0.1.0.jar
		mapfile -t MJ < <(cd mods && ls *.jar | grep -vE '^frostbittenbackport-' | sed 's/[][*?]/?/g')
		D=(); for j in "${MJ[@]}"; do D+=(--drop "$j"); done
		SV=(python3 tools/client_capture/run_captures.py serve --game "$FG" --bare --jar "$DRV" "${D[@]}")  # the mods/ list already drops creativedevtools
		mkdir -p "$R/fbb"
		settle || exit 1
		echo "$(date +%H:%M) fbb L3 (offline, no cache)"
		rm -rf "$FG/frostbittenbackport_assets"
		"${SV[@]}" --config config/frostbittenbackport-client.toml:assets:offline=true > "$R/fbb/serve_l3.log" 2>&1 || echo "serve L3 failed"
		python3 tools/scratch_query/qrun.py client "$FG" $B/r1212fbb/client.qb "$R/fbb/l3_res" --rows FBB-35 > "$R/fbb/l3.out" 2>&1
		grep -E '^\S+ \.\.\. ' "$R/fbb/l3.out" | cut -c1-200
		python3 tools/client_capture/run_captures.py stop --game "$FG" > /dev/null 2>&1
		settle || exit 1 ;;
	pairs) pair ftw B r1223/woods_gold_cave.qb CQ-FTW-01 ;;
	esac
done
echo "$(date +%H:%M) client_r1223 done"
