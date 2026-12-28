#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# r1228 client block: client_run.sh SERVER_RUN [ID ID...].   Needs the world of that finished drive (its timer started with --no-trim).
# DRY=1 prints the jars and options and starts nothing.
# One client launch on a copy of the world; run it in `systemd-run --user --scope`, with testing/RUNNER.md claimed.
cd "$(dirname "$0")/../../../.." || exit 1
S=${1:?server run id, e.g. r1228f}; B=tools/scratch_query/batches/r1228/frames_client.qb; R=$PWD/perf/runs/${S}_client
W=$PWD/perf/runs/$S/s00/srv/${S}_s00
[ -f "$W/level.dat" ] || { echo "no world at perf/runs/$S/s00/srv/${S}_s00: was the drive finished and not trimmed?"; exit 1; }
# The built jars instead of the ones in mods/, and the options without the removed pack "Copycat Framed Block" (CF57)
J=()
for j in creativeFrames/build/libs/creativeFrames-0.1.0 creativeCommon/build/libs/creativecommon-1.3.0 creativeCompat/build/libs/creativecompat-1.1.0 \
	creativeAtmosphere/build/libs/creativeatmosphere-1.0.0 creativeDelight/build/libs/creativedelight-1.1.0; do
	[ -f "development/$j.jar" ] || { echo "not built: development/$j.jar"; exit 1; }
	J+=(--jar "$PWD/development/$j.jar")
done
O=()
for k in resourcePacks incompatibleResourcePacks; do
	O+=(--option "$k=$(sed -nE "s/^$k://p" options.txt | sed -E 's/"file\/Copycat Framed Block\.zip",?//; s/,\]$/]/')")
done
[ -z "$DRY" ] || { printf '%s\n' "${J[@]}" "${O[@]}"; exit 0; }
for i in $(seq 60); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && break; sleep 5; done
[ -z "$(bash tools/scratch_query/game_jvms.sh)" ] || { echo "a game JVM is up, nothing started"; exit 1; }
mkdir -p "$R/rows"
shift
if [ -n "$1" ]; then printf "$B %s\n" ${*//,/ } > "$R/rows.txt"; else sed -nE "s|^## (\S+) .*|$B \1|p" "$B" > "$R/rows.txt"; fi
python3 tools/scratch_query/client_chunks.py "$R/rows.txt" "$R/rows" --chunk 8 -- --world "frames_$S" --world-src "$W" --xmx 6G --drop "DistantHorizons*" "${J[@]}" "${O[@]}"
