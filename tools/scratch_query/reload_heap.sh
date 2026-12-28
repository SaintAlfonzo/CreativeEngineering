#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# reload_heap.sh start|gc LABEL|roots|dump FILE : what /reload keeps on the heap (performance-and-server #48). Run in the server's
# (or client's) game folder. start: a JFR recording of sampled old objects; gc: live heap after a full collection, one
# line; roots: dump the recording with paths to the GC roots and print the classes on them, most frequent first; dump: a
# whole heap dump (2 to 3 GB) for HeapPath.java, which names the holder of a class once the game is stopped.
set -euo pipefail
pid=""
for p in $(pgrep -x java); do [ "$(readlink "/proc/$p/cwd")" = "$PWD" ] && pid=$p; done
[ -n "$pid" ] || { echo "no game JVM in this folder"; exit 1; }
case "$1" in
start)
	cat > reload_heap.jfc <<-'X'
	<?xml version="1.0" encoding="UTF-8"?>
	<configuration version="2.0"><event name="jdk.OldObjectSample"><setting name="enabled">true</setting>
	<setting name="stackTrace">true</setting><setting name="cutoff">infinity</setting></event></configuration>
	X
	jcmd "$pid" JFR.start name=reloadheap settings="$PWD/reload_heap.jfc" | tail -1 ;;
gc)
	jcmd "$pid" GC.run > /dev/null
	jcmd "$pid" GC.class_histogram > "histo_$2.txt"
	awk -v l="$2" '/^Total/{t=$3} /NativeJavaMethod /{m=$2} /rhino.JavaMembers /{j=$2} /rhino.Context /{c=$2} /ReloadableServerResources /{r=$2}
		END{printf "[reload_heap] %s: %d MB live, NativeJavaMethod %d, JavaMembers %d, Context %d, ReloadableServerResources %d\n", l, t/1048576, m, j, c, r}' "histo_$2.txt" ;;
dump)
	jcmd "$pid" GC.heap_dump "$2" | tail -1; ls -la "$2" | awk '{print "[reload_heap] dump", $5}' ;;
roots)
	jcmd "$pid" JFR.dump name=reloadheap path-to-gc-roots=true filename="$PWD/reload_heap.jfr" | tail -1
	jcmd "$pid" JFR.stop name=reloadheap > /dev/null
	jfr print --events jdk.OldObjectSample --stack-depth 4 reload_heap.jfr > reload_heap.txt
	echo "[reload_heap] $(grep -c '^jdk.OldObjectSample' reload_heap.txt) samples, $(grep -c 'rhino' reload_heap.txt) lines with rhino" ;;
esac
