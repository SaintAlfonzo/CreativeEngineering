#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# r1219 runner F: the client block of the 1.4.0 bugfix and stale-test pass (scratch_run_2026-12-18.md 10.3 step 6) and of
# the food and farming never-run pass (9.1 steps 2 and 3). Model: batches/r1218/client_end.sh and pairs.sh (runner D).
#   client_runs.sh SCRATCH_DIR [main] [tt04] [rpi94] [ccb03] [ff] [pairs] [ov03] [rps] [pairrerun] [rerun] [rerun2] [rerun3]   (no step: all but rerun, in order)
# main:  perf/runs/r1219/client/main_list.txt (client_list.txt without the own-launch and pair rows below), chunks of 12
# tt04:  CQ-TT-04, own launch with paletteDemo = true (its @commands)
# rpi94: CQ-RPI-94, own launch with fleetFootedFov 0.5 in Raspberry Pie's client toml (RP.qb row header)
# ccb03: CQ-CCB-03, own bare launch on Common + Compat without JEI (CCB.qb @modset cpp_chain compat + Devtools)
# ff:    perf/runs/r1219ff/client_list.txt (CQ-MG-20, CQ-CM-33, then CQ-POT-02 alone, F3+T)
# pairs: perf/runs/r1219/client/pair_list.txt (CQ-TSY-01, CQ-IP-64), own group A server plus client each
# pairrerun: perf/runs/r1219/client/pair_rerun_list.txt lines `name group batch ids resdir` (pair fix reruns)
# ov03:  CQ-OV-03 pair (r1219ff)
# rps:   CQ-RPS-02, -09, -14, -15 isolated pair (RPS.qb @@text: server `rps only` + 5 jars, client drops every other jar)
# rerun, rerun2, rerun3: perf/runs/r1219/client/<step>_list.txt on the main settings -> client/<step>/ (fix cycles 1 to 3)
# Client: the four build jars the r1219 server drives swapped in (perf/runs/r1219/client_jars/, --jar); server: prep_srv.sh
# swaps the same builds in by itself.
cd "$(dirname "$0")/../../../.." || exit 1
S="$1"; shift; R=perf/runs/r1219; C=$R/client; F=perf/runs/r1219ff; G=$HOME/.cache/ce_capture/game; B=tools/scratch_query/batches
J=(); for j in $R/client_jars/*.jar; do J+=(--jar "$j"); done
steps=("$@"); [ ${#steps[@]} -eq 0 ] && steps=(main tt04 rpi94 ccb03 ff pairs ov03 rps)
settle() { for i in $(seq 90); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && return 0; sleep 5; done; echo "JVM still up"; return 1; }
memok() { for i in $(seq 120); do m=$(awk '/MemAvailable/{print int($2/1048576)}' /proc/meminfo); [ "$m" -ge 8 ] && return 0; sleep 10; done; echo "memory below 8 GB"; return 1; }
run_name() { sed -i -E "s|^Run: .*|Run: r1219 client block (runner F): $1|" feature_writeup/testing/RUNNER.md; }
drops() { # keep-regex -> --drop args for every other instance jar
	local J2; mapfile -t J2 < <(cd mods && ls *.jar | grep -vE "$1" | sed 's/[][*?]/?/g')
	D=(); for j in "${J2[@]}"; do D+=(--drop "$j"); done
}
chunk() { # name resdir list serve-args...
	local name=$1 res=$2 list=$3; shift 3
	[ -s "$list" ] || { echo "$(date +%H:%M) $name: empty list, skipped"; return 0; }
	settle || return 1
	mkdir -p "$res"; run_name "$name ($list)"
	echo "$(date +%H:%M) $name start"
	python3 tools/scratch_query/client_chunks.py "$list" "$res" --chunk 12 -- "$@" > "$res/chunks.out" 2>&1
	echo "$(date +%H:%M) $name rc=$?"
	grep -E '^\S+ \.\.\. ' "$res/chunks.log" | cut -c1-220
}
pair() { # name group batch ids resdir [extra qrun args]
	local name=$1 grp=$2 batch=$3 ids=$4 res=$5; shift 5
	settle || return 1; memok || return 1
	mkdir -p "$res"; run_name "pair $name ($ids)"
	OUT="$S/r1219c_$name"; rm -rf "$OUT"
	echo "$(date +%H:%M:%S) prep $name group $grp"
	bash tools/scratch_query/prep_srv.sh "$OUT" "r1219c_$name" "$grp" > "$res/../pair_${name}_prep.out" 2>&1 || { echo "prep $name failed"; return 1; }
	echo "$(date +%H:%M:%S) pair $name start ($ids)"
	CE_PAIR_XMX=5G python3 tools/scratch_query/qrun.py pair "$OUT" "$G" "$B/$batch" "$res" --rows "$ids" "${J[@]}" \
		--drop "DistantHorizons*" "$@" > "$res/../pair_$name.out" 2>&1
	echo "$(date +%H:%M:%S) pair $name rc=$?"
	grep -E '^\S+ \.\.\. ' "$res/../pair_$name.out" | cut -c1-200
}
for s in "${steps[@]}"; do
	case $s in
	main) chunk main $C/main $C/main_list.txt --xmx 6G --drop "DistantHorizons*" "${J[@]}" ;;
	rerun|rerun2|rerun3) chunk $s $C/$s $C/${s}_list.txt --xmx 6G --drop "DistantHorizons*" "${J[@]}" ;;
	tt04) echo "$B/r1201d/rows/TT.qb CQ-TT-04" > $C/list_tt04.txt
		chunk tt04 $C/tt04 $C/list_tt04.txt --xmx 6G --drop "DistantHorizons*" "${J[@]}" \
			--config config/creativecommon-common.toml:tooltips:paletteDemo=true ;;
	rpi94) chunk rpi94 $C/rpi94 $C/list_rpi94.txt --xmx 6G --drop "DistantHorizons*" "${J[@]}" \
		--config config/solraspberrypie-client.toml:effects:fleetFootedFov=0.5 ;;
	ccb03) drops '^(rhino-forge|architectury|kubejs-forge|cdevperfbot|creativecommon|creativedevtools|creativecompat|creativeatmosphere|SereneSeasons)-'
		chunk ccb03 $C/ccb03 $C/list_ccb03.txt --xmx 4G --bare --jar $R/client_jars/creativeatmosphere-1.0.0.jar \
			--jar $R/client_jars/creativecompat-1.1.0.jar "${D[@]}" ;;
	ff) chunk ff $F/client $F/client_list.txt --xmx 6G --drop "DistantHorizons*" "${J[@]}" ;;
	pairs) mkdir -p $C/pair
		while read -r name grp batch ids; do pair "$name" "$grp" "$batch" "$ids" "$C/pair/$name"; done < $C/pair_list.txt ;;
	pairrerun) while read -r name grp batch ids res; do pair "$name" "$grp" "$batch" "$ids" "$res"; done < $C/pair_rerun_list.txt ;;
	ov03) mkdir -p $F/pair; pair ov03 A r1205/C2_oven_pair.qb CQ-OV-03 "$F/pair/ov03" ;;
	rps) settle || exit 1; memok || exit 1; mkdir -p $C/pair; run_name "pair rps (CQ-RPS-02, -09, -14, -15)"
		OUT="$S/r1219c_rps"; rm -rf "$OUT"
		echo "$(date +%H:%M:%S) rps modset build"
		python3 tools/scratch_query/qmodset.py build "$OUT" r1219c_rps B \
			rps only '+creativecommon-*' '+creativedevtools-*' '+kubejs-forge-*' '+rhino-forge-*' '+architectury-*' \
			> $C/pair_rps_prep.out 2>&1 || { echo "rps build failed"; exit 1; }
		drops '^(solRaspberryPie|creativecommon|creativedevtools|kubejs-forge|rhino-forge|architectury)-'
		echo "$(date +%H:%M:%S) pair rps start"
		CE_PAIR_XMX=5G python3 tools/scratch_query/qrun.py pair "$OUT" "$G" $B/r1201d/rows/RPS.qb $C/pair/rps \
			--rows CQ-RPS-02,CQ-RPS-09,CQ-RPS-14,CQ-RPS-15 "${D[@]}" \
			--config "config/solraspberrypie-client.toml:dietLog:extraWidth=\"x\"" > $C/pair_rps.out 2>&1
		echo "$(date +%H:%M:%S) pair rps rc=$?"
		grep -E '^\S+ \.\.\. ' $C/pair_rps.out | cut -c1-200 ;;
	esac
done
settle
echo "$(date +%H:%M:%S) client_runs done"
