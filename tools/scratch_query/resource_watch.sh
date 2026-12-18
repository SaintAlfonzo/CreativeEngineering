#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Resource and runner watch for unattended scratch runs: prints one line only when the alert state changes
# (memory, swap, load, disk, RUNNER.md not updated while running). Meant as a Claude Monitor source.
# Usage: bash tools/scratch_query/resource_watch.sh [MEM_MB=1500] [SWAP_MB=9000] [LOAD=14] [DISK_GB=15] [STALE_MIN=40]
# LOADAVG=5 reads the 5-minute load average instead of the 1-minute one ("above N for 5 minutes").
cd "$(dirname "$0")/../.." || exit 1
MEM=${1:-1500}; SWAP=${2:-9000}; LOAD=${3:-14}; DISK=${4:-15}; STALE=${5:-40}
R=feature_writeup/testing/RUNNER.md
prev=""
while true; do
	a=$(awk '/MemAvailable/{print int($2/1024)}' /proc/meminfo)
	st=$(awk '/SwapTotal/{t=$2}/SwapFree/{f=$2}END{print int((t-f)/1024)}' /proc/meminfo)
	case "${LOADAVG:-1}" in 5) lf=2;; 15) lf=3;; *) lf=1;; esac
	l=$(cut -d' ' -f$lf /proc/loadavg)
	d=$(df -BG --output=avail / | tail -1 | tr -dc 0-9)
	s=""
	[ "$a" -lt "$MEM" ] && s="$s MEM_LOW(${a}MB avail)"
	[ "$st" -gt "$SWAP" ] && s="$s SWAP_HIGH(${st}MB)"
	awk -v l="$l" -v m="$LOAD" 'BEGIN{exit !(l>m)}' && s="$s LOAD_HIGH($l)"
	[ "$d" -lt "$DISK" ] && s="$s DISK_LOW(${d}G)"
	if grep -q "^State: running" "$R" 2>/dev/null; then
		u=$(sed -n 's/^Updated: //p' "$R" | head -1)
		age=$(( ( $(date +%s) - $(date -d "$u" +%s 2>/dev/null || date +%s) ) / 60 ))
		[ "$age" -gt "$STALE" ] && s="$s RUNNER_STALE(${age}min, $(sed -n 's/^Phase: //p' "$R" | cut -c1-80))"
	fi
	key=$(echo "$s" | sed -E 's/\([^)]*\)//g')   # alert kinds only, so a changing value does not re-alert
	if [ "$key" != "$prev" ]; then
		if [ -n "$s" ]; then
			echo "ALERT$s | jvms: $(bash tools/scratch_query/game_jvms.sh | tr '\n' ' ')"
		else
			echo "OK again: mem ${a}MB swap ${st}MB load $l disk ${d}G"
		fi
		prev="$key"
	fi
	sleep 30
done
