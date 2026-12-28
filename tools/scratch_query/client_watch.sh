#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Client-block watch for an unattended capture-client list (client_chunks.py, qrun.py pair), r1218 runner D.
#   client_watch.sh RUNPID RESDIR [GAME=~/.cache/ce_capture/game] [QUIET_SECS=300]
# Prints one line when a condition starts or clears (Monitor source), and DONE when RUNPID exits (then exits).
# Conditions (owner thresholds, r1218): MemAvailable < 1.5 GB, swap use > 50 %, 5-minute load > 12, free disk on / < 10 GB,
# HANG: the client JVM of GAME/cdev_channel/pid is alive and neither GAME/logs/latest.log nor any RESDIR/**/rows/*.log
# was written for QUIET_SECS (a fresh launch counts: GAME/cdev_channel/pid). No process command line is read (the client's args carry the access token).
INST="$(cd "$(dirname "$0")/../.." && pwd)"
RUNPID="$1"; RES="$2"; GAME="${3:-$HOME/.cache/ce_capture/game}"; QUIET="${4:-300}"
declare -A prev=([mem]=ok [swap]=ok [load]=ok [disk]=ok [hang]=ok)
emit() { if [ "${prev[$1]}" != "$2" ]; then prev[$1]="$2"; echo "$(date '+%Y-%m-%d %H:%M') $1=$2 $3"; fi; }
while kill -0 "$RUNPID" 2>/dev/null; do
	mem=$(awk '/MemAvailable/{print int($2/1024)}' /proc/meminfo)
	sw=$(awk '/SwapTotal/{t=$2}/SwapFree/{f=$2}END{print (t>0)?int(100*(t-f)/t):0}' /proc/meminfo)
	l5=$(cut -d' ' -f2 /proc/loadavg)
	d=$(df -BG --output=avail / | tail -1 | tr -dc 0-9)
	[ "$mem" -lt 1500 ] && emit mem LOW "${mem}MB available" || emit mem ok "${mem}MB"
	[ "$sw" -gt 50 ] && emit swap HIGH "${sw}%" || emit swap ok "${sw}%"
	awk -v l="$l5" 'BEGIN{exit !(l>12)}' && emit load HIGH "load5 $l5" || emit load ok "load5 $l5"
	[ "$d" -lt 10 ] && emit disk LOW "${d}G free" || emit disk ok "${d}G"
	cpid=$(cat "$GAME/cdev_channel/pid" 2>/dev/null)
	if [ -n "$cpid" ] && kill -0 "$cpid" 2>/dev/null; then
		now=$(date +%s)
		newest=$(find "$GAME/logs/latest.log" "$GAME/cdev_channel/pid" "$RES" -newermt "@$((now - QUIET))" \( -name latest.log -o -name pid -o -path '*/rows/*.log' \) 2>/dev/null | head -1)
		[ -z "$newest" ] && emit hang HANG "client pid $cpid: no log or row log write for ${QUIET}s" || emit hang ok ""
	else
		emit hang ok ""
	fi
	sleep 30
done
echo "$(date '+%Y-%m-%d %H:%M') DONE pid $RUNPID exited"
