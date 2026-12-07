#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Live heap of the scratch server whose working directory is DIR (default: the current directory), after a forced
# full GC (jcmd GC.run, then GC.heap_info). Run r1206pr (2026-12-06), perf_stress.md STRS-01 / -04 heap checks.
#   live_heap.sh [DIR] [HISTO_OUT]
# Prints "LIVEHEAP <MB> MB pid <PID>"; with HISTO_OUT also writes the top 40 lines of GC.class_histogram there.
# Finds the pid with pgrep -x java + readlink /proc/PID/cwd only (never prints command lines: they hold the token).
DIR=$(readlink -f "${1:-$PWD}")
OUTF=${2:-}
PID=
for p in $(pgrep -x java); do
	[ "$(readlink -f /proc/$p/cwd 2>/dev/null)" = "$DIR" ] && PID=$p && break
done
if [ -z "$PID" ]; then echo "LIVEHEAP none: no java process in $DIR"; exit 1; fi
jcmd "$PID" GC.run >/dev/null 2>&1
USED=$(jcmd "$PID" GC.heap_info 2>/dev/null | sed -nE 's/.*garbage-first heap +total [0-9]+K, used ([0-9]+)K.*/\1/p' | head -1)
if [ -z "$USED" ]; then echo "LIVEHEAP unreadable pid $PID"; exit 1; fi
echo "LIVEHEAP $((USED / 1024)) MB pid $PID"
if [ -n "$OUTF" ]; then
	jcmd "$PID" GC.class_histogram 2>/dev/null | head -40 > "$OUTF"
	echo "histogram -> $OUTF"
fi
