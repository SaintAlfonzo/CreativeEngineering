#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Offline check that a feature stays with its biomes (a row's shell step; region files as in region_blocks.py).

	biome_bound.py LEVEL REGEX BIOME,BIOME,... --box X0 Z0 X1 Z1 [--radius 2]

Every chunk of the box holding a block whose id matches REGEX must have one of the biomes (any height) in itself or a
chunk within RADIUS: 1 = the 3x3 chunks vanilla collects a chunk's features from, +1 = the one-chunk overhang of a
feature. '@' = the level-name of ./server.properties. Exit 1 when a chunk has none, 2 when the world or box is empty."""
import glob, os, re, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import region_blocks as rb


def main():
	a = sys.argv[1:]
	level, rx, allowed = a[0], re.compile(a[1]), set(a[2].strip('"').split(","))
	k = a.index("--box")
	box = [int(v) for v in a[k + 1:k + 5]]
	r = int(a[a.index("--radius") + 1]) if "--radius" in a else 2
	if level == "@":
		level = re.search(r"^level-name=(.*)$", open("server.properties").read(), re.M)[1].strip()
	wide = [min(box[0], box[2]) - 16 * r, min(box[1], box[3]) - 16 * r, max(box[0], box[2]) + 16 * r, max(box[1], box[3]) + 16 * r]
	good, hits, read = set(), {}, 0
	for f in sorted(glob.glob(os.path.join(level, "region", "*.mca"))):
		for d in rb.chunks(f, wide):
			c = (d.get("xPos", 0), d.get("zPos", 0))
			secs = d.get("sections") or []
			if any(b in allowed for s in secs for b in (s.get("biomes") or {}).get("palette") or []):
				good.add(c)
			if not rb.full(d) or not rb.in_box(*c, box):
				continue
			read += 1
			n = 0
			for s in secs:
				pal = [e.get("Name", "") for e in (s.get("block_states") or {}).get("palette") or []]
				ok = {i for i, p in enumerate(pal) if rx.search(p)}
				if ok:
					n += sum(v in ok for v in rb.section_blocks(s)[1])
			if n:
				hits[c] = n
	bad = {c: n for c, n in hits.items()
		   if not any((c[0] + i, c[1] + j) in good for i in range(-r, r + 1) for j in range(-r, r + 1))}
	print(f"{sum(hits.values())} blocks in {len(hits)} of {read} chunks; {len(bad)} chunk(s) with no allowed biome within {r}: {dict(list(bad.items())[:8])}")
	return 2 if not read else 1 if bad else 0


sys.exit(main())
