#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Wait on a running drive as one background job (no agent polling): trims finished steps (qtrim.py) every 5 minutes and
# exits with one EVENT line when TARGET steps have finished, the driver is gone, nothing was written for IDLE minutes, or
# memory, swap, load or disk stays over its limit for a minute (checked every 30 s).
# Usage: QROWS_DIR=... bash tools/scratch_query/drive_wait.sh RUN TARGET [IDLE=35]
cd "$(dirname "$0")/../.." || exit 1
RUN=$1; T=$2; IDLE=${3:-35}
over() { # prints the limits crossed right now
	awk '/MemAvailable/{a=$2/1024}/SwapTotal/{t=$2}/SwapFree/{f=$2}END{s=(t-f)/1024; if(a<1000)printf "mem %d MB ",a; if(s>11000)printf "swap %d MB ",s}' /proc/meminfo
	awk '{if($1>20)printf "load %s ",$1}' /proc/loadavg
	[ "$(df -BG --output=avail / | tail -1 | tr -dc 0-9)" -lt 7 ] && printf 'disk low '
}
hot=""
while true; do
	S=$(python3 tools/scratch_query/qrun.py drive status "$RUN" 2>&1)
	n=$(grep -cE '^ +[0-9]+ (done|failed|incomplete|stopped)' <<<"$S")
	f=$(ls -t perf/runs/"$RUN"/s*/srv/logs/latest.log perf/runs/"$RUN"/s*_res/rows/*.log 2>/dev/null | head -1)
	age=$(( ( $(date +%s) - $(stat -c %Y "$f" 2>/dev/null || date +%s) ) / 60 ))
	why=""
	[ "$n" -ge "$T" ] && why="target reached"
	head -1 <<<"$S" | grep -q 'driver alive' || why="driver gone"
	[ "$age" -ge "$IDLE" ] && why="idle ${age} min"
	[ -n "$hot" ] && why="RESOURCES $hot"
	if [ -n "$why" ]; then
		echo "EVENT $(date '+%F %H:%M') $RUN $why: $n finished, $(grep -cE '^ +[0-9]+ failed|incomplete' <<<"$S") failed or incomplete, disk $(df -BG --output=avail / | tail -1 | tr -d ' ')"
		head -1 <<<"$S"; grep -E '^ +[0-9]+ (running|failed|incomplete)' <<<"$S" | cut -c1-110
		exit 0
	fi
	python3 tools/scratch_query/qtrim.py "$RUN" --apply >/dev/null 2>&1
	for _ in 1 2 3 4 5 6 7 8 9 10; do
		sleep 30
		hot=$(over)
		if [ -n "$hot" ]; then sleep 30; hot=$(over); [ -n "$hot" ] && break; fi
	done
done
