#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# Prints one line when a limit is crossed (again only after it went back to normal). For a Monitor during unattended runs.
#   limit_watch.sh [LOGFILE_LIST]   LOGFILE_LIST: a file naming the logs of the running game, one per line; empty or missing = no game
# Limits: free disk on / under 8 GB, memory available under 1.5 GB, swap free under 2 GB, 5-minute load above the core count, no write to
# any listed log for 10 minutes.
list="${1:-/dev/null}"; cores=$(nproc)
declare -A on
say() { # key crossed(0/1) text
	if [ "$2" = 1 ]; then [ -z "${on[$1]}" ] && { on[$1]=1; echo "LIMIT $1: $3"; }; else on[$1]=""; fi
}
while true; do
	disk=$(df -Pk / | awk 'NR==2{print int($4/1024)}')
	mem=$(awk '/MemAvailable/{print int($2/1024)}' /proc/meminfo); swap=$(awk '/SwapFree/{print int($2/1024)}' /proc/meminfo)
	load=$(awk '{print $2}' /proc/loadavg)
	say disk "$([ "$disk" -lt 8192 ] && echo 1 || echo 0)" "$disk MB free on /"
	say memory "$([ "$mem" -lt 1536 ] && echo 1 || echo 0)" "$mem MB available"
	say swap "$([ "$swap" -lt 2048 ] && echo 1 || echo 0)" "$swap MB swap free"
	say load "$(awk -v l="$load" -v c="$cores" 'BEGIN{print (l>c)?1:0}')" "5-minute load $load on $cores cores"
	newest=0; if [ -s "$list" ]; then while read -r f; do t=$(stat -c %Y "$f" 2>/dev/null || echo 0); [ "$t" -gt "$newest" ] && newest=$t; done < "$list"; fi
	age=$(( $(date +%s) - newest ))
	say log "$([ "$newest" -gt 0 ] && [ "$age" -gt 600 ] && echo 1 || echo 0)" "no game log output for $((age / 60)) minutes"
	sleep 20
done
