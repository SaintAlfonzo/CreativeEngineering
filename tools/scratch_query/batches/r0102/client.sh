#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Client launches of run r0102 (scratch_run_2027-01-02.md):  client.sh SECTION RES [ID,ID,...]
#   section 1: shared launch; section 2: a launch with the creative menu on; 1+2: both on a launch with the creative menu on. One line per row; full output in perf/runs/r0102/RES.
set -uo pipefail
cd "$(dirname "$0")/../../../.." || exit 1
sec=$1; res=perf/runs/r0102/$2; sel=(); [ -n "${3:-}" ] && sel=(--rows "$3"); mkdir -p "$res/logs"
GAME=$HOME/.cache/ce_capture/game; C="python3 tools/client_capture/run_captures.py"; export CE_NO_JFR=1 CE_PERF=0 NOSWAP=1
[ -z "$(bash tools/scratch_query/game_jvms.sh)" ] || { echo "a game is up"; exit 1; }
[ "$(df -B1G --output=avail / | tail -1)" -lt 8 ] && { echo "under 8 GB free"; exit 1; }
opt=(); for p in r0101 r0102; do opt+=(--file "$PWD/tools/scratch_query/${p}_ui_probe.js=kubejs/server_scripts/zz_${p}_ui_probe.js"); done
[ "$sec" != 1 ] && opt+=(--config config/creativecommon-common.toml:creative_menu:disabled=false)
python3 tools/scratch_query/runner.py phase "client section $sec" > /dev/null; echo "== section $sec $(date +%H:%M)"
if $C serve --game "$GAME" --xmx 6G --option renderDistance=12 "${opt[@]}" > "$res/serve.out" 2>&1; then
	for k in ${sec//+/ }; do
		python3 tools/scratch_query/qrun.py client "$GAME" tools/scratch_query/batches/r0102/fu_client.qb "$res" --section "$k" "${sel[@]}" > "$res/client$k.out" 2>&1 < /dev/null
		grep -E ' \.\.\. |^totals|ABORT|not starting' "$res/client$k.out" | cut -c1-300
	done
else echo "serve failed"; tail -5 "$res/serve.out"; fi
$C stop --game "$GAME" > /dev/null 2>&1; cp "$GAME/logs/latest.log" "$res/logs/client$sec.log"; echo "== end $(date +%H:%M)"
