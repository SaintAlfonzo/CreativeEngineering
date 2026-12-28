#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Fresh dumps from a throwaway client (note dumpall-refresh-workflow): names come out in English, which a dedicated server
# cannot do. One game JVM at a time and Distant Horizons off, as for every scratch boot. About 10 min.
#   tools/dump_client.sh RUN [--install] [serve args...]
# RUN        folder perf/runs/RUN/: log, row results and exported/ (this boot's dump files only)
# --install  copy them over kubejs/exported/ and refresh the comparison baseline (qbaseline.py refresh pack)
# Claim RUNNER.md first (skill scratch-test B1). Only the client it started is stopped.
set -uo pipefail
cd "$(dirname "$0")/.." || exit 1
RUN=${1:?RUN}; shift
INSTALL=0; [ "${1:-}" = --install ] && { INSTALL=1; shift; }
R=perf/runs/$RUN; G=$HOME/.cache/ce_capture/game; RES=$R/dump_res
[ -z "$(bash tools/scratch_query/game_jvms.sh)" ] || { echo "a game JVM is up"; exit 1; }
mkdir -p "$R"
stop() {
	local p; p=$(cat "$G/cdev_channel/pid" 2>/dev/null) || return 0
	python3 tools/client_capture/run_captures.py stop > /dev/null 2>&1
	for _ in $(seq 60); do kill -0 "$p" 2>/dev/null || return 0; sleep 1; done
	[ "$(readlink "/proc/$p/cwd")" = "$G" ] && kill -9 "$p"
}
python3 tools/client_capture/run_captures.py serve --xmx 6G "$@" > "$R/serve.out" 2>&1 < /dev/null \
	|| { tail -3 "$R/serve.out"; stop; exit 1; }
touch "$R/start"
python3 tools/scratch_query/qrun.py client "$G" tools/scratch_query/batches/dump/client_dump.qb "$RES" > "$R/qrun.out" 2>&1
rc=$?
grep -aoE '\[dumpall\] [0-9]+/[0-9]+ ok.*|\[cdevdump(names|icons)\] .*ms\)' "$G/logs/latest.log" | cut -c1-300
cp "$G/logs/latest.log" "$R/latest.log"; cp "$G/logs/kubejs/server.log" "$R/kubejs_server.log" 2>/dev/null; cp "$G"/logs/{acknowledged,in_progress}.log "$R/" 2>/dev/null
stop
rm -rf "$R/exported"; mkdir -p "$R/exported"
(cd "$G/kubejs/exported" && find . -type f -newer "$OLDPWD/$R/start" -print0 | xargs -0 cp --parents -t "$OLDPWD/$R/exported")
echo "$(find "$R/exported" -type f | wc -l) dump files in $R/exported"
if [ "$rc" = 0 ] && [ "$INSTALL" = 1 ]; then
	cp -r "$R/exported/." kubejs/exported/
	python3 tools/scratch_query/qbaseline.py refresh pack "$G"
fi
exit "$rc"
