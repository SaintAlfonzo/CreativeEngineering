#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""What cave mushrooms, mushroom colonies, rooted dirt patches and wild cave carrots stand on (rows SQ-FGD-13, SQ-BS-41).

    cave_floors.py fungi|carrots [--max-y 49]

Runs in OUT/srv on the world of server.properties; reads the region files only. Prints counts by plant, biome group (lush
caves or not) and floor block, then one line per check; exit 1 when a check is BAD.
"""
import collections, glob, os, sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
import region_blocks as R

COLONY = {'farmersdelight:brown_mushroom_colony', 'farmersdelight:red_mushroom_colony',
	'fungidelight:inky_cap_mushroom_colony', 'fungidelight:morel_mushroom_colony'}
SINGLE = {'minecraft:brown_mushroom', 'minecraft:red_mushroom', 'fungidelight:inky_cap_mushroom', 'fungidelight:morel_mushroom'}
CARROT = {'miners_delight:wild_cave_carrots'}
STONE = {'minecraft:stone', 'minecraft:deepslate', 'minecraft:tuff', 'minecraft:granite', 'minecraft:diorite', 'minecraft:andesite'}


def read(wanted, max_y):
	level = [l.split('=', 1)[1].strip() for l in open('server.properties') if l.startswith('level-name=')][0]
	files = glob.glob(os.path.join(level, 'region', '*.mca'))
	if not files: sys.exit('no region files in ' + level)
	found = collections.Counter(); chunks = 0; lush_chunks = 0
	for f in files:
		for d in R.chunks(f):
			if not R.full(d): continue
			chunks += 1
			secs = {s.get('Y'): s for s in d.get('sections') or []}
			lush_chunks += any('minecraft:lush_caves' in R.section_biomes(s)[0] for y, s in secs.items() if y is not None and y * 16 <= max_y)
			blocks = {}
			def at(x, y, z):
				sy = y >> 4
				if sy not in blocks: blocks[sy] = R.section_blocks(secs.get(sy) or {})
				pal, idx = blocks[sy]
				if not pal: return 'minecraft:air'
				return pal[idx[((y & 15) << 8) | (z << 4) | x]] if idx is not None else pal[0]
			for sy, s in secs.items():
				if sy is None or sy * 16 > max_y: continue
				names = {e.get('Name') for e in (s.get('block_states') or {}).get('palette') or []}
				if not names & wanted: continue
				pal, idx = R.section_blocks(s)
				if idx is None: continue
				for k, v in enumerate(idx):
					if pal[v] not in wanted: continue
					x, y, z = k & 15, sy * 16 + (k >> 8), (k >> 4) & 15
					if y > max_y: continue
					lush = R.biome_at(secs, x, y, z) == 'minecraft:lush_caves'
					found[(pal[v], lush, at(x, y - 1, z))] += 1
	return found, chunks, lush_chunks


def floor_rates(max_y=44, files=8):
	"""Share of open cave floor blocks under a carrot: moss in lush caves, stone floors elsewhere. Chunk counts mislead: most
	chunks with the lush caves biome have no open lush cave. Reads the first region files only."""
	plant = next(iter(CARROT))
	free = {'minecraft:air', 'minecraft:cave_air', 'minecraft:grass', 'minecraft:moss_carpet', plant}
	ground = STONE | {'minecraft:dirt'}
	level = [l.split('=', 1)[1].strip() for l in open('server.properties') if l.startswith('level-name=')][0]
	floor = collections.Counter(); grown = collections.Counter()
	for f in sorted(glob.glob(os.path.join(level, 'region', '*.mca')))[:files]:
		for d in R.chunks(f):
			if not R.full(d): continue
			secs = {s.get('Y'): s for s in d.get('sections') or []}
			below = None
			for sy in range(-4, max_y // 16 + 1):
				pal, idx = R.section_blocks(secs.get(sy) or {})
				if not pal:
					below = None
					continue
				for dy in range(16):
					y = sy * 16 + dy
					if y > max_y: break
					layer = [pal[idx[(dy << 8) | i]] if idx is not None else pal[0] for i in range(256)]
					for i in range(256) if below else ():
						moss = below[i] == 'minecraft:moss_block'
						if layer[i] not in free or not (moss or below[i] in ground): continue
						if moss != (R.biome_at(secs, i & 15, y, i >> 4) == 'minecraft:lush_caves'): continue
						floor[moss] += 1
						grown[moss] += layer[i] == plant
					below = layer
	return tuple(grown[k] / floor[k] if floor[k] else 0.0 for k in (True, False))


def main():
	mode = sys.argv[1] if len(sys.argv) > 1 else ''
	if mode not in ('fungi', 'carrots'): sys.exit(__doc__)
	max_y = int(sys.argv[sys.argv.index('--max-y') + 1]) if '--max-y' in sys.argv else 49
	found, chunks, lush_chunks = read(COLONY | SINGLE if mode == 'fungi' else CARROT, max_y)
	print('%s: %d chunks read, %d with lush caves, y %d and lower' % (mode, chunks, lush_chunks, max_y))
	for (b, lush, floor), n in sorted(found.items(), key=lambda t: -t[1])[:60]:
		print('  %6d %-42s %-10s on %s' % (n, b, 'lush' if lush else 'other', floor))
	bad = 0

	def check(text, ok):
		nonlocal bad
		bad += not ok
		print('  %s: %s' % ('ok' if ok else 'BAD', text))

	def total(ids, lush=None, floor=None):
		return sum(n for (b, l, f), n in found.items() if b in ids and (lush is None or l == lush) and (floor is None or f in floor))

	if mode == 'fungi':
		clay = total(COLONY, floor={'minecraft:clay'})
		check('no colony on clay (%d)' % clay, clay == 0)
		n = total(COLONY, lush=False, floor=STONE)
		check('colonies on stone floors outside lush caves (%d)' % n, n > 0)
		n = total(COLONY | SINGLE, lush=False, floor={'minecraft:rooted_dirt'})
		check('mushrooms on rooted dirt patches outside lush caves (%d)' % n, n > 0)
		n = total(COLONY, lush=True, floor={'minecraft:moss_block'})
		check('colonies on lush cave moss (%d)' % n, n > 0)
		kinds = sorted({b for (b, l, f) in found if b in COLONY})
		check('all four kinds of colony found (%s)' % ', '.join(kinds), len(kinds) == 4)
	else:
		n = total(CARROT, lush=True, floor={'minecraft:moss_block'})
		per = n / lush_chunks if lush_chunks else 0.0
		check('wild cave carrots on lush cave moss: %d, %.2f per chunk with lush caves' % (n, per), n > 0)
		o = total(CARROT, lush=False)
		print('  information: %d elsewhere, %.3f per chunk' % (o, o / chunks if chunks else 0.0))
		rate = floor_rates()
		check('carrots per open floor block: lush moss %.4f, stone of other caves %.4f; lush at least 4 times as many' % rate,
			rate[0] >= 4 * rate[1] > 0)
	sys.exit(1 if bad else 0)


main()
