#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Boots of run r1231 one after the other: chain.sh SCRATCH BOOT...   (A K P F X W; R KR FR: the reruns; commands: scratch_run_2026-12-31.md 2)
# Ends at a boot that leaves a game up or with under 8 GB free. One line per row; full output in perf/runs/r1231/<boot>_res.
set -uo pipefail
cd "$(dirname "$0")/../../../.." || exit 1
S=$1; shift; B=tools/scratch_query/batches/r1231; R=perf/runs/r1231; GAME=$HOME/.cache/ce_capture/game; export CE_NO_JFR=1
jvms() { for _ in $(seq 60); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && return 0; sleep 2; done; echo "a game is still up"; return 1; }
srv() {  # LEVEL BATCH RES [qrun options]
	bash $B/boot.sh prep "$S/$1" "$1" "$2:1" > "$R/$1.prep.out" 2>&1 && bash $B/boot.sh up "$S/$1" | tail -2 &&
		bash $B/boot.sh run "$S/$1" "$R/$3" "$2" "${@:4}" && LOOPS=2400 bash $B/boot.sh wait "$R/$3" "$2" 60
	bash $B/boot.sh down "$S/$1"
}
for b in "$@"; do
	jvms || exit 1
	[ "$(df -B1G --output=avail / | tail -1)" -lt 8 ] && { echo "under 8 GB free before $b"; exit 1; }
	python3 tools/scratch_query/runner.py phase "r1231 boot $b" > /dev/null; echo "== $b $(date +%H:%M)"; mkdir -p "$R"
	case $b in
	A) srv r1231a a_server a_res ;;
	W) GROUP=B srv r1231w w_world ${W_RES:-w_res} ${W_ROWS:+--rows "$W_ROWS"} ;;
	R) srv r1231a a_server ${A_RES:-a_rerun} --rows ${A_ROWS:-RC-223,PTH-31,CSW-252,CSW-253,CSW-254} ;;
	K | KR) o=k_res; a=(); [ $b = KR ] && { o=${K_RES:-k_rerun}; a=(--rows "${K_ROWS:-HTD-52,CMP-125,HTD-53}"); }
		python3 tools/client_capture/run_captures.py serve --game "$GAME" --option renderDistance=12 \
		--file "$PWD/tools/scratch_query/r1231_probe.js=kubejs/server_scripts/zz_r1231_probe.js" > "$R/k_serve.out" 2>&1 &&
		python3 tools/scratch_query/qrun.py client "$GAME" $B/k_client.qb $R/$o "${a[@]}" 2>&1 | grep -E ' \.\.\. |^totals' | cut -c1-260
		python3 tools/client_capture/run_captures.py stop --game "$GAME" > /dev/null 2>&1 ;;
	P) bash tools/scratch_query/prep_srv.sh "$S/r1231p" r1231p A > "$R/p.prep.out" 2>&1; sed -i 's/^-Xmx[0-9]*G/-Xmx2600M/; /FlightRecord/d' "$S/r1231p/srv/user_jvm_args.txt"
		# 3 GB beside a 5 GB client left 1.2 GB of 14 (limit 1.5): smaller heaps, no recording, few malloc arenas, short view, no mipmaps
		MALLOC_ARENA_MAX=2 CE_PAIR_XMX=4500M python3 tools/scratch_query/qrun.py pair "$S/r1231p" "$GAME" $B/p_pair.qb $R/${P_RES:-p_res} ${P_ROWS:+--rows "$P_ROWS"} --option renderDistance=4 --option mipmapLevels=0 \
			--config config/creativecommon-common.toml:creative_menu:disabled=false 2>&1 | grep -E ' \.\.\. |^totals|ABORT|stopped' | cut -c1-260 ;;
	F) bash $B/client_own.sh fog "$GAME" $R/f_res 2>&1 | tail -8 | cut -c1-260 ;;
	FR) bash $B/client_own.sh fog "$GAME" $R/f_rerun --rows CMP-98 2>&1 | tail -8 | cut -c1-260 ;;
	X) bash $B/client_own.sh fbb $R/x_res 2>&1 | tail -4 | cut -c1-260 ;;
	esac
done
echo "== end $(date +%H:%M)"
