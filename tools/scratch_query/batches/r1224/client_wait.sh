#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Waits until client_chunks.py has started launch N (or the list is done, or its unit ended), at most MIN minutes.
#   client_wait.sh RESDIR UNIT N [MIN]
end=$((SECONDS + ${4:-240} * 60))
while [ $SECONDS -lt $end ]; do
	grep -qE "launch $3 serving|all done|too many failed" "$1/chunks.log" && break
	systemctl --user is-active -q "$2" || { echo "unit $2 ended"; break; }
	sleep 10
done
grep -E '^2026.*(launch|gone|failed|done)' "$1/chunks.log" | tail -8
