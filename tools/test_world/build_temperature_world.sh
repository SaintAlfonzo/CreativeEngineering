#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Builds the saved temperature test world (temperature #162): a superflat with the plots of gen_temperature_plots.py,
# packed as tools/test_world/temperature_test_world.zip. Unpack it into saves/ to play it.
# The plots stand 3 blocks above the grass: the heated floors reach 5 blocks down and must stay inside the world.
# Usage: bash tools/test_world/build_temperature_world.sh WORKDIR   (an empty folder for the throwaway server; no game may run)
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"; cd "$ROOT"
OUT="${1:?work folder}"; NAME=temperature_test; ZIP="$ROOT/tools/test_world/temperature_test_world.zip"
python3 tools/test_world/gen_temperature_plots.py
bash tools/scratch_query/prep_srv.sh "$OUT" "$NAME" A > "$OUT.prep.log" 2>&1 || { tail -5 "$OUT.prep.log"; exit 1; }
S=tools/creative_labels_test/scratch_server.sh
bash $S boot "$OUT"
LOG="$OUT/srv/logs/latest.log"
for _ in $(seq 150); do grep -q "Done (" "$LOG" 2>/dev/null && break; sleep 4; done
grep -q "Done (" "$LOG" || { echo "no boot"; bash $S stop "$OUT"; exit 1; }
for c in "difficulty peaceful" "gamerule doMobSpawning false" "gamerule doDaylightCycle false" "gamerule doWeatherCycle false" \
	"gamerule commandBlockOutput false" "season set MID_WINTER" "time set noon" "weather clear" "setworldspawn 4 -57 4" \
	"forceload add 0 0 127 63" "cdevplots temperature 0 -58 0"; do bash $S cmd "$OUT" "$c"; sleep 2; done
for _ in $(seq 60); do grep -q "\[cdevplots\] temperature commands=" "$LOG" && break; sleep 2; done
grep "\[cdevplots\]" "$LOG" | tail -7
bash $S cmd "$OUT" "forceload remove all"; bash $S cmd "$OUT" "save-all flush"; sleep 5
bash $S stop "$OUT"
rm -f "$ZIP"
python3 - "$OUT/srv" "$NAME" "$ZIP" <<'P'
import os, sys, zipfile
srv, name, out = sys.argv[1:]
root = os.path.join(srv, name)
# region files that hold the plots, the level and the pack's saved data; nothing of players, logs or other dimensions
keep = {"region/r.0.0.mca", "region/r.0.-1.mca", "region/r.-1.0.mca", "region/r.-1.-1.mca", "entities/r.0.0.mca", "level.dat"}
data = os.path.join(root, "data")
keep |= {"data/" + f for f in (os.listdir(data) if os.path.isdir(data) else []) if f.startswith(("seasons", "creative"))}
with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
    for rel in sorted(keep):
        p = os.path.join(root, rel)
        if os.path.exists(p):
            z.write(p, f"{name}/{rel}")
print(out, os.path.getsize(out) // 1024, "KB")
P
