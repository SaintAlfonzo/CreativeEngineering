#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# r1223 second client step (scratch_run_2026-12-23.md): CQ-TER-06 as a pair, with the geode fix's Creative Worldgen jar.
#   client_r1223b.sh SCRATCH_DIR      -> perf/runs/r1223c/pair/ter/
cd "$(dirname "$0")/../../../.." || exit 1
S="$1"; [ -n "$S" ] || { echo "usage: client_r1223b.sh SCRATCH_DIR"; exit 2; }
R=perf/runs/r1223c; G=$HOME/.cache/ce_capture/game; INST=$PWD
cp -p development/creativeWorldgen/build/libs/creativeworldgen-1.0.0.jar "$R/jars/" || exit 1
J=(); OV=""
for j in "$R"/jars/*.jar; do J+=(--jar "$j"); OV="$OV $j"; done
[ -z "$(bash tools/scratch_query/game_jvms.sh)" ] || { echo "a game JVM is up"; exit 1; }
OUT="$S/r1223c_ter"; rm -rf "$OUT"
OVERRIDEJARS="${OV# }" bash tools/scratch_query/prep_srv.sh "$OUT" r1223c_ter B > "$R/pair_ter_prep.out" 2>&1 || { echo "prep failed"; exit 1; }
(cd "$OUT/srv" && python3 "$INST/tools/scratch_query/qrun.py" toml config/creativeworldgen-common.toml worldgen.ocean_geodes stayShare 1.0)
echo "$(date +%H:%M) pair ter start"
CE_PAIR_XMX=5G python3 tools/scratch_query/qrun.py pair "$OUT" "$G" tools/scratch_query/batches/r1223/geode_cliff.qb "$R/pair/ter" \
	--rows CQ-TER-06 "${J[@]}" --drop "DistantHorizons*" > "$R/pair_ter.out" 2>&1
echo "$(date +%H:%M) pair ter rc=$?"
grep -E '^\S+ \.\.\. ' "$R/pair_ter.out" | cut -c1-200
rm -rf "$OUT/srv/r1223c_ter" "$OUT/srv/libraries"
