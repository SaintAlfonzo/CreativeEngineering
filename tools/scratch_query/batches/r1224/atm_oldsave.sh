#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# r1224: SQ-ATM-01, the old save of the Creative Atmosphere merge, two boots on one server folder.
#   atm_oldsave.sh [OLDJARS]     OLDJARS: a folder with the jars from before the merge (default perf/runs/r1212w5/jars)
# Boot 1: the pack with the old own jars, batches/r1216e/atm_old.qb. Then the frozen r1224 jars and the installed own jars
# replace them. Boot 2: atm_new.qb. Results: perf/runs/r1224atm/{old,new}_res
cd "$(dirname "$0")/../../../.." || exit 1
INST=$PWD; OLD=${1:-$INST/perf/runs/r1212w5/jars}; R=$INST/perf/runs/r1224atm; OUT=$R/srvdir; Q=tools/scratch_query; mkdir -p "$R"
S=tools/creative_labels_test/scratch_server.sh
settle() { for i in $(seq 90); do [ -z "$(bash $Q/game_jvms.sh)" ] && return 0; sleep 5; done; echo "JVM still up"; return 1; }
ready() { # wait for the boot
	for i in $(seq 120); do
		grep -q 'Done (' "$OUT/srv/logs/latest.log" 2>/dev/null && { echo "$(date +%H:%M) $1 ready"; return 0; }
		ls "$OUT"/srv/crash-reports/*.txt >/dev/null 2>&1 && { echo "$1 crashed"; return 1; }
		sleep 5
	done
	echo "$1 not ready in 600 s"; return 1
}
OWN=$(cd "$OLD" && ls creative*.jar frostbitten*.jar solRaspberryPie*.jar)
settle || exit 1
rm -rf "$OUT/srv/world" "$OUT/srv/r1224atm"  # the world of an earlier try
NOSWAP=1 DROPJARS="creativeatmosphere-*.jar creativePaths-*.jar" OVERRIDEJARS="$(for j in $OWN; do echo "$OLD/$j"; done | tr '\n' ' ')" \
	bash $Q/prep_srv.sh "$OUT" r1224atm A > "$R/prep.log" 2>&1 || { echo "prep failed"; tail -4 "$R/prep.log"; exit 1; }
rm -f "$OUT/srv/config/creativeatmosphere-common.toml"
# the old jars read their donor jars from <name>_upstream/, now all in upstream/: link what a crash report names
donors() {
	ls "$OUT"/srv/crash-reports/*.txt > /dev/null 2>&1 || return 0
	grep -h 'missing: ' "$OUT"/srv/crash-reports/*.txt | sed 's/.*missing: //' | sort -u | while read -r m; do
		src=$INST/upstream/$(basename "$m"); mkdir -p "$(dirname "$m")"
		[ -f "$src" ] && ln -sf "$src" "$m" || echo "no donor $(basename "$m")"
	done
	mkdir -p "$R/old_crash"; mv "$OUT"/srv/crash-reports/*.txt "$R/old_crash/"
}
donors; rm -f "$OUT/srv/logs/latest.log"
bash $S boot "$OUT"
if ! ready old; then
	bash $S stop "$OUT"; settle || exit 1
	donors; rm -f "$OUT/srv/logs/latest.log"
	bash $S boot "$OUT"; ready old || { bash $S stop "$OUT"; exit 1; }
fi
python3 $Q/qrun.py run "$OUT" $Q/batches/r1216e/atm_old.qb "$R/old_res" > "$R/old.out" 2>&1 < /dev/null; tail -3 "$R/old.out"
bash $S stop "$OUT"; settle || exit 1
cp "$OUT/srv/logs/latest.log" "$R/old_boot.log"; rm -f "$OUT/srv/logs/latest.log"
cd "$OUT/srv/mods" || exit 1
for j in $OWN; do rm -f "./$j"; [ -f "$INST/mods/$j" ] && cp -p "$INST/mods/$j" .; done
cp -p "$INST"/mods/creativeatmosphere-*.jar "$INST"/mods/creativePaths-*.jar .
for j in "$INST"/perf/runs/r1224/jars/*.jar; do rm -f "./$(basename "$j")"; cp -p "$j" .; done
ls | grep -E '^creative|^frost|^solR' | tr '\n' ' '; echo
cd "$INST" || exit 1
python3 $Q/qpin.py pin "$OUT" | tail -2
bash $S boot "$OUT"; ready new || { bash $S stop "$OUT"; exit 1; }
python3 $Q/qrun.py run "$OUT" $Q/batches/r1216e/atm_new.qb "$R/new_res" > "$R/new.out" 2>&1 < /dev/null; tail -3 "$R/new.out"
bash $S stop "$OUT"
echo "$(date +%H:%M) atm_oldsave done"
