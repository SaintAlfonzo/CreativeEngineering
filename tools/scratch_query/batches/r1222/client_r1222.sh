#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# r1222 client steps 5 to 7 (scratch_run_2026-12-22.md section 4), modeled on r1218/client_end.sh and r1218/pairs.sh.
#   client_r1222.sh SCRATCH_DIR [jars] [list] [dh] [cpt02] [fbb] [pairs]    (no step: all, in this order)
# jars:  frozen copies of the 5 build jars newer than mods/ (jarstamp.py pending) -> perf/runs/r1222c/jars/
# list:  perf/runs/r1222/client_list.txt, chunked capture-client launches                -> perf/runs/r1222c/client_list/
# dh:    CQ-BUG-02, Distant Horizons kept, seed 8675309 world copy (perf/runs/r1218c/world_b) -> client_dh/
# cpt02: CQ-CPT-02, downloads off, no Via Romana 2.2.3 donor in GAME/upstream (link folder swapped and put back)
# fbb:   FBB-35 (L3 offline, no cache) and CQ-FBB-35b (L4 retry), bare Frostbitten serve in its own game dir
#        (r1212fbb/client.qb header). FBB-36 deferred: no Minecraft 26.4 client jar on the machine.
# pairs: CQ-SRM-04 (A), SQ-TSY-01 (A), CQ-FTW-01 (B): prep_srv.sh then qrun.py pair, own server plus client.
# rerun: the client batch-fault fixes (CQ-LNG-01, CQ-CMP-71, CQ-GAP-02) on one launch, then pairs CQ-SRM-04, SQ-TSY-01.
cd "$(dirname "$0")/../../../.." || exit 1
S="$1"; shift
[ -n "$S" ] || { echo "usage: client_r1222.sh SCRATCH_DIR [steps]"; exit 2; }
R=perf/runs/r1222c; G=$HOME/.cache/ce_capture/game; B=tools/scratch_query/batches
mkdir -p "$R"
JARS=(development/creativeCommon/build/libs/creativecommon-1.3.0.jar development/creativeCompat/build/libs/creativecompat-1.1.0.jar
	development/creativeAtmosphere/build/libs/creativeatmosphere-1.0.0.jar development/creativeLoot/build/libs/creativeloot-1.0.0.jar
	development/backportedPowerGrid/build/libs/backportedPowerGrid-0.6.2-ce-19.2-20.jar)
J=(); OV=""
for j in "${JARS[@]}"; do J+=(--jar "$R/jars/$(basename "$j")"); OV="$OV $R/jars/$(basename "$j")"; done
DONOR='via_romana-2.2.3+1.20.1-forge.jar'
steps=("$@"); [ ${#steps[@]} -eq 0 ] && steps=(jars list dh cpt02 fbb pairs)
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
	local OUT="$S/r1222c_$1"; rm -rf "$OUT"
	OVERRIDEJARS="${OV# }" bash tools/scratch_query/prep_srv.sh "$OUT" "r1222c_$1" "$2" > "$R/pair_$1_prep.out" 2>&1 \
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
	list) grep -v '^#' perf/runs/r1222/client_list.txt | grep -v '^$' > "$R/list_main.txt"
		chunk list "$R/list_main.txt" --xmx 6G --drop "DistantHorizons*" "${J[@]}" ;;
	dh) echo "$B/r1216b/bugs_client.qb CQ-BUG-02" > "$R/list_dh.txt"
		chunk dh "$R/list_dh.txt" --xmx 6G "${J[@]}" --world-src perf/runs/r1218c/world_b --world r1222c_dh ;;
	cpt02) echo "$B/r1221a/client.qb CQ-CPT-02" > "$R/list_cpt02.txt"
		settle || exit 1
		src=""
		if [ -L "$G/upstream" ]; then
			src=$(readlink "$G/upstream"); rm "$G/upstream"; mkdir "$G/upstream"
			for f in "$src"/*; do [ "$(basename "$f")" = "$DONOR" ] || ln -s "$f" "$G/upstream/"; done
			echo "$(date +%H:%M) cpt02: GAME/upstream is a link folder without $DONOR"
		fi
		JAVA_TOOL_OPTIONS=-Dcreativeengineering.donorjars.nofetch=true \
			chunk cpt02 "$R/list_cpt02.txt" --xmx 6G --drop "DistantHorizons*" "${J[@]}"
		settle
		if [ -n "$src" ] && [ -d "$G/upstream" ] && [ ! -L "$G/upstream" ]; then
			ls "$G/upstream" | grep -qx "$DONOR" && echo "cpt02: the client fetched $DONOR despite nofetch" && cp "$G/upstream/$DONOR" "$R/client_cpt02/" 2>/dev/null
			find "$G/upstream" -maxdepth 1 -type l -delete; rm -f "$G/upstream/$DONOR"; rmdir "$G/upstream" && ln -s "$src" "$G/upstream"
			echo "$(date +%H:%M) cpt02: GAME/upstream link restored"
		fi ;;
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
		settle || exit 1
		echo "$(date +%H:%M) fbb L4 (retry, offline default)"
		"${SV[@]}" > "$R/fbb/serve_l4.log" 2>&1 || echo "serve L4 failed"
		python3 tools/scratch_query/qrun.py client "$FG" $B/r1212fbb/client.qb "$R/fbb/l4_res" --rows CQ-FBB-35b > "$R/fbb/l4.out" 2>&1
		grep -E '^\S+ \.\.\. ' "$R/fbb/l4.out" | cut -c1-200
		python3 tools/client_capture/run_captures.py stop --game "$FG" > /dev/null 2>&1
		settle ;;
	rerun) printf '%s\n' "$B/r1222/c5_client.qb CQ-LNG-01,CQ-CMP-71" "$B/r1201d/rows/GAP.qb CQ-GAP-02" > "$R/list_rerun.txt"
		chunk rerun "$R/list_rerun.txt" --xmx 6G --drop "DistantHorizons*" "${J[@]}"
		pair srm2 A r1205/C3_pair.qb CQ-SRM-04
		pair tsy2 A r1201d/rows/TSY.qb SQ-TSY-01 ;;
	pairs) pair srm A r1205/C3_pair.qb CQ-SRM-04
		pair tsy A r1201d/rows/TSY.qb SQ-TSY-01
		pair ftw B r1222/c5_client.qb CQ-FTW-01 ;;
	esac
done
echo "$(date +%H:%M) client_r1222 done"
