#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Crow nests on village houses in a scratch world's region files (SQ-HCS-04). Pure reader; run `save-all flush` first.

    house_nests.py LEVEL X Z [X Z ...] [--r 112]

LEVEL '@' = the level-name of ./server.properties. For every minecraft:village_* start whose start chunk lies within R blocks of
an X Z: houses (pieces with /houses/ in the template id) whose chunks are all generated, the village nests (loot table crow_nest_village)
in each house box, and the village nests in no house box. Exit 1 only when no house was found (no sample): a failed shell step
alone makes a row HARNESS, so the nest counts are judged by the row's look. Villages saved inside a meta structure are only counted as skipped.
"""
import collections, glob, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import region_blocks as rb


def main():
	a = sys.argv[1:]
	r = 112
	if '--r' in a:
		i = a.index('--r')
		r = int(a[i + 1])
		del a[i:i + 2]
	if len(a) < 3 or len(a) % 2 == 0: sys.exit(__doc__)
	level = a[0]
	if level == '@':
		level = next(l.split('=', 1)[1].strip() for l in open('server.properties') if l.startswith('level-name='))
	if not os.path.isdir(os.path.join(level, 'region')): sys.exit('no region folder in ' + level)
	spots = [(int(a[i]), int(a[i + 1])) for i in range(1, len(a), 2)]
	houses, nests, done, starts, meta = {}, set(), set(), collections.Counter(), 0
	for x, z in spots:
		box = (x - r - 128, z - r - 128, x + r + 128, z + r + 128)
		for f in sorted(glob.glob(os.path.join(level, 'region', '*.mca'))):
			for d in rb.chunks(f, box):
				cx, cz = d.get('xPos', 0), d.get('zPos', 0)
				if rb.full(d): done.add((cx, cz))
				for e in d.get('block_entities') or []:
					if str(e.get('LootTable', '')).endswith('chests/crow_nest_village'): nests.add((e['x'], e['y'], e['z']))
				if abs(cx * 16 + 8 - x) > r or abs(cz * 16 + 8 - z) > r: continue
				for sid, v in ((d.get('structures') or {}).get('starts') or {}).items():
					kids = v.get('Children') or []
					if any('village' in str(p.get('structure')) for c in kids for p in c.get('parts') or []): meta += 1
					if not sid.startswith('minecraft:village_') or not kids: continue
					starts[(sid, cx, cz)] += 1
					for c in kids:
						pe = c.get('pool_element')
						name = pe.get('location') if isinstance(pe, dict) else None
						if name and '/houses/' in str(name): houses[tuple(c['BB'])] = (sid, name)
	full = [b for b in houses if all((cx, cz) in done for cx in range(b[0] >> 4, (b[3] >> 4) + 1) for cz in range(b[2] >> 4, (b[5] >> 4) + 1))]
	held, loose = collections.Counter(), []
	for n in sorted(nests):
		# RoofNests puts the nest on the top block, at most 3 under the top of the box
		hit = [b for b in full if b[0] <= n[0] <= b[3] and b[2] <= n[2] <= b[5] and b[4] - 2 <= n[1] <= b[4] + 1]
		if hit: held[hit[0]] += 1
		else: loose.append(n)
	print('villages: %s; villages inside a meta structure (skipped): %d' % (', '.join('%s at %d %d' % (s, x * 16, z * 16) for s, x, z in sorted(starts)) or 'none', meta))
	print('houses %d, with a nest %d (%.2f), with 2 or more %d, village nests in no house %d %s'
		  % (len(full), len(held), len(held) / max(1, len(full)), sum(n > 1 for n in held.values()), len(loose), loose[:8]))
	return 0 if full else 1


sys.exit(main())
