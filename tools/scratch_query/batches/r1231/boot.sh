#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Hand-driven boots of run r1231 (scratch_run_2026-12-31.md); as r1230/boot.sh.
#   boot.sh prep OUT LEVEL FILE:SECTION [FILE:SECTION ...]   the first with prep_srv.sh, the later ones' actions on the same OUT
#                                                         GROUP=B in the environment: a normal world instead of the flat one
#   boot.sh up OUT          boot and wait          boot.sh run OUT RES FILE [qrun options]   detached; output RES/FILE.out
#   boot.sh wait RES FILE   wait up to 580 s for the end of that batch                       boot.sh down OUT
set -uo pipefail
INST="$(cd "$(dirname "$0")/../../../.." && pwd)"; cd "$INST" || exit 1
B=tools/scratch_query/batches/r1231; Q="python3 tools/scratch_query/qrun.py"; S=tools/creative_labels_test/scratch_server.sh
c=$1; shift
case $c in
prep) OUT=$1; L=$2; shift 2
  [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] || { echo "a game JVM is up"; exit 1; }
  df -h / | tail -1; mkdir -p "$OUT"
  $Q prep "$B/${1%%:*}.qb" "${1##*:}" ${GROUP:-A} --out "$OUT" --level "$L" 2>&1 | tail -12; shift
  # a second prep_srv.sh run would wipe the files of the first section
  for fs in "$@"; do python3 -c 'import sys; sys.path.insert(0, "tools/scratch_query"); import qdrive, qrows
print("\n".join(qdrive.prep_actions(sys.argv[3], qrows.prep_of(qrows.section_of(sys.argv[1], sys.argv[2]), "A"))))' "$B/${fs%%:*}.qb" "${fs##*:}" "$OUT"; done ;;
up) OUT=$1; [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] || { echo "a game JVM is up"; exit 1; }
  mkdir -p "$OUT/oldcrash"; mv "$OUT"/srv/crash-reports/* "$OUT/oldcrash/" 2>/dev/null; rm -f "$OUT/srv/logs/latest.log"
  setsid nohup bash $S boot "$OUT" > "$OUT/boot.out" 2>&1 < /dev/null &
  sleep 5; timeout 590 bash tools/scratch_query/wait_boot.sh "$OUT" 580; bash tools/scratch_query/game_jvms.sh | cut -c1-80 ;;
run) OUT=$1; RES=$2; F=$3; shift 3; mkdir -p "$RES"
  grep -q "Done (" "$OUT/srv/logs/latest.log" || { echo "server not ready"; exit 1; }
  setsid nohup $Q run "$OUT" "$B/$F.qb" "$RES" "$@" > "$RES/$F.out" 2>&1 < /dev/null & echo started ;;
wait) RES=$1; F=$2; for i in $(seq 1 ${LOOPS:-115}); do grep -qE '^totals:|not starting' "$RES/$F.out" && break; sleep 5; done
  grep -E ' \.\.\. |^totals' "$RES/$F.out" | cut -c1-260 | tail -${3:-30} ;;
down) OUT=$1; bash tools/scratch_query/stop_wait.sh "$OUT" 2>&1 | tail -2; bash tools/scratch_query/game_jvms.sh | cut -c1-80; df -h / | tail -1 ;;
esac
