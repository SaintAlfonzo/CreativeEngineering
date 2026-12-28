#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Reads Creative Engineering's electrified rows from a saved world (RowData, `data/creativeengineering_electrified.dat`)
for scratch rows (r1210 elb rows, 2026-12-10). Run after `save-all flush`, in the scratch server folder (the qrun `shell`
step's cwd): the level folder comes from server.properties unless --world names it.

    elb_rows.py --box X1,Z1,X2,Z2 [--world DIR] [--rows N] [--pylons N] [--has SPEC]... [--hasnt SPEC]...
                [--freed X,Y,Z]... [--not-freed X,Y,Z]...

Prints `[elbrows] row first=X,Y,Z dir=D length=N tier=T metal=M` for every row whose first block lies in the x/z box, and
`[elbrows] freed=X,Y,Z` for every freed connector in it. Checks (exit 1 on the first failure, with `FAIL <why>`):
  --rows N / --pylons N   number of metal rows / pylon rows in the box
  --has SPEC              a row in the box matches SPEC: comma-free words KEY=VALUE joined by ';', keys first, dir,
                          length, tier, metal, at (a block X,Y,Z the row runs through, ends excluded)
  --hasnt SPEC            no row in the box matches SPEC
  --freed / --not-freed   the connector at X,Y,Z is / is not marked freed (a pylon row hammered free, R80)
Overworld only. Offline test: none (the NBT reader is cdns_probe.read_dat, used by the SQ-CDNS rows).
"""
import argparse
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cdns_probe import read_dat  # noqa: E402

DIRS = ["down", "up", "north", "south", "west", "east"]
STEP = {"down": (0, -1, 0), "up": (0, 1, 0), "north": (0, 0, -1), "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0)}


def unpack(v):
	"""BlockPos.asLong to x, y, z (26, 12, 26 bits)."""
	v &= (1 << 64) - 1
	x = v >> 38
	y = v & 0xFFF
	z = (v >> 12) & 0x3FFFFFF
	if x >= 1 << 25:
		x -= 1 << 26
	if y >= 1 << 11:
		y -= 1 << 12
	if z >= 1 << 25:
		z -= 1 << 26
	return x, y, z


def level_dir(world):
	if world:
		return world
	with open("server.properties") as f:
		m = re.search(r"^level-name=(.*)$", f.read(), re.M)
	return m.group(1).strip() if m else "world"


def rows_of(tag):
	out = []
	for r in tag.get("rows") or []:
		first = r.get("first") or {}
		out.append({"first": (first.get("X"), first.get("Y"), first.get("Z")), "dir": DIRS[r.get("dir", 0) % 6],
					"length": r.get("length"), "tier": r.get("tier"), "metal": r.get("metal")})
	return out, [unpack(v) for v in tag.get("freed") or []]


def pos(text):
	return tuple(int(p) for p in text.split(","))


def blocks(row):
	dx, dy, dz = STEP[row["dir"]]
	x, y, z = row["first"]
	return {(x + dx * i, y + dy * i, z + dz * i) for i in range(row["length"])}


def matches(row, spec):
	for word in spec.split(";"):
		key, _, value = word.partition("=")
		if key == "first" and row["first"] != pos(value):
			return False
		if key in ("length", "tier") and row[key] != int(value):
			return False
		if key in ("dir", "metal") and row[key] != value:
			return False
		if key == "at" and pos(value) not in blocks(row):
			return False
	return True


def main():
	ap = argparse.ArgumentParser()
	ap.add_argument("--world")
	ap.add_argument("--box", required=True)
	ap.add_argument("--rows", type=int)
	ap.add_argument("--pylons", type=int)
	ap.add_argument("--has", action="append", default=[])
	ap.add_argument("--hasnt", action="append", default=[])
	ap.add_argument("--freed", action="append", default=[])
	ap.add_argument("--not-freed", action="append", default=[])
	a = ap.parse_args()
	x1, z1, x2, z2 = pos(a.box)
	path = os.path.join(level_dir(a.world), "data", "creativeengineering_electrified.dat")
	if os.path.exists(path):
		root = read_dat(path)
		rows, freed = rows_of(root.get("data", root))
	else:
		print(f"[elbrows] no file {path} (no row ever stored)")
		rows, freed = [], []
	inside = lambda p: min(x1, x2) <= p[0] <= max(x1, x2) and min(z1, z2) <= p[2] <= max(z1, z2)
	rows = [r for r in rows if inside(r["first"])]
	freed = [p for p in freed if inside(p)]
	for r in rows:
		print("[elbrows] row first=%d,%d,%d dir=%s length=%d tier=%d metal=%s" % (*r["first"], r["dir"], r["length"], r["tier"], r["metal"]))
	for p in freed:
		print("[elbrows] freed=%d,%d,%d" % p)
	metal = [r for r in rows if r["metal"] != "pylon"]
	pylons = [r for r in rows if r["metal"] == "pylon"]
	print(f"[elbrows] rows={len(metal)} pylons={len(pylons)} freed={len(freed)}")
	fails = []
	if a.rows is not None and len(metal) != a.rows:
		fails.append(f"rows {len(metal)} != {a.rows}")
	if a.pylons is not None and len(pylons) != a.pylons:
		fails.append(f"pylons {len(pylons)} != {a.pylons}")
	fails += [f"no row {s}" for s in a.has if not any(matches(r, s) for r in rows)]
	fails += [f"row {s} present" for s in a.hasnt if any(matches(r, s) for r in rows)]
	fails += [f"{p} not freed" for p in a.freed if pos(p) not in freed]
	fails += [f"{p} freed" for p in a.not_freed if pos(p) in freed]
	for f in fails:
		print("FAIL " + f)
	return 1 if fails else 0


if __name__ == "__main__":
	sys.exit(main())
