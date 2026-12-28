#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# r1218 runner D: the client reruns after the main list (each its own client launch through client_chunks.py).
#   client_end.sh [rerun] [worldb] [dh] [afk] [cpt02]     (no argument: all, in this order)
# rerun:  perf/runs/r1218c/rerun_list.txt on the shared settings          -> perf/runs/r1218c/client_rerun/
# worldb: perf/runs/r1218c/rerun_world_b.txt on a copy of a seed 8675309 world (perf/runs/r1218c/world_b) -> client_worldb/
# dh:     CQ-BUG-02 on another copy, Distant Horizons kept                -> client_dh/
# afk:    CQ-AFK-01 with afk.idleMinutes = 0 (its batch header)           -> client_afk/
# cpt02:  CQ-CPT-02, own launch: downloads off (JAVA_TOOL_OPTIONS) and no Via Romana 2.2.3 donor in the game dir;
#         GAME/upstream (a link to the instance's upstream/) becomes a folder of links without the donor for this
#         launch only, and the link is put back after it. The instance's files are never touched.
cd "$(dirname "$0")/../../../.." || exit 1
R=perf/runs/r1218c; G=$HOME/.cache/ce_capture/game; B=tools/scratch_query/batches
J=(--jar $R/jars/creativecommon-1.3.0.jar --jar $R/jars/creativeloot-1.0.0.jar)
DONOR='via_romana-2.2.3+1.20.1-forge.jar'
steps=("$@"); [ ${#steps[@]} -eq 0 ] && steps=(rerun worldb dh afk cpt02)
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
for s in "${steps[@]}"; do
	case $s in
	rerun) chunk rerun $R/rerun_list.txt --xmx 6G --drop "DistantHorizons*" "${J[@]}" ;;
	worldb) chunk worldb $R/rerun_world_b.txt --xmx 6G --drop "DistantHorizons*" "${J[@]}" --world-src $R/world_b --world r1218c_wb ;;
	dh) echo "$B/r1216b/bugs_client.qb CQ-BUG-02" > $R/list_dh.txt
		chunk dh $R/list_dh.txt --xmx 6G "${J[@]}" --world-src $R/world_b --world r1218c_dh ;;
	afk) echo "$B/r1221a/client.qb CQ-AFK-01" > $R/list_afk.txt
		chunk afk $R/list_afk.txt --xmx 6G --drop "DistantHorizons*" "${J[@]}" --config config/creativecompat-common.toml:afk:idleMinutes=0 ;;
	cpt02) echo "$B/r1221a/client.qb CQ-CPT-02" > $R/list_cpt02.txt
		settle || exit 1
		if [ -L "$G/upstream" ]; then
			src=$(readlink "$G/upstream"); rm "$G/upstream"; mkdir "$G/upstream"
			for f in "$src"/*; do [ "$(basename "$f")" = "$DONOR" ] || ln -s "$f" "$G/upstream/"; done
			echo "$(date +%H:%M) cpt02: $G/upstream is a link folder without $DONOR"
		fi
		export JAVA_TOOL_OPTIONS=-Dcreativeengineering.donorjars.nofetch=true
		chunk cpt02 $R/list_cpt02.txt --xmx 6G --drop "DistantHorizons*" "${J[@]}"
		unset JAVA_TOOL_OPTIONS
		settle
		if [ -d "$G/upstream" ] && [ ! -L "$G/upstream" ]; then
			ls "$G/upstream" | grep -qx "$DONOR" && echo "cpt02: the client fetched $DONOR despite nofetch" && cp "$G/upstream/$DONOR" "$R/client_cpt02/" 2>/dev/null
			find "$G/upstream" -maxdepth 1 -type l -delete; rm -f "$G/upstream/$DONOR"; rmdir "$G/upstream" && ln -s "$src" "$G/upstream"
			echo "$(date +%H:%M) cpt02: $G/upstream link restored -> $(readlink "$G/upstream")"
		fi ;;
	esac
done
echo "$(date +%H:%M) client_end done"
