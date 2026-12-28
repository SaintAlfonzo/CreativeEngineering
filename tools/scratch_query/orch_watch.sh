#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Orchestrator watch for an unattended scratch run: prints one line when a resource or hang condition starts or clears.
#   orch_watch.sh [INTERVAL_SECS]
# Conditions: MemAvailable < 1.5 GB, swap used > 4 GB while MemAvailable < 3 GB, 1-min load > 2x CPUs, free disk on / < 12 GB,
# more than 2 game JVMs (game_jvms.sh), a game JVM up with no write to any perf/runs/*/*_res/rows/*.log or
# perf/runs/*/*/srv/logs/latest.log (or a scratchpad srv log) for 30 minutes. Edge-triggered: silent while nothing changes.
INST="$(cd "$(dirname "$0")/../.." && pwd)"
IV="${1:-60}"
declare -A prev=([mem]=ok [swap]=ok [load]=ok [disk]=ok [jvms]=ok [quiet]=ok)
emit() { # key state msg
	if [ "${prev[$1]}" != "$2" ]; then prev[$1]="$2"; echo "$(date '+%Y-%m-%d %H:%M') $1=$2 $3"; fi
}
while true; do
	mem=$(awk '/MemAvailable/{print int($2/1024)}' /proc/meminfo)
	swap=$(awk '/SwapTotal/{t=$2}/SwapFree/{f=$2}END{print int((t-f)/1024)}' /proc/meminfo)
	load=$(cut -d' ' -f1 /proc/loadavg); cpus=$(nproc)
	disk=$(df -BG --output=avail / | tail -1 | tr -dc 0-9)
	jvms=$(bash "$INST/tools/scratch_query/game_jvms.sh" 2>/dev/null | grep -c .)
	[ "$mem" -lt 1536 ] && emit mem LOW "avail ${mem}MB" || emit mem ok "avail ${mem}MB"
	[ "$swap" -gt 4096 ] && [ "$mem" -lt 3072 ] && emit swap HIGH "used ${swap}MB" || emit swap ok "used ${swap}MB"
	awk "BEGIN{exit !($load > 2*$cpus)}" && emit load HIGH "$load on $cpus cpus" || emit load ok "$load"
	[ "$disk" -lt 12 ] && emit disk LOW "${disk}G free" || emit disk ok "${disk}G free"
	[ "$jvms" -gt 2 ] && emit jvms MANY "$jvms game JVMs" || emit jvms ok "$jvms"
	if [ "$jvms" -gt 0 ]; then
		newest=$(find "$INST/perf/runs" /tmp/claude-1000 -maxdepth 9 \( -path '*_res/rows/*.log' -o -path '*/srv/logs/latest.log' \) -mmin -30 2>/dev/null | head -1)
		[ -z "$newest" ] && emit quiet STALL "game JVM up, no row or server log write in 30 min" || emit quiet ok ""
	else
		emit quiet ok ""
	fi
	sleep "$IV"
done
