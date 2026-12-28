#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# r1224: who keeps chunks after a pregen (STRS-01, STRS-04). Runs in OUT/srv of the scratch server.
#   leak_pid.sh start            JFR "leak" with old object samples and their GC root paths
#   leak_pid.sh count LABEL      forced full GC, live heap, and the live chunk objects by class
#   leak_pid.sh stop OUTDIR      JFR stopped (the dump walks the GC roots), samples printed to OUTDIR/leak_oldobj.txt
# The pid comes from the working directory only (command lines hold the token).
set -u
DIR=$(readlink -f "$PWD")
PID=
for p in $(pgrep -x java); do
	[ "$(readlink -f /proc/$p/cwd 2>/dev/null)" = "$DIR" ] && PID=$p && break
done
[ -n "$PID" ] || { echo "no java process in the working directory"; exit 1; }
case "$1" in
	start) jcmd "$PID" JFR.start name=leak settings=profile path-to-gc-roots=true maxsize=600M | tail -2 ;;
	count)
		jcmd "$PID" GC.run >/dev/null
		used=$(jcmd "$PID" GC.heap_info | sed -nE 's/.*garbage-first heap +total [0-9]+K, used ([0-9]+)K.*/\1/p' | head -1)
		echo "LEAK $2 live $((used / 1024)) MB"
		jcmd "$PID" GC.class_histogram | grep -E 'chunk\.(LevelChunk|ProtoChunk|ImposterProtoChunk|PalettedContainer|LevelChunkSection)\b|ChunkHolder |ChunkWrapper|LongArrayList|FullDataSource' ;;
	stop)
		mkdir -p "$2"
		jcmd "$PID" JFR.stop name=leak filename="$2/leak.jfr" | tail -1
		jfr print --events jdk.OldObjectSample --stack-depth 16 "$2/leak.jfr" > "$2/leak_oldobj.txt"
		grep -c 'OldObjectSample {' "$2/leak_oldobj.txt" ;;
esac
