#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Headless tests of the texture tools package (plan_texture_tools_gui.md section 10). Run by tools/check_all.py.
#   T1, T2, T2b parity: texturetools/ core and cli plus the shims (textureswapper/palette_swap.py and siblings)
#   against the frozen pre-move scripts in texturetools/tests/legacy/ (synthetic fixtures in a temp dir; the top-level
#   textureswapper/*.png sprites are read only).
# Later phases add their test_*.py files to texturetools/tests/; every one runs here and must exit 0.
# Files run in parallel (process #18): each makes its own mkdtemp. The test_gui_* files start their own X server with
# `xvfb-run -a`, which races on the display number when two start at once, so they run one after another in one chain
# beside the others. Output is buffered per file and printed in file order, stdout and stderr apart as before.
cd "$(dirname "$0")/.." || exit 1
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
run() {
	local b; b="$T/$(basename "$1")"
	python3 "$1" > "$b.out" 2> "$b.err"; echo $? > "$b.rc"
}
gui=(); other=()
for t in texturetools/tests/test_*.py; do
	case "$t" in */test_gui_*) gui+=("$t") ;; *) other+=("$t") ;; esac
done
( for t in "${gui[@]}"; do run "$t"; done ) &
for t in "${other[@]}"; do
	while [ "$(jobs -rp | wc -l)" -ge 5 ]; do wait -n || true; done   # the gui chain plus 4 others at most
	run "$t" &
done
wait
fail=0
for t in texturetools/tests/test_*.py; do
	b="$T/$(basename "$t")"
	cat "$b.out"; cat "$b.err" >&2
	[ "$(cat "$b.rc" 2>/dev/null)" = 0 ] || fail=$((fail + 1))
done
echo "texturetools: $fail failed"
[ "$fail" -eq 0 ]
