#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Rice and sugar cane of two scratch dimensions against their biomes (1.4.0 build, row WG-45, ruling B138).

    river_check.py [X0 Z0 X1 Z1]      run from OUT/srv after `save-all flush`

zztest:jr_jungle and zztest:jr_plains hold two biomes with winding borders, river and jungle or river and plains. A mixed chunk holds
both (at Y 62, as the placement rule reads it). A patch reaches into the next chunk at most, so beside jungle rice must stand
in some mixed chunks and only in those or the eight chunks around one; beside plains nowhere. Sugar cane is printed
(it needs water beside it, so its share of the tries is not known). Exits 1 on BAD. Reads only.
"""
import collections, glob, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
INST = os.environ.get('INST') or os.path.join(HERE, '../../../..')
sys.path.insert(0, os.path.join(INST, 'tools/scratch_query'))
import region_blocks as R

PLANTS = {'farmersdelight:wild_rice': 'rice', 'minecraft:sugar_cane': 'cane'}


def census(level, box):
	kind, plants = {}, collections.defaultdict(set)
	for path in sorted(glob.glob(os.path.join(level, 'region', '*.mca'))):
		for d in R.chunks(path, box):
			at = d.get('xPos', 0), d.get('zPos', 0)
			if not R.full(d) or not R.in_box(*at, box): continue
			for sec in d.get('sections') or []:
				if sec.get('Y') == 3:
					pal, idx = R.section_biomes(sec)
					river = [pal[idx[3 << 4 | q]] == 'minecraft:river' for q in range(16)]   # y 60 to 63
					kind[at] = 'pure' if all(river) else 'mixed' if any(river) else 'land'
				names = {e.get('Name') for e in (sec.get('block_states') or {}).get('palette') or []}
				if names & set(PLANTS):
					pal, idx = R.section_blocks(sec)
					plants[at] |= {PLANTS[pal[i]] for i in set(idx) if pal[i] in PLANTS}
	return kind, plants


def main(argv):
	box = [int(v) for v in argv] if len(argv) == 4 else None
	level = next(l.split('=', 1)[1].strip() for l in open('server.properties') if l.startswith('level-name='))
	bad = 0
	for dim in ('jr_jungle', 'jr_plains'):
		kind, plants = census(os.path.join(level, 'dimensions/zztest', dim), box)
		n = collections.Counter(kind.values())
		rice = [c for c in plants if 'rice' in plants[c]]
		stray = [c for c in rice if not any(kind.get((c[0] + i, c[1] + j)) in ('mixed', None) for i in (-1, 0, 1) for j in (-1, 0, 1))]
		cane = collections.Counter(kind.get(c) for c in plants if 'cane' in plants[c])
		ok = n['mixed'] >= 60 and not stray and bool(rice) == (dim == 'jr_jungle')
		bad += not ok
		print('%s: chunks %s, rice in %d (%d away from a mixed chunk), sugar cane %s %s' % (dim, dict(n), len(rice), len(stray), dict(cane), 'OK' if ok else 'BAD'))
	sys.exit(1 if bad else 0)


if __name__ == '__main__':
	main(sys.argv[1:])
