#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# r1219 runner F: pair memory guard (orchestrator rule 2026-12-19): memguard.sh CLIENT_PID; stops only that client when
# MemAvailable stays under 1024 MB for 300 s with swap climbing; one line per state change.
PID=$1; low=0; sw0=0
while kill -0 $PID 2>/dev/null; do
  m=$(awk '/MemAvailable/{print int($2/1024)}' /proc/meminfo)
  sw=$(awk '/SwapTotal/{t=$2}/SwapFree/{f=$2}END{print int((t-f)/1024)}' /proc/meminfo)
  if [ $m -lt 1024 ]; then
    [ $low -eq 0 ] && sw0=$sw && echo "$(date +%H:%M:%S) low start mem=${m}MB swap=${sw}MB"
    low=$((low+15))
    if [ $low -ge 300 ] && [ $sw -gt $sw0 ]; then echo "$(date +%H:%M:%S) KILL client $PID mem=${m}MB swap ${sw0}->${sw}MB"; kill -TERM $PID; sleep 20; kill -0 $PID 2>/dev/null && kill -9 $PID; exit 0; fi
  else
    [ $low -gt 0 ] && echo "$(date +%H:%M:%S) low cleared mem=${m}MB"; low=0
  fi
  sleep 15
done
echo "$(date +%H:%M:%S) client $PID exited"
