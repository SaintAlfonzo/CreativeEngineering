#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Rice and sugar cane in the river squares of two scratch dimensions (1.4.0 build step 6 part 3c, row WG-45).

    river_check.py [X0 Z0 X1 Z1]      run from OUT/srv after `save-all flush`

zztest:jr_jungle and zztest:jr_plains are checkerboards of 64 x 64 block squares, river and jungle or river and plains. Counted are
only the four chunks in the middle of each river square: a patch reaches at most one chunk, so nothing there comes from the land
beside it. Rice must be in at least one of them beside jungle and in none beside plains; sugar cane is printed (it needs
water beside it, so its share of the tries is not known). Exits 1 on BAD. Reads only.
"""
import collections, glob, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
INST = os.environ.get('INST') or os.path.join(HERE, '../../../..')
sys.path.insert(0, os.path.join(INST, 'tools/scratch_query'))
import region_blocks as R

PLANTS = {'farmersdelight:wild_rice': 'rice', 'minecraft:sugar_cane': 'cane'}


def middle(cx, cz):
	return ((cx >> 2) + (cz >> 2)) % 2 == 0 and cx & 3 in (1, 2) and cz & 3 in (1, 2)


def census(level, box):
	hits, chunks = collections.Counter(), 0
	for path in sorted(glob.glob(os.path.join(level, 'region', '*.mca'))):
		for d in R.chunks(path, box):
			cx, cz = d.get('xPos', 0), d.get('zPos', 0)
			if not R.full(d) or not R.in_box(cx, cz, box) or not middle(cx, cz): continue
			chunks += 1
			found = set()
			for sec in d.get('sections') or []:
				names = {e.get('Name') for e in (sec.get('block_states') or {}).get('palette') or []}
				if not names & set(PLANTS): continue
				pal, idx = R.section_blocks(sec)
				found |= {pal[i] for i in set(idx)} & set(PLANTS)
			for name in found: hits[PLANTS[name]] += 1
	return hits, chunks


def main(argv):
	box = [int(v) for v in argv] if len(argv) == 4 else None
	level = next(l.split('=', 1)[1].strip() for l in open('server.properties') if l.startswith('level-name='))
	bad = 0
	for dim in ('jr_jungle', 'jr_plains'):
		hits, chunks = census(os.path.join(level, 'dimensions/zztest', dim), box)
		ok = chunks >= 150 and (hits['rice'] > 0) == (dim == 'jr_jungle')
		bad += not ok
		print('%s: %d river chunks, rice in %d, sugar cane in %d %s' % (dim, chunks, hits['rice'], hits['cane'], 'OK' if ok else 'BAD'))
	sys.exit(1 if bad else 0)


if __name__ == '__main__':
	main(sys.argv[1:])
