#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# The End boots of run r1231 (scratch_run_2026-12-31.md section 2; creative-compat-publish #69), one after the other, no other game up.
#   end.sh small OUT GAME RES   new server with Distant Horizons, e_end.qb section 1 (Chunky 512, dh pregen 32), then e_pair.qb sections 1 and 2
#   end.sh pairs OUT GAME RES   same OUT, only the two pairs of small again
#   end.sh full OUT GAME RES    same OUT, last of the run: e_end.qb section 2 (Chunky 1600, dh pregen 100), then e_pair.qb section 3. Refuses
#                               under 9 GB free; the row itself stops both jobs under 8 GB
# No flight recording (CE_PERF=0, CE_NO_JFR=1): it takes up to 1 GB. The client's store of server terrain in GAME is emptied before each pair.
set -uo pipefail
INST="$(cd "$(dirname "$0")/../../../.." && pwd)"; cd "$INST" || exit 1
B=tools/scratch_query/batches/r1231; Q="python3 tools/scratch_query/qrun.py"; export CE_PERF=0 CE_NO_JFR=1 CE_PAIR_XMX=${CE_PAIR_XMX:-4500M} MALLOC_ARENA_MAX=2
c=${1:-}; [ $# -eq 4 ] || { sed -n '4,9p' "$0"; exit 2; }
OUT=$2; GAME=$3; RES=$4; T=$OUT/srv/config/creativecompat-common.toml; mkdir -p "$RES"
free() { local f; f=$(df --output=avail -BG / | tail -1 | tr -dc 0-9); echo "free: $f GB"; [ "$f" -ge "$1" ]; }
heap() { sed -i "s/^-Xmx[0-9]*[GM]/-Xmx$1/" "$OUT/srv/user_jvm_args.txt"; }  # 6 GB beside a 5 GB client is too much for 14 GB
server() {  # SECTION: boot, run e_end.qb, stop
  heap 6G
  bash $B/boot.sh up "$OUT" && bash $B/boot.sh run "$OUT" "$RES/s$1" e_end --section "$1" && LOOPS=6000 bash $B/boot.sh wait "$RES/s$1" e_end; bash $B/boot.sh down "$OUT"
}
pair() {  # SECTION SENDSTORED [client option ...]
  local s=$1 send=$2; shift 2; heap 2600M
  $Q toml "$T" distant_horizons serverGeneration false; $Q toml "$T" distant_horizons sendStoredTerrain "$send"
  local d="${GAME:?}/Distant_Horizons_server_data"; [ -e "$d.before_r1231" ] || [ ! -e "$d" ] || mv "$d" "$d.before_r1231"; rm -rf "$d"
  $Q pair "$OUT" "$GAME" $B/e_pair.qb "$RES/p$s" --section "$s" --dh --option renderDistance=8 --option mipmapLevels=0 \
    --config 'config/DistantHorizons.toml:common.logging:logConnectionConfigChangesToFile="INFO"' "$@" > "$RES/p$s.out" 2>&1
  grep -E ' \.\.\. |^totals|^server:|^client:|stopped|ABORT' "$RES/p$s.out" | cut -c1-260
}
case $c in
small) free 9 || exit 1
  bash $B/boot.sh prep "$OUT" r1231e e_end:1 && server 1
  ;&
pairs) free 9 || exit 1
  [ -s "$OUT/srv/r1231_end.json" ] || { echo "no numbers of the pregeneration: no pair"; exit 1; }
  pair 1 '[]' --config config/creativecompat-common.toml:fog:endFarTerrain=24
  pair 2 '["minecraft:the_end=24"]' --config config/creativecompat-common.toml:fog:endFarTerrain=24 ;;
full) free 9 || { echo "under 9 GB free: not started"; exit 1; }
  [ -s "$OUT/srv/r1231_end.json" ] || { echo "run small first"; exit 1; }
  $Q toml "$T" distant_horizons serverGeneration false; server 2
  free 8 || exit 1
  pair 3 '["minecraft:the_end=96"]' ;;
*) sed -n '4,9p' "$0"; exit 2 ;;
esac
cp "$OUT/srv/r1231_end.json" "$RES/"
