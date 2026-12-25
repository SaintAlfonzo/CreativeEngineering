#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# r1224: the client launches after the main list, each through client_chunks.py, one after the other.
#   client_end.sh [rerun] [rerun2] [rerun3] [rest] [worldb] [nodonor] [dhA] [dhB] [rpcarry] [norevive]     (no argument: all, in this order)
# rerun:   perf/runs/r1224/rerun_client.txt on the shared settings       -> perf/runs/r1224c/rerun/
# rerun2:  perf/runs/r1224/rerun2_client.txt, the read marker of the changelog set to an old version (CQ-CL-16)
#          -> perf/runs/r1224c/rerun2/
# rerun3:  perf/runs/r1224/rerun3_client.txt                                -> perf/runs/r1224c/rerun3/
# rest:    perf/runs/r1224/rest_client.txt, rows written late                -> perf/runs/r1224c/rest/
# worldb:  CQ-WE-39 on a copy of a seed 8675309 world (perf/runs/r1218c/world_b)
# nodonor: UPW-02, downloads off and no Farmer's Structures donor: GAME/upstream (a link to the instance's upstream/)
#          becomes a folder of links without that jar for this launch only, then the link is put back
# dhA/dhB: CQ-BUG-04 with Distant Horizons kept (serve --dh), ImmediatelyFast's fast_buffer_upload as shipped / false
# norevive: ELB-43 without NumaRevive
# rpcarry: CQ-RPI-94, old Raspberry Pie value 0.5 and no [fleet_footed] section in the client's copies
cd "$(dirname "$0")/../../../.." || exit 1
R=perf/runs/r1224c; G=$HOME/.cache/ce_capture/game; B=tools/scratch_query/batches; T=$R/tmp; mkdir -p $T
J=(); for j in "$PWD"/perf/runs/r1224/jars/*.jar; do J+=(--jar "$j"); done
DONOR='FarmersStructures-1.0.6-1.21.1_neoforge.jar'
NODH=(--drop "DistantHorizons*")
steps=("$@"); [ ${#steps[@]} -eq 0 ] && steps=(rerun rerun2 rest worldb nodonor dhA dhB rpcarry norevive)
settle() { for i in $(seq 90); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && return 0; sleep 5; done; echo "JVM still up"; return 1; }
chunk() { # name list serve-args...
	local name=$1 list=$2; shift 2
	settle || return 1
	mkdir -p "$R/$name"
	echo "$(date +%H:%M) $name start"
	python3 tools/scratch_query/client_chunks.py "$list" "$R/$name" --chunk 6 -- --xmx 6G "${J[@]}" "$@" > "$R/$name.out" 2>&1
	echo "$(date +%H:%M) $name rc=$?"
	grep -E '^\S+ \.\.\. ' "$R/$name/chunks.log" | cut -c1-220
}
for s in "${steps[@]}"; do
	case $s in
	rerun) chunk rerun perf/runs/r1224/rerun_client.txt "${NODH[@]}" ;;
	rerun2) echo 1.0.0 > $T/changelog_seen.txt
		chunk rerun2 perf/runs/r1224/rerun2_client.txt "${NODH[@]}" --file "$PWD/$T/changelog_seen.txt=config/creativecommon/changelog_seen.txt" ;;
	rerun3|rerun4|rerun5) chunk "$s" perf/runs/r1224/${s}_client.txt "${NODH[@]}" ;;
	rest) chunk rest perf/runs/r1224/rest_client.txt "${NODH[@]}" ;;
	norevive|norevive2|norevive3) echo "$B/r1224/client/rest_world.qb ELB-43" > $T/norevive.txt
		chunk "$s" $T/norevive.txt "${NODH[@]}" --drop "numarevive-*.jar" ;;
	worldb) printf '%s\n' "$B/r1224/client/world_own.qb CQ-WE-39" > $T/worldb.txt
		chunk worldb $T/worldb.txt "${NODH[@]}" --world-src $PWD/perf/runs/r1218c/world_b --world r1224c_wb ;;
	nodonor) echo "$B/r1224/client/ui_own.qb UPW-02" > $T/nodonor.txt
		settle || exit 1
		src=
		if [ -L "$G/upstream" ]; then
			src=$(readlink "$G/upstream"); rm "$G/upstream"; mkdir "$G/upstream"
			for f in "$src"/*; do [ "$(basename "$f")" = "$DONOR" ] || ln -s "$f" "$G/upstream/"; done
		fi
		export JAVA_TOOL_OPTIONS=-Dcreativeengineering.donorjars.nofetch=true
		chunk nodonor $T/nodonor.txt "${NODH[@]}"
		unset JAVA_TOOL_OPTIONS
		settle
		if [ -n "$src" ]; then
			find "$G/upstream" -maxdepth 1 -type l -delete
			rmdir "$G/upstream" && ln -s "$src" "$G/upstream"
			echo "$(date +%H:%M) nodonor: upstream link restored: $([ -L "$G/upstream" ] && echo yes || echo NO)"
		fi ;;
	dhA|dhC|dhD) echo "$B/r1224/client/world_nether_dh.qb CQ-BUG-04" > $T/dh.txt
		chunk "$s" $T/dh.txt --dh ;;
	dhB) echo "$B/r1224/client/world_nether_dh.qb CQ-BUG-04" > $T/dh.txt
		sed 's/"fast_buffer_upload": true/"fast_buffer_upload": false/' config/immediatelyfast.json > $T/immediatelyfast.json
		chunk dhB $T/dh.txt --dh --file "$PWD/$T/immediatelyfast.json=config/immediatelyfast.json" ;;
	rpcarry) echo "$B/r1201d/rows/RP.qb CQ-RPI-94" > $T/rp.txt
		awk '/^\[/{f=($0 ~ /^\[fleet_footed\]/)} !f' config/creativeelements-common.toml > $T/creativeelements-common.toml
		chunk rpcarry $T/rp.txt "${NODH[@]}" --config config/solraspberrypie-client.toml:effects:fleetFootedFov=0.5 \
			--file "$PWD/$T/creativeelements-common.toml=config/creativeelements-common.toml" ;;
	esac
done
echo "$(date +%H:%M) client_end done"
