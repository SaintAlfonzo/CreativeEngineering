#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Boots of run r0101 one after the other (scratch_run_2027-01-01.md):  chain.sh SCRATCH BOOT[:RES[:ID,ID,...]] ...
#   S:RES:IDS        server, new superflat world: the files of S_FILES; only the first one's server properties apply, so s_ui (animals, villagers on) comes first
#   K:RES:IDS        client, full pack, capture world: the files of K_FILES (default "k_ui k_build k_food k_food/2": section 1, or the one after the slash), IDS only when given
#   D:RES:IDS        client with Distant Horizons: k_ui.qb section 2
#   P:RES:IDS        client joined to its own superflat server: p_ui.qb
# Ends at a boot that leaves a game up or with under 8 GB free. One line per row; full output in perf/runs/r0101/RES.
set -uo pipefail
cd "$(dirname "$0")/../../../.." || exit 1
S=$1; shift; B=tools/scratch_query/batches/r0101; R=perf/runs/r0101; GAME=$HOME/.cache/ce_capture/game; W=$R/watch_logs.txt
export CE_NO_JFR=1 CE_PERF=0 NOSWAP=1
Q="python3 tools/scratch_query/qrun.py"; C="python3 tools/client_capture/run_captures.py"
show() { grep -E ' \.\.\. |^totals|ABORT|not starting' "$1" | cut -c1-260; }
jvms() { for _ in $(seq 60); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && return 0; sleep 2; done; echo "a game is still up"; return 1; }
for spec in "$@"; do
	IFS=: read -r b res ids <<< "$spec"; sel=(); [ -n "${ids:-}" ] && sel=(--rows "$ids"); res=$R/${res:-${b,,}_res}; mkdir -p "$res"
	jvms || exit 1
	[ "$(df -B1G --output=avail / | tail -1)" -lt 8 ] && { echo "under 8 GB free before $b"; exit 1; }
	python3 tools/scratch_query/runner.py phase "r0101 boot $b" > /dev/null; echo "== $b $(date +%H:%M)"
	case $b in
	S) O=$S/srv_s; rm -rf "${O:?}"; a=(); for f in ${S_FILES:-s_ui s_food s_build}; do a+=("$f:1"); done
		bash $B/boot.sh prep "$O" r0101s "${a[@]}" > "$res/prep.out" 2>&1 || { tail -3 "$res/prep.out"; exit 1; }
		echo "$O/srv/logs/latest.log" > $W
		if bash $B/boot.sh up "$O" | tail -2; then
			for f in ${S_FILES:-s_ui s_food s_build}; do $Q run "$O" "$B/$f.qb" "$res" "${sel[@]}" > "$res/$f.out" 2>&1 < /dev/null; show "$res/$f.out"; done
		fi
		: > $W; bash $B/boot.sh down "$O" | tail -2; mkdir -p "$res/logs"; cp "$O"/srv/logs/*.log "$res/logs/" 2>/dev/null; rm -rf "${O:?}" ;;
	K | D) echo "$GAME/logs/latest.log" > $W; rm -f "$GAME/config/creativecommon/loading_tips_seen.csv"  # LTP-73: a player who was nowhere yet
		opt=(--file "$PWD/tools/scratch_query/r0101_ui_probe.js=kubejs/server_scripts/zz_r0101_ui_probe.js"); T=$PWD/feature_writeup/todo/build_1_4_0/tests_draft
		if [ $b = D ]; then files=k_ui; sec=2; opt+=(--dh --file "$T/tweaks_probe.js=kubejs/server_scripts/zz_tweaks_probe.js")
		else files=${K_FILES:-k_ui k_build k_food k_food/2}; sec=1; opt+=(--file "$T/g_rp_ladder.json=defaultconfigs/solraspberrypie/ladder.json"); fi
		if $C serve --game "$GAME" --xmx 6G --option renderDistance=12 "${opt[@]}" ${K_SERVE:-} > "$res/serve.out" 2>&1; then
			for g in $files; do f=${g%/*}; s=$sec; [ "$g" != "$f" ] && s=${g#*/}
				$Q client "$GAME" "$B/$f.qb" "$res" --section $s "${sel[@]}" > "$res/$f$s.out" 2>&1 < /dev/null; show "$res/$f$s.out"; done
		else echo "serve failed"; tail -3 "$res/serve.out"; fi
		: > $W; $C stop --game "$GAME" > /dev/null 2>&1; mkdir -p "$res/logs"; cp "$GAME/logs/latest.log" "$res/logs/" ;;
	P) O=$S/srv_p; rm -rf "${O:?}"; bash tools/scratch_query/prep_srv.sh "$O" r0101p A > "$res/prep.out" 2>&1
		# 3 GB beside a 5 GB client left 1.2 GB of 14 (r1231): smaller heaps, short view, no mipmaps
		sed -i 's/^-Xmx[0-9]*G/-Xmx2600M/; /FlightRecord/d' "$O/srv/user_jvm_args.txt"
		printf '%s\n' "$O/srv/logs/latest.log" "$GAME/logs/latest.log" > $W
		MALLOC_ARENA_MAX=2 CE_PAIR_XMX=4500M $Q pair "$O" "$GAME" $B/p_ui.qb "$res" "${sel[@]}" --option renderDistance=4 --option mipmapLevels=0 \
			${P_SERVE:-} > "$res/p_ui.out" 2>&1 < /dev/null; show "$res/p_ui.out"
		: > $W; mkdir -p "$res/logs"; cp "$O/srv/logs/latest.log" "$res/logs/server.log"; cp "$GAME/logs/latest.log" "$res/logs/client.log"; jvms && rm -rf "${O:?}" ;;
	*) echo "unknown boot $b"; exit 2 ;;
	esac
done
echo "== end $(date +%H:%M)"
