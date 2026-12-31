#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# One line per resource problem of an unattended run (for a Monitor): disk under 8 GB, available memory under 1.5 GB at
# two reads 30 s apart, swap up 1.5 GB since the start or the last report, load over 14 for 5 minutes, a scratch game
# whose own log and row logs (perf/runs, perf/suite) are silent for 10 minutes. Repeats a standing problem every 10 minutes.
cd "$(dirname "$0")/../.." || exit 1
swap0=$(awk '/SwapTotal/{t=$2}/SwapFree/{f=$2}END{print t-f}' /proc/meminfo)
declare -A last
say() { local now; now=$(date +%s); [ $((now - ${last[$1]:-0})) -ge 600 ] && { last[$1]=$now; echo "RESOURCE $(date '+%H:%M') $2"; }; }
lowmem=0; hot=0
while true; do
  free=$(df -B1M --output=avail / | tail -1)
  [ "$free" -lt 7630 ] && say disk "disk: ${free} MiB free on / (need 7630)"
  avail=$(awk '/MemAvailable/{print int($2/1024)}' /proc/meminfo)
  if [ "$avail" -lt 1536 ]; then lowmem=$((lowmem + 1)); else lowmem=0; fi
  [ "$lowmem" -ge 2 ] && say mem "memory: ${avail} MiB available"
  swap=$(awk '/SwapTotal/{t=$2}/SwapFree/{f=$2}END{print t-f}' /proc/meminfo)
  [ $((swap - swap0)) -gt 1572864 ] && { say swap "swap: up $(((swap - swap0) / 1024)) MiB to $((swap / 1024)) MiB"; swap0=$swap; }
  load=$(cut -d. -f1 /proc/loadavg)
  if [ "$load" -ge 14 ]; then hot=$((hot + 1)); else hot=0; fi
  [ "$hot" -ge 10 ] && say load "load: $(cut -d' ' -f1-3 /proc/loadavg)"
  for p in $(bash tools/scratch_query/game_jvms.sh 2>/dev/null | awk '{print $1}'); do  # each game's own log and the rows'
    new=$(find "/proc/$p/cwd/logs/latest.log" perf/runs perf/suite -maxdepth 6 \( -name latest.log -o -path '*_res/rows/*' \) -mmin -10 2>/dev/null | head -1)
    [ -z "$new" ] && [ "$(ps -o etimes= -p "$p" 2>/dev/null || echo 0)" -gt 600 ] && say hang "hang: game $p is up and no log was written for 10 minutes"
  done
  sleep 30
done
