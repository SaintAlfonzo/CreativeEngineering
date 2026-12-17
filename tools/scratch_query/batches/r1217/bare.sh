#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# r1217: the bare Frostbitten Backport launches (rows of r1212fbb/client.qb with "own launch"), one client at a time.
#     bash tools/scratch_query/batches/r1217/bare.sh RESDIR
# Launch 1: FBB-33, FBB-37 (assets folder fresh). Launch 2: FBB-35 (offline=true in the client toml, assets folder fresh).
# Launch 3: CQ-FBB-35b (online again, the folder of launch 2). Starts only while no other game JVM runs.
cd "$(dirname "$0")/../../../.." || exit 1
RES=${1:?result folder}; mkdir -p "$RES"
F=$HOME/.cache/ce_capture/fbb_game
say() { echo "$(date '+%F %H:%M') $*" | tee -a "$RES/bare.log"; }
mapfile -t JJ < <(cd mods && ls -- *.jar | grep -vE '^frostbittenbackport-' | sed 's/[][*?]/?/g')
D=(); for j in "${JJ[@]}"; do D+=(--drop "$j"); done
S=(--game "$F" --bare --jar "$PWD/development/creativeDevtools/members/capture/build/libs/cdevcapture-0.1.0.jar" "${D[@]}")
up() {
	local n=$1 t; shift
	for t in $(seq 60); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && break; sleep 1; done
	[ -z "$(bash tools/scratch_query/game_jvms.sh)" ] || { say "$n: another game JVM runs, skipped"; return 1; }
	timeout 1000 python3 tools/client_capture/run_captures.py serve "$@" > "$RES/serve_$n.log" 2>&1 && say "$n serving" || { say "$n serve failed"; return 1; }
}
rows() { python3 tools/scratch_query/qrun.py client "$F" tools/scratch_query/batches/r1212fbb/client.qb "$RES/r1212fbb_client_res" --rows "$1" | tail -8; }
down() { timeout 90 python3 tools/client_capture/run_captures.py stop --game "$F" > /dev/null 2>&1; say "stopped"; }
rm -rf "${F:?}/frostbittenbackport_assets"
up bare1 "${S[@]}" && rows FBB-33,FBB-37; down
rm -rf "${F:?}/frostbittenbackport_assets"
up bare2 "${S[@]}" --config config/frostbittenbackport-client.toml:assets:offline=true && rows FBB-35; down
up bare3 "${S[@]}" && rows CQ-FBB-35b; down
say "bare launches done"
