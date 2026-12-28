#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# r1226 client block: client_run.sh rows [LIST] | settings.   Run it in `systemd-run --user --scope`.
cd "$(dirname "$0")/../../../.." || exit 1
B=tools/scratch_query/batches/r1226; R=$PWD/perf/runs/r1226k; G=$HOME/.cache/ce_capture/game; mkdir -p "$R"
settle() { for i in $(seq 90); do [ -z "$(bash tools/scratch_query/game_jvms.sh)" ] && return 0; sleep 5; done; echo "JVM still up"; return 1; }
case $1 in
rows)
	mkdir -p "$R/$(basename "${2:-rows}" .txt)"; L=${2:-$R/rows.txt}; N=$(basename "$L" .txt)
	[ -n "$2" ] || for f in client client_older; do sed -nE "s|^## (\S+) .*|$B/$f.qb \1|p" "$B/$f.qb"; done > "$L"
	settle || exit 1
	python3 tools/scratch_query/client_chunks.py "$L" "$R/$N" --chunk 8 -- --xmx 6G --drop "DistantHorizons*" ;;
settings)
	export CE_PAIR_XMX=5G NOSWAP=1
	settle || exit 1
	rm -rf "$R/set"  # a fresh server world: no saved settings yet
	bash tools/scratch_query/prep_srv.sh "$R/set" r1226set A > "$R/set.prep.log" 2>&1 || { tail -3 "$R/set.prep.log"; exit 1; }
	for n in 1 2 3; do
		settle || exit 1
		# the launcher wipes config/ and options.txt before each start (a fresh install): start 1 gets the changed key,
		# start 3 keeps what start 2 left for it
		case $n in
			1) X=(--option key_key.jump=key.keyboard.j) ;;
			2) X=() ;;
			3) X=(--keep config/creativecommon/restore_pending --keep config/creativecommon/player_settings.csv) ;;
		esac
		python3 tools/scratch_query/qrun.py pair "$R/set" "$G" "$B/settings$n.qb" "$R/set${n}_res" --drop "DistantHorizons*" "${X[@]}" > "$R/set$n.out" 2>&1 < /dev/null
		echo "$(date +%H:%M) settings$n rc=$?"; grep -E '^\S+ \.\.\. ' "$R/set$n.out" | cut -c1-260
	done ;;
esac
