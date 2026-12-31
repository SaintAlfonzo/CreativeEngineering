#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# The two client launches of run r1231 that share no list (scratch_run_2026-12-31.md section 2). One at a time, no other game up.
#   client_own.sh fog GAME RES [--rows IDS]   k_fog.qb: Distant Horizons kept, render distance 12, /zct probe
#   client_own.sh fbb RES         f_frostbitten.qb: Forge, Frostbitten Backport and the capture driver only, in a game folder of its own. The
#                                 launcher's 26.4 client jar becomes `localJar`; its assets/objects is linked into the game folder for the
#                                 sounds, so nothing is downloaded. The link and the jar copy are removed at the end.
set -uo pipefail
INST="$(cd "$(dirname "$0")/../../../.." && pwd)"; cd "$INST" || exit 1
B=tools/scratch_query/batches/r1231; Q="python3 tools/scratch_query/qrun.py"; C="python3 tools/client_capture/run_captures.py"
[ -z "$(bash tools/scratch_query/game_jvms.sh)" ] || { echo "a game JVM is up"; exit 1; }
case ${1:-} in
fog) G=${2:?GAME}; RES=${3:?RES}; shift 3; mkdir -p "$RES"
  if $C serve --game "$G" --dh --xmx 6G --option renderDistance=12 \
    --file "$PWD/feature_writeup/todo/build_1_4_0/tests_draft/tweaks_probe.js=kubejs/server_scripts/zz_tweaks_probe.js" > "$RES/serve_fog.out" 2>&1
  then $Q client "$G" "$B/k_fog.qb" "$RES" "$@" > "$RES/k_fog.out" 2>&1; else echo "serve failed"; tail -3 "$RES/serve_fog.out"; fi
  $C stop --game "$G" > /dev/null 2>&1; grep -E ' \.\.\. |^totals' "$RES/k_fog.out" | cut -c1-260 ;;
fbb) RES=${2:?RES}; mkdir -p "$RES"; G=$HOME/.cache/ce_capture/fbb_game; L="$(cd ../.. && pwd)"
  J="$(ls "$L"/libraries/net/minecraft/client/26.4*/client-26.4*.jar 2>/dev/null | tail -1)"
  DRV="$(ls -t development/creativeDevtools/members/capture/build/libs/cdevcapture-*.jar 2>/dev/null | head -1)"
  [ -n "$J" ] && [ -d "$L/assets/objects" ] && [ -n "$DRV" ] || { echo "missing: 26.4 client jar, assets/objects or the capture driver jar"; exit 1; }
  mapfile -t MJ < <(cd mods && ls -- *.jar | grep -vE '^frostbittenbackport-' | sed 's/[][*?]/?/g')
  D=(); for j in "${MJ[@]}"; do D+=(--drop "$j"); done
  mkdir -p "$G/assets"; rm -rf "$G/frostbittenbackport_assets"
  [ -e "$G/assets/objects" ] || ln -s "$L/assets/objects" "$G/assets/objects"
  if $C serve --game "$G" --bare --jar "$DRV" "${D[@]}" --file "$J=fbb_localjar/client-26.4.jar" \
    --config 'config/frostbittenbackport-client.toml:assets:localJar="fbb_localjar/client-26.4.jar"' > "$RES/serve_fbb.out" 2>&1
  then $Q client "$G" "$B/f_frostbitten.qb" "$RES" > "$RES/f_frostbitten.out" 2>&1; else echo "serve failed"; tail -3 "$RES/serve_fbb.out"; fi
  $C stop --game "$G" > /dev/null 2>&1
  [ -L "$G/assets/objects" ] && rm "$G/assets/objects"; rm -f "$G/fbb_localjar/client-26.4.jar"
  grep -E ' \.\.\. |^totals' "$RES/f_frostbitten.out" | cut -c1-260 ;;
*) sed -n '4,9p' "$0"; exit 2 ;;
esac
