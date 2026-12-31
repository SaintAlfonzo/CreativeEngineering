#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Numbers of the r1231 rows (plan_1.4.0_leftovers_2.md step 7). Reads only. Exits 1 on any BAD line.

    r1231_check.py flavors
                        logs/latest.log of the running boot: the 12 `[flavor] defined` and 2 `[flavor] pair` lines, no other
    r1231_check.py rates JAR
                        rarity, tries and height of the cave colonies and the cave carrots in the Creative Worldgen jar
    r1231_check.py colonies WORLD [--box X0 Z0 X1 Z1] [--rates CAVE_BR,CAVE_IM,LUSH_BR,LUSH_IM] [--carrots LOW HIGH] [--min-chunks N]
                        mushroom colonies and cave carrots standing in the generated chunks against what the rates give in
                        this very terrain. WORLD '@' = the level-name of ./server.properties
    r1231_check.py spiders X0
                        the /zpth watches of SQ-PTH-31: ticks from X0+4 (the first web block) to X0+8 (the web between), the fastest of each lane
    r1231_check.py cold MARK FROZEN PLAIN SEGMENT:SOURCE:SHARE ...
                        the /cdevtest hurts lines of two bots since the last "MARK begin": per "MARK seg SEGMENT" the largest hit of that
                        source on FROZEN against the largest on PLAIN, SHARE with 2 percent off
    r1231_check.py contents MARK N LABEL LABEL ... [--holds ID ...]
                        the entity and block data printed after each "MARK LABEL" line (till the next MARK line): N stacks with contents, the
                        same ones as after the first label, and no key CEContents anywhere
    r1231_check.py foodlines [--ids | --judge]
                        --ids: the capture steps that read the tooltip of every food with an effect (for k_client.qb); --judge: every effect
                        of kubejs/exported/food/foods.json has one line in the tooltips read since the last sweep, none two

