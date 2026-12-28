#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""World checks of b_world.qb: 1.4.0 build steps 2a to 2c (sets, cows) and step 6 part 2 (the others).

    structure_check.py sets        after /dumpstructuregen (kubejs/exported/worldgen/structuregen.json)
    structure_check.py cows        after /dumpspawns (kubejs/exported/spawns.json)
    structure_check.py islands     the [sky-islands] lines of logs/debug.log, natural ones before "WG43 BY HAND"
    structure_check.py highest DIM GROUND LOW HIGH N    lowest block of each of N island structures in zztest:DIM, 64 apart in x
    structure_check.py piles DIM N                      the ore pile of each of N refineries in zztest:DIM, 48 apart
    structure_check.py driftwood DIM TRIES OLD ...      driftwood blocks in zztest:DIM, tries per 1000 chunks now and before

Run from OUT/srv. Exits 1 on any BAD. Reads only.
"""
import collections, glob, gzip, json, os, re, sys

bad = 0


def check(ok, text):
	global bad
	bad += not ok
	print(('ok   ' if ok else 'BAD  ') + text)


def sets():
	data = json.load(open('kubejs/exported/worldgen/structuregen.json'))
	groups, structures = data['structure_sets'], data['structures']
	members = lambda name: {s['structure'] for s in groups.get(name, {}).get('structures', [])}
	grid = lambda name: tuple(groups.get(name, {}).get('placement', {}).get(k) for k in ('spacing', 'separation'))
	jungle, surface, sky = ('creativeworldgen:group/' + n for n in ('jungle_temples', 'surface_dungeons', 'sky'))
	temples = {'betterjungletemples:jungle_temple', 'minecraft:jungle_pyramid', 'creativeworldgen:meta/jungle_temple_ruins'}
	check(grid(jungle) == (32, 20), 'jungle temple grid %s, wanted 32/20' % (grid(jungle),))
	check(members(jungle) == temples, 'jungle temple members %s' % sorted(members(jungle)))
	check(members(surface) and not members(surface) & temples, 'surface dungeons hold no jungle temple')
	check(grid(sky) == (64, 12), 'sky grid %s, wanted 64/12' % (grid(sky),))
	check({'ae2:meteorite', 'cloudstorage:big_balloon', 'cloudstorage:sky_temple'} <= members(sky), 'sky members %s' % sorted(members(sky)))
	flotsam = 'creativeworldgen:group/flotsam'
	check(grid(flotsam)[0] == 24, 'flotilla grid %s, wanted spacing 24' % (grid(flotsam),))
	for name in ('cloudstorage:big_balloon', 'cloudstorage:sky_temple'):
		biomes = set(structures[name]['biomes']['resolved'])
		peaks = sorted(b for b in biomes if b.split(':')[1] in ('frozen_peaks', 'jagged_peaks', 'stony_peaks'))
		check(biomes and not peaks, '%s: %d biomes, peaks among them %s' % (name, len(biomes), peaks))


def cows():
	biomes = json.load(open('kubejs/exported/spawns.json'))['biomes']
	for season in ('spring', 'summer', 'autumn'):
		name = 'terralith:skylands_' + season
		rows = [(s['weight'], s['min'], s['max']) for s in biomes[name]['spawners'].get('creature', []) if s['type'] == 'minecraft:cow']
		check(rows == [(24, 4, 4)], '%s cow weight, pack %s, wanted 24, 4 to 4' % (name, rows))
	for name in ('terralith:skylands', 'terralith:skylands_winter'):
		rows = [s['weight'] for s in biomes.get(name, {}).get('spawners', {}).get('creature', []) if s['type'] == 'minecraft:cow']
		check(24 not in rows, '%s cow weight %s, not raised' % (name, rows))


def islands():
	text = ''
	for path in sorted(glob.glob('logs/debug-*.log.gz'), key=os.path.getmtime):
		text += gzip.open(path, 'rt', encoding='utf-8', errors='replace').read()
	text += open('logs/debug.log', encoding='utf-8', errors='replace').read()
	text = text[max(0, text.rfind('Starting minecraft server version')):]
	natural, _, hand = text.partition('WG43 BY HAND')
	line = re.compile(r'\[sky-islands\] (\S+) at (-?\d+) (-?\d+) (-?\d+) \(base y (-?\d+)\)')
	placed = [(m[1], int(m[3]), int(m[5])) for m in line.finditer(hand)]
	check(len(placed) == 12, '%d of 12 islands placed by hand are in debug.log (0: no DEBUG lines there, a rig fault)' % len(placed))
	found = [(m[1], int(m[2]), int(m[3]), int(m[4]), int(m[5])) for m in line.finditer(natural)]
	for f in found: print('     natural', *f)
	check(len(found) <= 9, '%d natural islands on about 40000 chunks, wanted 3.9 on average and at most 9 (before: 17.7)' % len(found))
	for name, y, base in placed + [(f[0], f[2], f[4]) for f in found]:
		if y < max(150, base + 16) or y > max(230, base + 16): check(False, '%s at y %d over ground %d' % (name, y, base))
	ys = [y for _, y, _ in placed]
	if ys: check(max(ys) - min(ys) >= 20, 'heights by hand %s: spread, not one fixed value' % sorted(ys))


def scan(dim, wanted, low):
	"""(x, y, z, id) of every block from y LOW up in zztest:DIM whose id passes WANTED."""
	sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), *['..'] * 4, 'tools', 'scratch_query'))
	import region_blocks as rb
	level = next(l.split('=', 1)[1].strip() for l in open('server.properties') if l.startswith('level-name='))
	files = glob.glob('%s/dimensions/zztest/%s/region/*.mca' % (level, dim))
	if not files: sys.exit('structure_check: no region files of zztest:%s' % dim)
	chunks = 0
	out = []
	for path in files:
		for d in rb.chunks(path):
			if not rb.full(d): continue
			chunks += 1
			for sec in d.get('sections') or []:
				if sec['Y'] * 16 + 15 < low: continue
				pal, idx = rb.section_blocks(sec)
				hit = {i for i, n in enumerate(pal) if wanted(n)}
				if not hit: continue
				for k, v in enumerate(idx):
					y = sec['Y'] * 16 + (k >> 8)
					if v in hit and y >= low: out.append((d['xPos'] * 16 + (k & 15), y, d['zPos'] * 16 + (k >> 4 & 15), pal[v]))
	return out, chunks


def highest(dim, ground, low, high, n):
	ground, low, high, n = int(ground), int(low), int(high), int(n)
	blocks, _ = scan(dim, lambda b: b != 'minecraft:air', ground + 3)
	at = collections.defaultdict(list)
	for x, y, z, _ in blocks: at[x // 64].append(y)
	print('     lowest blocks', {k: min(v) for k, v in sorted(at.items())})
	check(len(at) == n, '%d islands of %d' % (len(at), n))
	check(all(low <= min(v) <= high for v in at.values()), 'lowest blocks all at y %d to %d' % (low, high))


ORES = {17: ('coal_ore', 'copper_ore', 'iron_ore'), 0: ('iron_ore', 'gold_ore', 'redstone_ore'),
	-64: ('deepslate_gold_ore', 'deepslate_redstone_ore', 'deepslate_lapis_ore', 'deepslate_diamond_ore')}


def piles(dim, n):
	at = collections.defaultdict(list)
	for x, y, z, b in scan(dim, lambda b: b.endswith('_ore'), -64)[0]: at[x // 48, z // 48].append((y, b.split(':')[1]))
	check(len(at) == int(n), '%d piles of %s' % (len(at), n))
	seen = collections.Counter()
	for key, ores in sorted(at.items()):
		base = min(y for y, _ in ores) - 1  # the pile starts one above the refinery's lowest layer
		band = next(b for b in (17, 0, -64) if base >= b)
		kinds = {o for _, o in ores}
		seen.update((band, o) for o in kinds)
		if len(ores) != 9 or len(kinds) != 1 or not kinds <= set(ORES[band]): check(False, 'pile %s from y %d: %s' % (key, base, ores))
	print('     piles by band', {'y %d and up' % b: {o: c for (q, o), c in sorted(seen.items()) if q == b} for b in (17, 0, -64)})
	check(len({o for _, o in seen}) >= 4, 'at least four kinds of ore over all piles (before: iron only)')


def driftwood(*args):
	for dim, now, before in zip(args[::3], args[1::3], args[2::3]):
		blocks, chunks = scan(dim, lambda b: re.search(r'^upgrade_aquatic:(stripped_)?driftwood(_log|_wood)?$', b), 40)
		groups = {(x // 16, z // 16) for x, _, z, _ in blocks}
		print('     %s: %d driftwood blocks in %d of %d chunks, %.1f chunks per 1000; tries per 1000: %s now, %s before'
			% (dim, len(blocks), len(groups), chunks, 1000 * len(groups) / max(chunks, 1), now, before))
		check(chunks >= 800, '%s: %d chunks read' % (dim, chunks))
		check(len(groups) <= 1.6 * float(now) * chunks / 1000 + 5, '%s: no more chunks with driftwood than the new rate allows' % dim)


MODES = {f.__name__: f for f in (sets, cows, islands, highest, piles, driftwood)}

if __name__ == '__main__':
	mode = sys.argv[1] if len(sys.argv) > 1 else ''
	if mode not in MODES: sys.exit(__doc__)
	MODES[mode](*sys.argv[2:])
	sys.exit(1 if bad else 0)
