#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Wild crops really standing in generated chunks, against the attempts the crop table expects (farming/wild-crops #27).

    python3 tools/crop_spawn_census.py WORLD [--box X0 Z0 X1 Z1] [--csv FILE] [--min-expected 5]

WORLD is the world folder; '@' = the level-name of ./server.properties. Overworld only. Expected: for every full chunk,
the attempts (rate) of each crop feature that kubejs/exported/worldgen/crop_worldgen.json lists for the chunk's surface
biome (gen_crop_worldgen_table.py). Found: groups of touching chunks that hold the crop's block, so a patch over a chunk
border counts once. "placed" = found / expected: how many attempts become a plant. An attempt fails on wrong ground, water or
a slope, so 100 % is not the goal.

BAD (exit 1): a crop with --min-expected attempts or more and no plant at all. Low: under 25 % placed.
Left out: crops tried in every 5th chunk or more often (their patches touch; the chunk share is printed instead), cocoa,
rooted dirt and underground plants. A crop that also grows in villages or farms (pumpkin, melon, sweet berries) reads high.
"""
import argparse, collections, csv, glob, json, math, os, re, sys
from concurrent.futures import ProcessPoolExecutor

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path[:0] = [HERE, os.path.join(HERE, 'scratch_query')]
import gen_crop_worldgen_table as G  # noqa: E402
import region_blocks as R  # noqa: E402

TREES = ('durian', 'fig', 'hawberry', 'kiwi', 'lychee', 'mango', 'mangosteen', 'orange', 'peach', 'pear', 'persimmon', 'bayberry')
BLOCKS = dict(G.CROP_BLOCKS)
BLOCKS.update({f'fruitsdelight:{t}_leaves': f'{t.capitalize()} (tree)' for t in TREES})
BLOCKS.update({  # placed by mod code
	'farmersdelight:wild_carrots': 'Carrot', 'farmersdelight:wild_onions': 'Onion', 'farmersdelight:wild_potatoes': 'Potato',
	'farmersdelight:wild_tomatoes': 'Tomato', 'farmersdelight:wild_rice': 'Rice', 'corn_delight:wild_corn': 'Corn',
	'delightful:wild_salmonberries': 'Salmonberries', 'delightful:mini_melon': 'Mini Melon', 'farmersrespite:wild_tea_bush': 'Tea',
	'fruitsdelight:blueberry_bush': 'Blueberry', 'fruitsdelight:cranberry_bush': 'Cranberry', 'fruitsdelight:lemon_tree': 'Lemon',
	'neapolitan:mint': 'Mint', 'neapolitan:strawberry_bush': 'Strawberries', 'neapolitan:vanilla_vine': 'Vanilla',
	'neapolitan:vanilla_vine_plant': 'Vanilla', 'neapolitan:banana_stalk': 'Banana', 'neapolitan:banana_frond': 'Banana',
	'neapolitan:small_banana_frond': 'Banana', 'neapolitan:large_banana_frond': 'Banana',
	'fungidelight:inky_cap_mushroom_block': 'Huge Inky Cap', 'fungidelight:morel_mushroom_block': 'Huge Morel',
})
SKIP = {'Cocoa', 'Rooted Dirt (truffle ground)', 'Truffle Dirt', 'Cave Carrot', 'Glow Berries'}
DENSE = 0.2


def scan(job):
	path, box = job
	out = []
	for d in R.chunks(path, box):
		if not R.full(d) or not R.in_box(d['xPos'], d['zPos'], box): continue
		secs = {s.get('Y'): s for s in d.get('sections') or []}
		hm = R.surface(d)
		biome = R.biome_at(secs, 8, (hm[8 * 16 + 8] + R.MIN_Y - 1) if hm else 64, 8)
		names = {e.get('Name') for s in secs.values() for e in (s.get('block_states') or {}).get('palette') or []}
		out.append((d['xPos'], d['zPos'], biome, sorted({BLOCKS[n] for n in names if n in BLOCKS})))
	return out


def groups(cells):
	cells, n = set(cells), 0
	while cells:
		n += 1
		stack = [cells.pop()]
		while stack:
			x, z = stack.pop()
			for dx in (-1, 0, 1):
				for dz in (-1, 0, 1):
					c = (x + dx, z + dz)
					if c in cells: cells.remove(c); stack.append(c)
	return n


def main():
	ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
	ap.add_argument('world'); ap.add_argument('--box', nargs=4, type=int); ap.add_argument('--csv'); ap.add_argument('--min-expected', type=float, default=5)
	a = ap.parse_args()
	if a.world == '@': a.world = re.search(r'^level-name=(.*)$', open('server.properties').read(), re.M).group(1).strip()
	files = sorted(glob.glob(os.path.join(a.world, 'region', '*.mca')))
	if not files: sys.exit('no region files in ' + a.world)
	with ProcessPoolExecutor(max(1, min(6, (os.cpu_count() or 2) - 2))) as pool:
		found = [c for part in pool.map(scan, [(f, a.box) for f in files]) for c in part]
	per_biome = collections.Counter(c[2] for c in found)
	rate = collections.defaultdict(lambda: collections.Counter())
	unknown = set()
	for r in json.load(open(G.OUT_JSON)):
		if r['crop'] in SKIP: continue
		if r['rate'] is None or 'nearby' in r['notes'] or 'also hold' in r['notes']: unknown.add(r['crop'])
		for b in r['biomes']: rate[r['crop']][b] += r['rate'] or 0
	rows, bad = [], 0
	for crop in sorted(rate, key=str.lower):
		own = sum(per_biome[b] for b in rate[crop])
		if not own: rows.append([crop, 0, '', '', '', 'no chunk of its biomes']); continue
		exp = sum(per_biome[b] * n for b, n in rate[crop].items())
		cells = [(c[0], c[1]) for c in found if crop in c[3]]
		inside = [(c[0], c[1]) for c in found if crop in c[3] and c[2] in rate[crop]]
		if exp / own >= DENSE:
			rows.append([crop, own, round(exp, 1), len(inside), '', 'dense: %.0f %% of its chunks hold it' % (100 * len(inside) / own)]); continue
		n = groups(cells)
		note = 'partly without a known rate' if crop in unknown else ''
		if n == 0 and exp >= a.min_expected: note, bad = 'BAD: none found', bad + 1
		elif exp >= a.min_expected and n < 0.25 * exp: note = 'low'
		elif exp < a.min_expected: note = note or 'too few chunks to tell'
		rows.append([crop, own, round(exp, 1), n, '%.0f %%' % (100 * n / exp) if exp else '', note])
	head = ['crop', 'chunks_of_its_biomes', 'attempts_expected', 'plants_found', 'placed', 'note']
	print('%d full chunks, %d biomes' % (len(found), len(per_biome)))
	for r in [head] + rows: print('%-30s %8s %9s %7s %7s  %s' % tuple(r))
	if a.csv:
		with open(a.csv, 'w', newline='', encoding='utf-8') as f: csv.writer(f, lineterminator='\n').writerows([head] + rows)
	print('%d crops, %d BAD' % (len(rows), bad))
	return bad > 0


if __name__ == '__main__':
	sys.exit(main())