colonies, how the expected number is made: for every full chunk the share q of all (x, z, y) starts of the placed feature that
end on a floor it accepts (environment scan 16 down through air, 13 or more under the ocean floor heightmap, ground tag, biome)
is counted, not sampled. A start counts as far as its patch (16 tries, lush 32) meets a floor that holds a colony. In the cave
rule that is only `minecraft:mushroom_grow_block` (gravel, moss and so on): the placed feature takes stone and dirt too, but in
the saved worlds of 2026-12-23 to -27 no colony stands on stone or deepslate. A rolled chunk makes n starts, so it holds a colony with
1 - (1 - q)^n; that over N, summed over the chunks, is the expected number of chunks. Found: colony blocks linked within
6 blocks make a group, a group belongs to the chunk of its middle, chunks count once per kind. Ground under the group tells the
rule: moss block in lush caves = lush rule, rooted dirt near = the rooted dirt patches (left out), the rest = the cave rule.
Checked on those worlds with their old rates (120, 120, 15, 15): cave 3 found, 0.6 expected (so the
cave range reaches up to 3 times the number); lush 4 found, 7 expected; carrots 430 found, 384 expected.
"""
import argparse, collections, glob, json, math, os, re, sys, zipfile
from concurrent.futures import ProcessPoolExecutor

INST = os.environ.get('INST') or os.path.join(os.path.dirname(os.path.abspath(__file__)), *['..'] * 4)
sys.path.insert(0, os.path.join(INST, 'tools/scratch_query'))

KINDS = {'brown': 'farmersdelight:brown_mushroom_colony', 'red': 'farmersdelight:red_mushroom_colony',
		 'inky cap': 'fungidelight:inky_cap_mushroom_colony', 'morel': 'fungidelight:morel_mushroom_colony'}
CARROT = 'miners_delight:wild_cave_carrots'
RATES = {('cave', 'brown'): 40, ('cave', 'red'): 40, ('cave', 'inky cap'): 5, ('cave', 'morel'): 5,
		 ('lush', 'brown'): 8, ('lush', 'red'): 8, ('lush', 'inky cap'): 60, ('lush', 'morel'): 60}
TRIES = {'cave': 8, 'lush': 12}
BANDS = {'core': (2, 8, -24, 24), 'deep': (5, 8, -64, -25), 'high': (8, 8, 25, 44)}  # N, tries, y from, y to
CARROT_LUSH_TRIES = 6
TOLERANCE = (0.6, 1.25)  # cave carrots
MODEL_ERROR = 0.4  # of the expected number of colonies, on top of 2.6 standard deviations
FLAVORS = {'creativedelight:' + n for n in ('cheese', 'onion', 'garlic', 'sugar', 'void_pepper')} | {
	'barbequesdelight:' + n for n in ('cumin', 'pepper', 'chili', 'honey_mustard', 'buffalo', 'barbeque', 'grilled')}
PAIRS = {frozenset(('creativedelight:onion', 'creativedelight:garlic')), frozenset(('salt:salted', 'barbequesdelight:pepper'))}
MIN_Y, TOP = -64, 80
bad = 0


def check(ok, text):
	global bad
	bad += not ok
	print(('ok   ' if ok else 'BAD  ') + text)


def note(ok, text):
	"""A number to report, not to judge."""
	print(('     ' if ok else 'note ') + text + ('' if ok else ' (outside; not judged)'))


def cmd_flavors(a):
	log = open('logs/latest.log', encoding='utf-8', errors='replace').read()
	got = re.findall(r'\[flavor\] defined (\S+)', log)
	check(sorted(got) == sorted(FLAVORS), '%d flavors defined, wanted 12; too many: %s; missing: %s'
		% (len(got), sorted(set(got) - FLAVORS) or '-', sorted(FLAVORS - set(got)) or '-'))
	pairs = [frozenset(m) for m in re.findall(r'\[flavor\] pair (\S+) \+ (\S+):', log)]
	check(len(pairs) == 2 and set(pairs) == PAIRS, 'pairs %s, wanted onion + garlic and salt + pepper' % [' + '.join(sorted(p)) for p in pairs])
	errors = re.findall(r'.*\[flavor\] (?:bad definition|.*(?:missing|unknown|no members)).*', log)
	check(not errors, 'flavor errors: %s' % (errors[:3] or 'none'))


def cmd_rates(a):
	jars = glob.glob(a.jar)
	if len(jars) != 1: sys.exit('r1231_check: %d files match %s' % (len(jars), a.jar))
	z = zipfile.ZipFile(jars[0])
	names = {n.split('/placed_feature/', 1)[1]: n for n in z.namelist() if '/creativeworldgen/worldgen/placed_feature/wild/' in n and n.endswith('.json')}

	def read(path):
		if path not in names: check(False, path + ' is not in the jar'); return None
		p = {e['type'].split(':')[1]: e for e in json.loads(z.read(names[path]))['placement']}
		h = p['height_range']['height']
		return p.get('rarity_filter', {}).get('chance', 1), p['count']['count'], h['min_inclusive'].get('absolute', MIN_Y), h['max_inclusive']['absolute']
	for (rule, kind), n in RATES.items():
		got = read('wild/mushrooms/%s_colonies_%s.json' % (kind.replace(' ', '_'), rule))
		check(got == (n, TRIES[rule], MIN_Y, 62), '%s %s: 1 in %s chunks, %s tries, y %s to %s; wanted 1 in %d, %d tries' % ((rule, kind) + (got or ('?',) * 4) + (n, TRIES[rule])))
	for band, want in {**BANDS, 'lush': (1, CARROT_LUSH_TRIES, MIN_Y, 44)}.items():
		got = read('wild/cave_carrots/%s.json' % band)
		check(got == want, 'cave carrots %s: %s, wanted %s (as before)' % (band, got, want))


# --- colonies ---------------------------------------------------------------------------------------------------

def tag(name):
	return {n for n in json.load(open(os.path.join(INST, 'kubejs/exported/tags/block_tags.json')))['minecraft:' + name]}


AIR = {'minecraft:air', 'minecraft:cave_air'}
# grown or placed on the floor after the caves: the cave step saw air there
LATER = {'minecraft:' + n for n in ('grass', 'tall_grass', 'moss_carpet', 'azalea', 'flowering_azalea', 'small_dripleaf', 'big_dripleaf', 'big_dripleaf_stem',
	'glow_lichen', 'sculk_vein', 'brown_mushroom', 'red_mushroom', 'cave_vines', 'cave_vines_plant', 'spore_blossom', 'hanging_roots')} | {
	'fungidelight:inky_cap_mushroom', 'fungidelight:morel_mushroom', CARROT} | set(KINDS.values())
LUSH_AIR = AIR | {'minecraft:grass', 'minecraft:moss_carpet', CARROT} | set(KINDS.values()) | {'minecraft:brown_mushroom', 'minecraft:red_mushroom',
	'fungidelight:inky_cap_mushroom', 'fungidelight:morel_mushroom'}


def ground_sets():
	stone, dirt, mush = tag('base_stone_overworld'), tag('dirt'), tag('mushroom_grow_block')
	return stone | dirt | mush, stone | dirt, mush


def scan(job):
	import numpy as np
	import region_blocks as R
	path, box, colony_ground, carrot_ground, grow = job
	out = []

	def take(longs, bits, n):
		v = np.array(longs, dtype=np.int64).view(np.uint64)
		per = 64 // bits
		return ((v[:, None] >> (np.arange(per, dtype=np.uint64) * np.uint64(bits))) & np.uint64((1 << bits) - 1)).reshape(-1)[:n].astype(np.int64)

	for d in R.chunks(path, box):
		if not R.full(d) or not R.in_box(d['xPos'], d['zPos'], box): continue
		hm = (d.get('Heightmaps') or {}).get('OCEAN_FLOOR')
		if not hm: continue
		floor = take(hm, 9, 256).reshape(16, 16) + MIN_Y  # first free y over the ocean floor
		ny = TOP - MIN_Y
		names = {}
		ids = np.zeros((ny, 16, 16), np.int32)
		lush = np.zeros((ny, 16, 16), bool)
		for s in d.get('sections') or []:
			y0 = s.get('Y', -99) * 16 - MIN_Y
			if not 0 <= y0 < ny: continue
			pal = [e.get('Name', '?') for e in (s.get('block_states') or {}).get('palette') or ['minecraft:air'] if isinstance(e, dict)] or ['minecraft:air']
			glob_ = np.array([names.setdefault(p, len(names)) for p in pal], np.int32)
			data = (s.get('block_states') or {}).get('data')
			ids[y0:y0 + 16] = glob_[take(data, R.bits_for(len(pal), 4), 4096)].reshape(16, 16, 16) if data and len(pal) > 1 else glob_[0]
			bp = (s.get('biomes') or {}).get('palette') or []
			if 'minecraft:lush_caves' in bp:
				bd = (s.get('biomes') or {}).get('data')
				b = np.array([p == 'minecraft:lush_caves' for p in bp])
				cells = b[take(bd, R.bits_for(len(bp), 1), 64)].reshape(4, 4, 4) if bd and len(bp) > 1 else np.full((4, 4, 4), b[0])
				lush[y0:y0 + 16] = cells.repeat(4, 0).repeat(4, 1).repeat(4, 2)
		order = sorted(names, key=names.get)

		def mask(group): return np.array([n in group for n in order], bool)[ids]
		open_, lush_open = mask(AIR | LATER), mask(LUSH_AIR)
		moss = mask({'minecraft:moss_block'})
		col_ground, car_ground = mask(colony_ground), mask(carrot_ground | {'minecraft:clay'})
		ys = np.arange(MIN_Y, TOP)[:, None, None]
		deep = ys <= floor[None] - 13  # the plant's own cell, 13 or more under the ocean floor

		def near(ground, air, reach, tries):
			"""chance that one of a patch's tries around a cell meets a floor in `ground` (offsets: the difference of two
			throws of 0 to reach, on every axis)"""
			g = np.zeros((ny, 16, 16), np.float32)
			g[1:] = ground[:-1] & air[1:]
			if not g.any(): return g
			for axis, r_ in ((0, 3), (1, reach), (2, reach)):
				pad = np.pad(g, [(r_, r_) if i == axis else (0, 0) for i in range(3)], mode='constant' if axis == 0 else 'symmetric')
				g = sum((r_ + 1 - abs(o)) / (r_ + 1) ** 2 * np.take(pad, range(r_ + o, r_ + o + g.shape[axis]), axis) for o in range(-r_, r_ + 1))
			return 1 - (1 - np.minimum(g, 1)) ** tries

		def q(air, ground, lo, hi, where=None, weight=None):
			"""(share of starts that end on a good floor, good floor cells with their first cell in the band)"""
			run = np.zeros((ny + 1, 16, 16), np.int32)
			for y in range(ny - 1, -1, -1): run[y] = np.where(air[y], run[y + 1] + 1, 0)
			good = np.zeros((ny, 16, 16), bool)
			good[1:] = ground[:-1] & air[1:]
			good &= deep
			if where is not None: good &= where
			first = ys  # starts are first .. first + min(run, 16) - 1
			last = np.minimum(first + np.minimum(run[:ny], 16) - 1, hi)
			n = np.where(good, np.maximum(0, last - np.maximum(first, lo) + 1), 0)
			if weight is not None: n = n * weight
			return n.sum() / (256.0 * (hi - lo + 1)), int((good & (ys <= 47)).sum())
		qc = q(open_, col_ground, MIN_Y, 62, weight=near(mask(grow), open_, 3, 16))[0]
		ql, moss_floor = q(lush_open, moss, MIN_Y, 62, lush, near(moss, lush_open, 4, 32))
		qs = q(open_, col_ground, MIN_Y, 62)[0]
		bands = {b: q(open_, car_ground, lo, hi)[0] for b, (_, _, lo, hi) in BANDS.items()}
		stone_floor = q(open_, car_ground, -64, 44, ~lush)[1]
		qcl = q(lush_open, moss, MIN_Y, 44, lush)[0]
		plants = []
		for kind, block in list(KINDS.items()) + [('carrot', CARROT)]:
			if block not in names: continue
			for y, z, x in zip(*np.nonzero(ids == names[block])):
				under = order[ids[y - 1, z, x]] if y else '?'
				rooted = bool((ids[max(0, y - 4):y + 3, max(0, z - 4):z + 5, max(0, x - 4):x + 5] == names.get('minecraft:rooted_dirt', -1)).any())
				plants.append((kind, d['xPos'] * 16 + int(x), int(y) + MIN_Y, d['zPos'] * 16 + int(z), under, rooted, bool(lush[y, z, x]), bool(deep[y, z, x])))
		out.append((d['xPos'], d['zPos'], qc, ql, bands, qcl, stone_floor, moss_floor, bool(lush.any()), plants, qs))
	return out


def groups(cells, link=6):
	"""cells (x, y, z): lists of cells linked within `link` blocks on every axis."""
	grid = collections.defaultdict(list)
	for c in cells: grid[tuple(v // link for v in c)].append(c)
	left, out = set(cells), []
	while left:
		stack, g = [left.pop()], []
		while stack:
			c = stack.pop(); g.append(c)
			k = tuple(v // link for v in c)
			for dx in (-1, 0, 1):
				for dy in (-1, 0, 1):
					for dz in (-1, 0, 1):
						for o in grid.get((k[0] + dx, k[1] + dy, k[2] + dz), ()):
							if o in left and max(abs(o[i] - c[i]) for i in range(3)) <= link: left.remove(o); stack.append(o)
		out.append(g)
	return out


def cmd_colonies(a):
	rates = dict(RATES)
	if a.rates:
		cb, ci, lb, li = map(int, a.rates.split(','))
		for (rule, kind) in rates: rates[rule, kind] = {('cave', 0): cb, ('cave', 1): ci, ('lush', 0): lb, ('lush', 1): li}[rule, int(kind in ('inky cap', 'morel'))]
	world = a.world
	if world == '@': world = re.search(r'^level-name=(.*)$', open('server.properties').read(), re.M).group(1).strip()
	files = sorted(glob.glob(os.path.join(world, 'region', '*.mca')))
	if not files: sys.exit('r1231_check: no region files in ' + world)
	cg, rg, grow = ground_sets()
	with ProcessPoolExecutor(a.workers) as pool:
		chunks = [c for part in pool.map(scan, [(f, a.box, cg, rg, grow) for f in files]) for c in part]
	total = len(chunks)
	check(total >= a.min_chunks, '%d full chunks, %d with lush caves; wanted %d or more (fewer: Chunky did not finish, a rig fault)' % (total, sum(c[8] for c in chunks), a.min_chunks))
	plants = [p for c in chunks for p in c[9]]
	found = collections.Counter()
	for kind in KINDS:
		here = {(p[1], p[2], p[3]): p for p in plants if p[0] == kind and p[7]}
		seen = collections.defaultdict(set)
		for g in groups(list(here)):
			under = collections.Counter('moss' if here[c][4] == 'minecraft:moss_block' and here[c][6] else 'rooted' if here[c][5] else 'cave' for c in g)
			rule = {'moss': 'lush', 'rooted': 'rooted', 'cave': 'cave'}[under.most_common(1)[0][0]]
			seen[rule].add((round(sum(c[0] for c in g) / len(g)) >> 4, round(sum(c[2] for c in g) / len(g)) >> 4))
		for rule, s in seen.items(): found[rule, kind] = len(s)
	for rule in ('cave', 'lush'):
		for pair in (('brown', 'red'), ('inky cap', 'morel')):
			n = rates[rule, pair[0]]
			probs = [(1 - (1 - (c[2] if rule == 'cave' else c[3])) ** TRIES[rule]) / n for c in chunks] * 2
			e, sd = sum(probs), math.sqrt(sum(p * (1 - p) for p in probs))
			off = math.hypot(MODEL_ERROR * e, 2.6 * sd)
			f = sum(found[rule, k] for k in pair)
			high = e + off if rule == 'lush' else 3 * e + 2.6 * sd
			(check if rule == 'lush' else note)(e - off <= f <= high, '%s, %s, 1 in %d each: %d chunks with a colony (%s), expected %.1f, range %d to %d'
				% (rule, ' and '.join(pair), n, f, ' + '.join(str(found[rule, k]) for k in pair), e, max(0, math.ceil(e - off)), math.floor(high)))
	stone_too = sum((1 - (1 - c[10]) ** TRIES['cave']) / rates['cave', k] for c in chunks for k in KINDS)
	on = collections.Counter(p[4] for p in plants if p[0] in KINDS and p[7])
	print('     cave colonies expected if stone floors held them too: %.0f; colony blocks per floor: %s' % (stone_too, dict(on.most_common(8))))
	print('     on rooted dirt (not judged): %s' % {k: found['rooted', k] for k in KINDS})
	for rule, few, many in (('cave', ('brown', 'red'), ('inky cap', 'morel')), ('lush', ('inky cap', 'morel'), ('brown', 'red'))):
		lo, hi = sum(found[rule, k] for k in few), sum(found[rule, k] for k in many)
		want = rates[rule, few[0]] / rates[rule, many[0]]
		if want <= 1: continue
		(check if rule == 'lush' else note)(hi > lo * want / 2.5 if lo >= 5 else hi > lo, '%s: %s %d against %s %d, wanted about %.1f times' % (rule, ' and '.join(many), hi, ' and '.join(few), lo, want))
	# cave carrots: the three bands together, and their share of the floors (crops: about 1.1 % of the stone floors and of the open moss)
	car = {(p[1], p[2], p[3]): p for p in plants if p[0] == 'carrot'}
	e = sum(1 - math.prod(1 - (1 - (1 - c[4][b]) ** n) / N for b, (N, n, _, _) in BANDS.items()) for c in chunks)
	f = len({(round(sum(c[0] for c in g) / len(g)) >> 4, round(sum(c[2] for c in g) / len(g)) >> 4)
		for g in groups([c for c in car if not (car[c][4] == 'minecraft:moss_block' and car[c][6])])})
	check(TOLERANCE[0] * e <= f <= TOLERANCE[1] * e, 'cave carrots, three bands: %d chunks with a patch, expected %.0f, range %.0f to %.0f' % (f, e, TOLERANCE[0] * e, TOLERANCE[1] * e))
	stone, moss = sum(c[6] for c in chunks), sum(c[7] for c in chunks)
	ns = sum(1 for p in car.values() if not p[6]); nm = sum(1 for p in car.values() if p[6] and p[4] == 'minecraft:moss_block')
	print('     cave carrots: %d plants on %d stone floor cells outside lush caves (%.2f %%), %d on %d open moss cells (%.2f %%)'
		% (ns, stone, 100 * ns / max(1, stone), nm, moss, 100 * nm / max(1, moss)))
	check(a.carrots[0] <= 100 * ns / max(1, stone) <= a.carrots[1], 'cave carrots on stone floors %.2f %%, wanted %.2f to %.2f' % (100 * ns / max(1, stone), *a.carrots))


# --- spiders ----------------------------------------------------------------------------------------------------

LANES = ('sopen', 'sweb', 'srein', 'sbarb', 'srazor', 'cweb', 'crazor', 'pweb', 'prazor')


def cmd_spiders(a):
	log = open('logs/latest.log', encoding='utf-8', errors='replace').read()
	log = log[log.rindex('[zpth] watch start p31sopen1'):]  # a rerun on the same server: its own watches only
	first = {}
	for m in re.finditer(r'\[zpth\] w p31(\w+?)(\d) t=(\d+) .*? pos=(-?[\d.]+) ', log):
		lane, n, t, x = m[1], m[2], int(m[3]), float(m[4])
		for name, at in (('in', a.x0 + 4), ('out', a.x0 + 8)):
			if x > at: first.setdefault((lane, n, name), t)
	took = collections.defaultdict(list)
	for (lane, n, name), t in first.items():
		if name == 'in' and (lane, n, 'out') in first: took[lane].append(first[lane, n, 'out'] - t)
	print('     ticks through the block, per lane: %s' % {k: sorted(v) for k, v in sorted(took.items())})
	open_ = min(took['sopen'], default=None)
	check(open_ is not None, 'a spider in the open lane gets through (none: rig fault, no target seen)')
	for lane in LANES[1:]:
		best = min(took[lane], default=None)
		check(best is not None, '%s: %d of 3 get through' % (lane, len(took[lane])))
		if best is not None and open_ is not None:
			check(best <= 1.5 * open_ + 12, '%s: fastest %d ticks, open lane %d' % (lane, best, open_))
	check(bool(took['zopen']), 'a zombie in the open lane gets through (none: rig fault)')
	check(not took['zrazor'], 'no zombie gets through the razor wire')


# --- cold ------------------------------------------------------------------------------------------------------

def since(mark, word):
	log = open('logs/latest.log', encoding='utf-8', errors='replace').read()
	at = [m.start() for m in re.finditer(r'\] %s %s\s*$' % (re.escape(mark), re.escape(word)), log, re.M)]
	if not at: sys.exit('r1231_check: no line "%s %s" in the log' % (mark, word))
	return log[at[-1]:]


def cmd_cold(a):
	log = since(a.mark, 'begin')
	hits, seg = collections.defaultdict(list), None
	for line in log.splitlines():
		m = re.search(r'\] %s seg (\S+)' % re.escape(a.mark), line)
		if m: seg = m[1]; continue
		m = re.search(r'verb=hurts who=(\S+) t=\d+ source=(\S+) amount=([\d.]+)', line)
		if m: hits[seg, m[2], m[1]].append(float(m[3])); continue
		m = re.search(r'verb=player name=%s effects=(\S*)' % re.escape(a.frozen), line)
		if m and not re.search(r'creativeatmosphere:(chilly|cold|freezing)', m[1]): check(False, 'after %s the bot had no cold effect: %s (rig)' % (seg, m[1]))
	for spec in a.segments:
		seg, source, share = spec.split(':')
		f, c = (max(hits.get((seg, source, who), ()), default=None) for who in (a.frozen, a.plain))
		if f is None or c is None:
			seen = sorted({k[1] for k in hits if k[0] == seg})
			check(False, '%s: no hit of %s on %s (rig); sources seen: %s' % (seg, source, ' and '.join(n for n, v in ((a.frozen, f), (a.plain, c)) if v is None), seen or 'none'))
			continue
		check(abs(f - float(share) * c) <= 0.02 * c + 0.001, '%s: %s hits for %g cold and %g plain = %.3f, wanted %s' % (seg, source, f, c, f / c, share))


# --- contents ---------------------------------------------------------------------------------------------------

def snbt(text):
	"""A printed tag as dicts, lists, strings and numbers (type letters dropped)."""
	tok = re.compile(r'\s*(?:("(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\')|(\[[BIL];)|([{}\[\],:])|([^{}\[\],:\s]+))')
	pos = 0

	def nxt():
		nonlocal pos
		m = tok.match(text, pos)
		if not m: raise ValueError('bad data at %d: %s' % (pos, text[pos:pos + 40]))
		pos = m.end()
		return m

	def peek():
		m = tok.match(text, pos)
		return m[3] if m else None

	def value():
		m = nxt()
		if m[1]: return re.sub(r'\\(.)', r'\1', m[1][1:-1])
		if m[4]:
			n = re.fullmatch(r'(-?[\d.]+(?:E-?\d+)?)[bslfdBSLFD]?', m[4])
			return float(n[1]) if n else m[4]
		if m[3] == '{':
			out = {}
			while peek() != '}':
				k = nxt(); k = k[1][1:-1] if k[1] else k[4]
				nxt(); out[k] = value()
				if peek() == ',': nxt()
			nxt(); return out
		if m[2] or m[3] == '[':
			out = []
			while peek() != ']':
				out.append(value())
				if peek() == ',': nxt()
			nxt(); return out
		raise ValueError('unexpected %s' % m[0])
	return value()


def stacks(v):
	"""Every stack with an item capability that holds something, in inventories, containers and single stacks."""
	if isinstance(v, list): return [x for e in v for x in stacks(e)]
	if not isinstance(v, dict) or 'id' not in v: return []
	inner = ((v.get('ForgeCaps') or {}).get('Parent') or {}).get('Items') or []
	return [v] if inner else []


def key(stack):
	inner = sorted((json.dumps({k: x for k, x in e.items()}, sort_keys=True) for e in stack['ForgeCaps']['Parent']['Items']))
	return '%s x%d holds %s' % (stack['id'], stack.get('Count', 0), ' + '.join(inner))


def cmd_contents(a):
	log = since(a.mark, a.labels[0])
	parts, label = collections.OrderedDict((l, []) for l in a.labels), None
	raw = ''
	for line in log.splitlines():
		m = re.search(r'\] %s (.+?)\s*$' % re.escape(a.mark), line)
		if m: label = m[1] if m[1] in parts else None; continue
		m = re.search(r'has the following (?:entity|block) data: ([\[{].*)$', line)
		if m and label: parts[label] += stacks(snbt(m[1])); raw += m[1]
	check('CEContents' not in raw, 'no CEContents key in any stack')
	first = collections.Counter(key(s) for s in parts[a.labels[0]])
	ids = {s['id'] for s in parts[a.labels[0]]}
	check(len(parts[a.labels[0]]) == a.n, '%s: %d stacks with contents, wanted %d%s' % (a.labels[0], sum(first.values()), a.n,
		'' if len(ids) >= a.n else '; missing: %s (the chest line did not fill it: rig)' % (sorted(set(a.holds) - ids) or '-')))
	for label in a.labels[1:]:
		now = collections.Counter(key(s) for s in parts[label])
		lost, extra = first - now, now - first
		check(not lost and not extra, '%s: %d stacks with contents, wanted the same as %s' % (label, sum(now.values()), a.labels[0]))
		for word, c in (('lost or changed', lost), ('new or doubled', extra)):
			for k, n in c.items(): print('       %s %dx %s' % (word, n, k[:300]))


# --- foodlines --------------------------------------------------------------------------------------------------

REST = r'(?: [IVXLC]+| \d+)?(?: \(\d+(?::\d\d)+\))?(?: (?:\(|with )[^%]*%.*)?'
SWEEP = 'FOODLINES SWEEP'


def foods():
	d = json.load(open(os.path.join(INST, 'kubejs/exported/food/foods.json')))['foods']
	return {f['id']: [e['effect'] for e in f['effects'] if e.get('chance', 1) > 0] for f in d if f['effects']}


def cmd_foodlines(a):
	if a.ids:
		ids = sorted(foods())
		for i in range(0, len(ids), 40): print('do ' + json.dumps([{'tooltip_text': x} for x in ids[i:i + 40]]))
		return
	names = {i: e['name'] for mod in json.load(open(os.path.join(INST, 'kubejs/exported/mob_effects.json'))).values() for i, e in mod.items()}
	log = open('logs/latest.log', encoding='utf-8', errors='replace').read()
	if SWEEP not in log: sys.exit('r1231_check: no sweep in the log')
	log = log[log.rindex(SWEEP + ' begin') if SWEEP + ' begin' in log else log.rindex(SWEEP):]
	tips = collections.defaultdict(dict)
	for m in re.finditer(r'READ tooltip_text (\S+) (\d+): (.*)$', log, re.M): tips[m[1]][int(m[2])] = re.sub('\u00a7.', '', m[3]).strip()
	want = foods()
	check(len(set(want) - set(tips)) == 0, '%d of %d foods with effects read; not read: %s' % (len(set(want) & set(tips)), len(want), sorted(set(want) - set(tips))[:5] or '-'))
	double, missing = [], collections.defaultdict(list)
	for item, effects in want.items():
		if item not in tips: continue
		lines = [t for i, t in sorted(tips[item].items()) if i > 0]
		if 'When Applied:' in lines: lines = lines[:lines.index('When Applied:')]
		for n in sorted(set(names.values())):
			hits = [t for t in lines if t.startswith(n) and re.fullmatch(REST, t[len(n):])]
			if len(hits) > 1: double.append('%s: %s' % (item, ' | '.join(hits)))
			if not hits and n in {names.get(e, e) for e in effects}: missing[item].append(n)
	check(not double, '%d foods with a doubled effect line' % len(double))
	for d in double[:40]: print('       ' + d)
	wine = {i: v for i, v in missing.items() if i.startswith('vinery:')}
	rest = {i: v for i, v in missing.items() if i not in wine}
	check(not rest, '%d foods with an effect that has no line' % len(rest))
	for i, v in list(rest.items())[:40]: print('       %s: %s; tooltip: %s' % (i, ', '.join(v), ' / '.join(t for _, t in sorted(tips[i].items()))[:200]))
	also = ['%s: %s' % (i, t) for i, e in want.items() if i in tips and i not in missing for n in {names.get(x, x) for x in e}
		for k, t in sorted(tips[i].items()) if k and n in t and not (t.startswith(n) and re.fullmatch(REST, t[len(n):])) and 'When Applied' not in t]
	print('     other lines that name an effect of the food (to read, not judged): %d' % len(also))
	for t in also[:25]: print('       ' + t[:200])
	if wine: print('     Vinery drinks whose dumped effects have no line (their effects follow the age, so no fault by itself): %d, %s' % (len(wine), dict(list(wine.items())[:3])))


def main():
	ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
	sub = ap.add_subparsers(dest='cmd', required=True)
	sub.add_parser('flavors').set_defaults(run=cmd_flavors)
	p = sub.add_parser('rates'); p.add_argument('jar'); p.set_defaults(run=cmd_rates)
	p = sub.add_parser('colonies'); p.add_argument('world'); p.add_argument('--box', nargs=4, type=int); p.add_argument('--rates'); p.add_argument("--workers", type=int, default=3)
	p.add_argument('--min-chunks', type=int, default=1); p.add_argument('--carrots', nargs=2, type=float, default=(0.7, 1.6)); p.set_defaults(run=cmd_colonies)
	p = sub.add_parser('spiders'); p.add_argument('x0', type=float); p.set_defaults(run=cmd_spiders)
	p = sub.add_parser('cold'); p.add_argument('mark'); p.add_argument('frozen'); p.add_argument('plain'); p.add_argument('segments', nargs='+'); p.set_defaults(run=cmd_cold)
	p = sub.add_parser('contents'); p.add_argument('mark'); p.add_argument('n', type=int); p.add_argument('labels', nargs='+')
	p.add_argument('--holds', nargs='*', default=[]); p.set_defaults(run=cmd_contents)
	p = sub.add_parser('foodlines'); g = p.add_mutually_exclusive_group(required=True); g.add_argument('--ids', action='store_true')
	g.add_argument('--judge', action='store_true'); p.set_defaults(run=cmd_foodlines)
	a = ap.parse_args()
	a.run(a)
	sys.exit(1 if bad else 0)


if __name__ == '__main__':
	main()
