#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Counts wild crops in fixed-biome scratch dimensions against expected_crops.csv (1.4.0 build step 2c).

    crop_check.py DIMENSION [...] [--box X0 Z0 X1 Z1]      run from OUT/srv after `save-all flush`

DIMENSION is a value of the CSV's `dimension` column; its world folder is <level-name>/dimensions/zztest/DIMENSION. A chunk
counts once per crop when it holds the crop's block. `per_1000_chunks` is the configured rate of placement tries, not of
plants: a try can fail on its ground, and a patch or a crown reaches into the next chunk. So a crop with rate 0 must be
missing (a farm of a village structure may bring its own: look at the blocks beside it), one with 10 or more expected tries must be there
(60 for a tree: in a dense jungle about 6 of 100 tries find room), and no crop may sit in more than 4 (patch, wet) or 7 (tree)
times its expected chunks plus 3. `wet` crops need water beside them: their lower bound is only printed. Mushroom colonies
of all four kinds, caves included: at most 130 of 1000 chunks (expected about 67 in mushroom fields, 42 in dark forest, plus caves).
LOW marks a crop with none found where 10 or more tries were made: not a failure, look why. Exits 1 on any BAD. Reads only.
"""
import collections, csv, glob, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
INST = os.environ.get('INST') or os.path.join(HERE, '../../../..')
sys.path.insert(0, os.path.join(INST, 'tools/scratch_query'))
import region_blocks as R

COLONIES = {'farmersdelight:brown_mushroom_colony', 'farmersdelight:red_mushroom_colony',
			'fungidelight:morel_mushroom_colony', 'fungidelight:inky_cap_mushroom_colony'}


def census(level, wanted, box):
	hits, chunks = collections.Counter(), 0
	for path in sorted(glob.glob(os.path.join(level, 'region', '*.mca'))):
		for d in R.chunks(path, box):
			if not R.full(d) or not R.in_box(d.get('xPos', 0), d.get('zPos', 0), box): continue
			chunks += 1
			found = set()
			for sec in d.get('sections') or []:
				names = {e.get('Name') for e in (sec.get('block_states') or {}).get('palette') or []}
				if not (names & wanted) - found: continue
				pal, idx = R.section_blocks(sec)      # a palette can keep a block that is no longer there
				found |= {pal[i] for i in set(idx)} & wanted
			for name in found: hits[name] += 1
			if found & COLONIES: hits['colony'] += 1
	return hits, chunks


def main(argv):
	box = None
	if '--box' in argv:
		at = argv.index('--box')
		box = [int(v) for v in argv[at + 1:at + 5]]
		del argv[at:at + 5]
	table = list(csv.DictReader(open(os.path.join(HERE, 'expected_crops.csv'), encoding='utf-8')))
	if not argv or set(argv) - {r['dimension'] for r in table}: sys.exit(__doc__)
	level = next(l.split('=', 1)[1].strip() for l in open('server.properties') if l.startswith('level-name='))
	bad = 0
	for dim in argv:
		rows = [r for r in table if r['dimension'] == dim]
		folder = os.path.join(level, 'dimensions/zztest', dim)
		if not os.path.isdir(os.path.join(folder, 'region')):
			print('BAD %s: no region folder' % dim)
			bad += 1
			continue
		hits, chunks = census(folder, {r['block'] for r in rows} | COLONIES, box)
		print('%s: %d chunks' % (dim, chunks))
		if chunks < 400:
			print('  BAD too few chunks')
			bad += 1
		for r in rows:
			rate, n = float(r['per_1000_chunks']), hits[r['block']]
			want = rate * chunks / 1000
			if not rate: ok = n == 0
			else: ok = n <= (7 if r['kind'] == 'tree' else 4) * want + 3 and (n > 0 or want < (60 if r['kind'] == 'tree' else 10) or r['kind'] == 'wet')
			bad += not ok
			if rate or n: print('  %s %s: %d chunks, %.1f tries expected%s' % ('BAD' if not ok else 'LOW' if want >= 10 and not n else 'ok ', r['crop'], n, want,
				' (needs water beside it)' if r['kind'] == 'wet' else ''))
		share = 1000 * hits['colony'] / max(chunks, 1)
		ok = share <= 130
		bad += not ok
		print('  %s mushroom colonies: %.0f of 1000 chunks' % ('ok ' if ok else 'BAD', share))
	sys.exit(1 if bad else 0)


if __name__ == '__main__':
	main(sys.argv[1:])
