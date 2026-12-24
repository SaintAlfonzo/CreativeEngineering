#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""SQ-EFB-16: does a buried structure's floor hang over a cave? The bury adaptation packs up to 10 blocks of stone under the
floor, so `/cdevtest under` sees solid ground; this follows each floor column down to the first air instead.
	hanging_floor.py LEVEL X0 Z0 X1 Z1 Y BLOCK [--reach 20]
Counts the columns of BLOCK at layer Y in the box whose stone ends in air within REACH blocks. Exit 1 when none does.
Read the world after `save-all flush`."""
import collections
import glob
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[2]))
import region_blocks as rb  # noqa: E402


def main(argv):
	reach = int(argv[argv.index('--reach') + 1]) if '--reach' in argv else 20
	level, (x0, z0, x1, z1, floor), block = argv[0], map(int, argv[1:6]), argv[6]
	got = {}
	for f in glob.glob(level + '/region/*.mca'):
		for d in rb.chunks(f, (x0, z0, x1, z1)):
			for s in d.get('sections') or []:
				y0 = s['Y'] * 16
				if y0 > floor or y0 + 15 < floor - reach:
					continue
				pal, idx = rb.section_blocks(s)
				for k, v in enumerate(idx or []):
					got[d['xPos'] * 16 + (k & 15), y0 + (k >> 8), d['zPos'] * 16 + ((k >> 4) & 15)] = pal[v]
	cols = [(x, z) for (x, y, z), b in got.items() if y == floor and b == block and x0 <= x <= x1 and z0 <= z <= z1]
	thick = collections.Counter()
	for x, z in cols:
		n = next((n for n in range(1, reach + 1) if got.get((x, floor - n, z), '').endswith('air')), None)
		thick['to the ground' if n is None else n - 1] += 1
	hang = sum(c for k, c in thick.items() if k != 'to the ground')
	print('floor columns %d, hanging over air %d, stone under the floor: %s' % (len(cols), hang, dict(thick)))
	return 0 if hang else 1


if __name__ == '__main__':
	sys.exit(main(sys.argv[1:]))
