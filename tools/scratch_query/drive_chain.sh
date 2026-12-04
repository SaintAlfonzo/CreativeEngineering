#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Runs scratch drives one after the other from a queue file (skill scratch-test, B3).
#   drive_chain.sh QUEUE      QUEUE: one "RUN PLAN.json" per line (PLAN "-" = the run exists, resume it), # comments
# The queue is read again after every drive, so lines can be added, moved or removed while it runs; finished runs are
# skipped. Every drive gets its check-in timer (scratch_timer.py). Ends when no line is left, on a QUEUE.stop file, on a
# STOP file in the drive that ran, or when a drive cannot finish after one resume. Set QROWS_DIR and JFR_MAX before it.
cd "$(dirname "$0")/../.." || exit 1
Q=${1:?usage: drive_chain.sh QUEUE}; L=${Q%.txt}.log
T=tools/scratch_query
state() { python3 -c 'import json,sys;print(json.load(open(sys.argv[1]))["status"])' "perf/runs/$1/drive/state.json" 2>/dev/null; }
log() { echo "$(date '+%F %T') $*" >> "$L"; }
drive() {  # RUN PLAN
  while [ -n "$(bash $T/game_jvms.sh)" ]; do sleep 20; done
  ( sleep 120; python3 $T/scratch_timer.py start "$1" ) >> "$L" 2>&1 &
  if [ -z "$(state "$1")" ]; then
    python3 $T/qrun.py drive start "$1" --plan-json "$2" --session "$(basename "${Q%/*}") chain" >> "$L" 2>&1
  else
    python3 $T/qrun.py drive resume "$1" >> "$L" 2>&1
  fi
  log "drive $1 ended rc=$? state=$(state "$1")"
}
tried=" "
while [ ! -f "$Q.stop" ]; do
  next=""
  while read -r run plan _; do
    case "$run" in ''|'#'*) continue ;; esac
    case "$tried" in *" $run "*) continue ;; esac
    next=$run; break
  done < "$Q"
  [ -z "$next" ] && { log "chain done"; exit 0; }
  tried="$tried$next "
  case "$(state "$next")" in done) continue ;; esac
  log "chain: $next"
  drive "$next" "$plan"
  [ "$(state "$next")" = running ] && drive "$next" "$plan"
  [ -f "perf/runs/$next/drive/STOP" ] && { log "chain ends: $next has a STOP file"; exit 1; }
  case "$(state "$next")" in done|incomplete) ;; *) log "chain ends: $next is $(state "$next")"; exit 1 ;; esac
done
log "chain ends: $Q.stop"
