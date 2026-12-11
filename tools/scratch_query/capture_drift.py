#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Check that every qrun client shot was taken from the camera position its row asked for.

Usage: capture_drift.py BATCH.qb SHOTDIR [--max 0.2]
Reads each row's last `do {"look": {"from": ...}}` before a `shot NAME`, and the shot's sidecar JSON (`player`, feet
position) in SHOTDIR (test_captures/judgement/qrun_<RES>/). Prints the shots that drifted more than --max blocks and
exits 1 when any did (r1208oxd: a teleported player drifted 2.5 blocks before a shot).
"""
import glob
import json
import re
import sys


def main(a):
	qb, shotdir = a[0], a[1]
	lim = float(a[a.index("--max") + 1]) if "--max" in a else 0.2
	want = {}
	for r in re.split(r"^## ", open(qb).read(), flags=re.M):
		rid, last = r.split(" ", 1)[0], None
		for ln in r.splitlines():
			m = re.match(r'do \{"look": \{"from": "([-\d. ]+)"', ln)
			if m:
				last = m.group(1).split()
			m = re.match(r"shot (\S+)", ln)
			if m and last:
				want[f"{rid}_{m.group(1)}"] = last
	bad = n = 0
	for f in sorted(glob.glob(f"{shotdir}/*.json")):
		name = f.rsplit("/", 1)[-1][:-5]
		if name not in want:
			continue
		n += 1
		p = json.load(open(f))["player"]
		w = want[name]
		# the driver centers a whole-number x / z on its block and takes a decimal one as is (Steps.Look.point)
		exp = [float(w[0]) + (0 if "." in w[0] else 0.5), float(w[1]) - 1.62, float(w[2]) + (0 if "." in w[2] else 0.5)]
		d = max(abs(x - y) for x, y in zip(p, exp))
		if d > lim:
			bad += 1
			print(f"DRIFT {name} {d:.2f}")
	print(f"capture_drift: {n} shots, {bad} over {lim}")
	return 1 if bad else 0


if __name__ == "__main__":
	sys.exit(main(sys.argv[1:]))
