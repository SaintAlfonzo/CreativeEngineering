#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Pre-boot step of the before/after wood world (d_wood_before.qb, d_wood_after.qb; README_step3.md). Runs from an `@@prep run`
# line: cwd OUT/srv, $INST and $SRV set. Changes only the throwaway server folder; the live tree is only read.
#   wood_prep.sh before   the own jars of jar_archive/pre_3c/ and the scripts and configs of commit 0cdd02ed5
#   wood_prep.sh after    the world the before boot saved, put in the place of the empty one
set -euo pipefail
: "${INST:?}"
cd "${SRV:?}"
grep -q '^level-name=' server.properties || { echo "wood_prep: $PWD is not a scratch server" >&2; exit 1; }
[ "$(pwd -P)" != "$(cd "$INST" && pwd -P)" ] || { echo "wood_prep: refusing to run in the instance" >&2; exit 1; }
COMMIT=0cdd02ed5
SAVED="$INST/perf/runs/wood140/before_world"
LEVEL=$(sed -n 's/^level-name=//p' server.properties)

case "${1:?before or after}" in
before)
  listed=$(git -C "$INST" show "$COMMIT:mod_sides.md")
  for j in "$INST"/jar_archive/pre_3c/*.jar; do
    n=$(basename "$j"); stem=$(echo "$n" | sed -E 's/-[0-9].*$//')
    # rm first: srv/mods files can be hard links to the pack's own jars, so a cp onto the name would write through
    rm -f mods/"$stem"-[0-9]*.jar
    cp -p "$j" mods/
  done
  # jars added to the pack after that commit
  for j in mods/*.jar; do
    n=$(basename "$j"); stem=$(echo "$n" | sed -E 's/-[0-9].*$//')
    case "$n" in cdevperfbot-*) continue ;; esac
    [ -f "$INST/jar_archive/pre_3c/$n" ] || grep -qF -- "$stem" <<< "$listed" || { rm -f "$j"; echo "dropped, newer than $COMMIT: $n"; }
  done
  keep=$(mktemp -d)
  cp kubejs/server_scripts/zz_*.js "$keep"/ 2>/dev/null || true
  cp -r kubejs/data/zq "$keep"/ 2>/dev/null || true
  rm -rf config defaultconfigs kubejs
  git -C "$INST" archive "$COMMIT" config defaultconfigs kubejs | tar -x
  cp "$keep"/zz_*.js kubejs/server_scripts/ 2>/dev/null || true
  [ -d "$keep/zq" ] && cp -r "$keep/zq" kubejs/data/
  rm -rf "$keep" kubejs/data/creativedelight/worldgen   # dev-only source, as prep_srv.sh does
  echo "wood_prep: $(ls "$INST"/jar_archive/pre_3c/*.jar | wc -l) jars of pre_3c, scripts and configs of $COMMIT"
  ;;
after)
  [ -d "$SAVED/region" ] || { echo "wood_prep: no saved world, run d_wood_before.qb first" >&2; exit 1; }
  rm -rf "./${LEVEL:?}"
  cp -a "$SAVED" "./$LEVEL"
  rm -f "./$LEVEL/session.lock"
  echo "wood_prep: before world copied to $LEVEL ($(du -sm "./$LEVEL" | cut -f1) MB)"
  ;;
*) echo "wood_prep: before or after" >&2; exit 1 ;;
esac
