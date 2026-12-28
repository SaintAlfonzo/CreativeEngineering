#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# r1224: the rows that need an own server and a client together (qrun.py pair), one server folder per line below.
#   pairs.sh [nopwg] [full] [tpf]     (no argument: nopwg full)
# nopwg: CQ-PWG-69, the server without Power Grid, the client with it
# full:  CQ-FX-28, CQ-ATC-05 on the full pack, one launch (the sections joined into one batch file)
# JARS=installed: both games run mods/ as it is, not the r1224 test builds
# tpf:   CQ-TPF-34 alone, superflat, smaller heaps, its probe in before the boot (15 GB of RAM do not hold both games longer)
cd "$(dirname "$0")/../../../.." || exit 1
INST=$PWD; R=$INST/perf/runs/r1224c/pairs; G=$HOME/.cache/ce_capture/game; B=tools/scratch_query/batches/r1224/client; mkdir -p "$R"
export CE_PAIR_XMX=${CE_PAIR_XMX:-5G} NOSWAP=1
J=(); for j in "$INST"/perf/runs/r1224/jars/*.jar; do J+=(--jar "$j"); done
OVERRIDEJARS=$(ls "$INST"/perf/runs/r1224/jars/*.jar | tr '\n' ' ')
python3 - "$B" "$R/pair_full.qb" <<'P'
import re, sys
out = ['# r1224 pairs.sh: joined from ui_pair.qb section 2, trims_pair.qb\n']
n = 0
for name, want in (('ui_pair', '2'), ('trims_pair', '1')):
	for part in re.split(r'(?m)^(?=@@section )', open('%s/%s.qb' % (sys.argv[1], name)).read())[1:]:
		if part.split()[1] == want:
			n += 1
			out.append(re.sub(r'^@@section \S+', '@@section %d' % n, part))
assert n == 2, n
open(sys.argv[2], 'w').write('\n'.join(out))
P
[ "$JARS" = installed ] && { J=(); OVERRIDEJARS=; }
settle() { for i in $(seq 90); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && return 0; sleep 5; done; echo "JVM still up"; return 1; }
steps=("$@"); [ ${#steps[@]} -eq 0 ] && steps=(nopwg full)
for s in "${steps[@]}"; do
	settle || exit 1
	echo "$(date +%H:%M) $s prep"
	drop=; over=$OVERRIDEJARS
	[ "$s" = nopwg ] && { drop='backportedPowerGrid-*.jar'; over=$(tr ' ' '\n' <<< "$OVERRIDEJARS" | grep -v backportedPowerGrid | tr '\n' ' '); }
	group=B; [ "$s" = tpf ] && group=A
	DROPJARS="$drop" OVERRIDEJARS="$over" bash tools/scratch_query/prep_srv.sh "$R/$s" "r1224p_$s" "$group" > "$R/$s.prep.log" 2>&1 || { echo "prep failed"; tail -3 "$R/$s.prep.log"; continue; }
	batch=$R/pair_full.qb; rows=()
	if [ "$s" = nopwg ]; then ls "$R/$s"/srv/mods | grep -i powergrid; batch=$B/ui_pair.qb; rows=(--rows CQ-PWG-69); fi
	if [ "$s" = tpf ]; then
		batch=$B/rest_world.qb; rows=(--rows CQ-TPF-34); export CE_PAIR_XMX=4500M
		echo "-Xmx3500M" > "$R/$s/srv/user_jvm_args.txt"
		cp tools/scratch_query/tpf_probe.js "$R/$s/srv/kubejs/server_scripts/zz_tpf_probe.js"
	fi
	echo "$(date +%H:%M) $s pair"
	python3 tools/scratch_query/qrun.py pair "$R/$s" "$G" "$batch" "$R/${s}_res" --drop "DistantHorizons*" "${J[@]}" "${rows[@]}" > "$R/$s.out" 2>&1 < /dev/null
	echo "$(date +%H:%M) $s rc=$?"
	grep -E '^\S+ \.\.\. ' "$R/$s.out" | cut -c1-260
done
echo "$(date +%H:%M) pairs done"
