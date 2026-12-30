#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""World checks of w_world.qb and w_biomes.qb (run r1229, step 8 of plan_1.4.0_leftovers.md).

    r1229_check.py chunks DIM BLOCK[,BLOCK] MIN [MAX] [--box X0 Z0 X1 Z1]
                        full chunks of DIM holding one of the blocks; BAD outside MIN to MAX
    r1229_check.py census LABEL
                        the census in kubejs/exported/worldgen/locate_census.json against the step 2 rates of one 257 x 257
                        chunk square; prints every listed structure with its miss reasons
    r1229_check.py bunkers CX CZ R [--secs 600]
                        every underground bunker start within R chunks of chunk CX CZ (read from the saved proto chunks), its
                        chunk force loaded through the server console, then the real ground over its first piece
    r1229_check.py bunkers-sum
                        the shares over all squares read so far (BUNKERS below)
    r1229_check.py hills VILLAGE_DIM REFERENCE_DIM
                        witch villages of VILLAGE_DIM: ground beside their pieces against the same columns of REFERENCE_DIM,
                        a dimension of the same seed and terrain in which no village stands
    r1229_check.py reach BOT MARKER X Z LIMIT FAR
                        the `cdevtest player BOT` lines of logs/latest.log after the last MARKER: each within LIMIT blocks of
                        X Z to each side, at least 8 of 10 moved, one farther than FAR

DIM is a zztest dimension name, or `overworld`. Run from OUT/srv after `save-all flush`. Exits 1 on any BAD. Reads only,
but for `bunkers`, which writes forceload and save-all lines to the scratch server's console and the file BUNKERS.
"""
import argparse, glob, json, os, re, statistics, sys, time

INST = os.environ.get('INST') or os.path.join(os.path.dirname(os.path.abspath(__file__)), *['..'] * 4)
sys.path.insert(0, os.path.join(INST, 'tools/scratch_query'))
import region_blocks as R  # noqa: E402

BUNKER = 'underground_bunkers:underground_bunker'
WITCH = 'villagesandpillages:village_witch'
BUNKERS = 'r1229_bunkers.json'
# structure -> built in one square: step2_results.md (Tests, Rates) and step5c_results.md (L35). The first two are bound within
# 15 % there; the others swing with the biomes, so their range is wide: a value just outside it is judged by hand.
RATES = {
	'philipsruins:ancient_dungeon': (722, 978),
	'subterrestrial:deepslate_cabin': (671, 909),
	'terralith:underground/oak_cabin': (15, 110),
	'terralith:underground/witch_hut': (30, 180),
	BUNKER: (5, 75),
}
NOT_GROUND = ('_leaves', '_log', '_wood', '_stem', '_hyphae', '_mushroom_block', 'air', 'mushroom_stem', 'vine', 'bee_nest', 'cobweb', 'snow')
bad = 0


def check(ok, text):
	global bad
	bad += not ok
	print(('ok   ' if ok else 'BAD  ') + text)


def region_dir(dim):
	level = next(l.split('=', 1)[1].strip() for l in open('server.properties') if l.startswith('level-name='))
	path = os.path.join(level, 'region') if dim == 'overworld' else os.path.join(level, 'dimensions/zztest', dim, 'region')
	if not glob.glob(path + '/*.mca'): sys.exit('r1229_check: no region files in %s' % path)
	return path


def read(dim, box=None):
	for path in sorted(glob.glob(region_dir(dim) + '/*.mca')): yield from R.chunks(path, box)


def cmd_chunks(a):
	wanted, total, hit, blocks, where = set(a.block.split(',')), 0, 0, 0, []
	for d in read(a.dim, a.box):
		if not R.full(d): continue
		total += 1
		n = 0
		for sec in d.get('sections') or []:
			pal, idx = R.section_blocks(sec)
			keys = {i for i, name in enumerate(pal) if name in wanted}
			if keys: n += sum(1 for i in idx if i in keys)
		if n:
			hit += 1; blocks += n
			if len(where) < 5: where.append('%d %d' % (d['xPos'] * 16 + 8, d['zPos'] * 16 + 8))
	check(total >= 1500, '%s: %d full chunks read, wanted about 1681 (fewer: Chunky did not finish, a rig fault)' % (a.dim, total))
	check(a.min <= hit <= a.max, '%s: %d chunks with %s (%.1f of 1000, %d blocks), wanted %d to %s; first at %s'
		% (a.dim, hit, a.block, 1000 * hit / max(1, total), blocks, a.min, a.max if a.max < 10**9 else 'any', '; '.join(where) or '-'))


def cmd_census(a):
	c = json.load(open('kubejs/exported/worldgen/locate_census.json'))
	print('     square %s: center %s radius %s' % (a.label, c.get('centerChunk'), c.get('radiusChunks')))
	check(c.get('falseNegatives') == 0, 'false negatives %s, wanted 0' % c.get('falseNegatives'))
	check(not c.get('errors') and not c.get('cancelled'), 'errors %s, cancelled %s' % (c.get('errors'), c.get('cancelled')))
	check(c.get('radiusChunks') == 128, 'radius %s, wanted 128' % c.get('radiusChunks'))
	rows = {s['structure']: s for s in c['structures']}
	for name, (low, high) in RATES.items():
		s = rows.get(name)
		if s is None: check(False, '%s is not in the census' % name); continue
		check(low <= s['built'] <= high, '%s built %d, wanted %d to %d; slots %s, misses %s' % (name, s['built'], low, high, s.get('slots'), s.get('missReasons')))
	odd = set((rows.get(BUNKER) or {}).get('missReasons') or {}) - {'point', 'slot_taken', 'surface_check'}
	print('     bunker miss reasons beside point, slot_taken and surface_check: %s' % (sorted(odd) or 'none'))


def ground(d, x, z):
	"""y of the top solid block of a column that is no tree, or None."""
	hm = (d.get('Heightmaps') or {}).get('OCEAN_FLOOR')
	if not hm: return None
	y = R.unpack(hm, 9, 256)[(z & 15) * 16 + (x & 15)] + R.MIN_Y - 1
	secs = d.setdefault('_secs', {s['Y']: R.section_blocks(s) for s in d.get('sections') or []})
	while y > R.MIN_Y:
		pal, idx = secs.get(y >> 4, ([], None))
		name = pal[idx[((y & 15) * 16 + (z & 15)) * 16 + (x & 15)]] if pal else 'air'
		if not name.endswith(NOT_GROUND): return y
		y -= 1
	return None


def starts(d, name):
	s = ((d.get('structures') or {}).get('starts') or {}).get(name)
	return s if s and s.get('id') not in (None, 'INVALID') and s.get('Children') else None


def console(line):
	with open('in.fifo', 'w') as f: f.write(line + '\n')


def cmd_bunkers(a):
	box = ((a.cx - a.r) * 16, (a.cz - a.r) * 16, (a.cx + a.r) * 16 + 15, (a.cz + a.r) * 16 + 15)
	found = {}
	for d in read('overworld', box):
		s = starts(d, BUNKER)
		if not s: continue
		bb = s['Children'][0]['BB']
		x, z = (bb[0] + bb[3]) // 2, (bb[2] + bb[5]) // 2
		found[(x >> 4, z >> 4)] = (x, z, bb[1], bb[4])
	if not found: check(False, 'no bunker start saved in this square (census not run here, or save-all missing)'); return
	todo = sorted(found)[:240]
	# a few at a time: every one brings hundreds of half made chunks around it, and 20 at once filled a 6 GB heap
	heights, end = {}, time.time() + a.secs
	for first in range(0, len(todo), 4):
		group = todo[first:first + 4]
		for cx, cz in group: console('forceload add %d %d' % (cx * 16, cz * 16))
		while any(k not in heights for k in group) and time.time() < end:
			time.sleep(10)
			console('save-all flush')
			time.sleep(8)
			for path in {os.path.join(region_dir('overworld'), 'r.%d.%d.mca' % (cx >> 5, cz >> 5)) for cx, cz in group if (cx, cz) not in heights}:
				for d in R.chunks(path):
					key = (d['xPos'], d['zPos'])
					if key in found and key not in heights and R.full(d):
						x, z = found[key][:2]
						y = ground(d, x, z)
						if y is not None: heights[key] = y
		for cx, cz in group: console('forceload remove %d %d' % (cx * 16, cz * 16))
		time.sleep(10)
	check(len(heights) == len(todo), '%d of %d bunker chunks became full in %d s' % (len(heights), len(todo), a.secs))
	rows = [(found[k][0], found[k][1], heights[k], found[k][3]) for k in sorted(heights)]
	for x, z, y, top in rows: print('     bunker %d %d ground y %d, first piece up to y %d' % (x, z, y, top))
	try: old = [tuple(r) for r in json.load(open(BUNKERS))]
	except OSError: old = []
	json.dump(sorted(set(old) | set(rows)), open(BUNKERS, 'w'))
	# the rule reads the ground before trees, caves and structures; 3 blocks of slack for what grows or is dug later
	low = [r for r in rows if r[2] < 60]
	check(not low, '%d of %d under ground below y 63 %s' % (len(low), len(rows), low))


def cmd_bunkers_sum(a):
	rows = json.load(open(BUNKERS))
	high = sum(1 for r in rows if r[2] >= 98)
	share = high / max(1, len(rows))
	print('     ground heights %s' % sorted(r[2] for r in rows))
	check(len(rows) >= 10, '%d bunkers read, wanted 10 or more for a share' % len(rows))
	check(share >= 0.45, '%d of %d (%.0f %%) under ground at y 100 or higher, wanted about 75 %% (71 to 94 by land, less in all-lowland squares)' % (high, len(rows), 100 * share))
	check(high < len(rows) or len(rows) < 12, 'some bunkers under lower dry ground')


def cmd_hills(a):
	near, villages, bodies = {}, {}, []
	for d in read(a.dim):
		s = starts(d, WITCH)
		if s: villages[(d['xPos'], d['zPos'])] = [c['BB'] for c in s['Children']]
	check(len(villages) >= 2, '%d witch villages in %s' % (len(villages), a.dim))
	for boxes in villages.values():
		for x0, _, z0, x1, _, z1 in boxes:
			bodies.append((x0, z0, x1, z1))
			for x in range(x0 - 12, x1 + 13):
				for z in range(z0 - 12, z1 + 13): near[(x, z)] = True
	inside = {(x, z) for x0, z0, x1, z1 in bodies for x in range(x0, x1 + 1) for z in range(z0, z1 + 1)}
	cols = set(near) - inside
	want = {(x >> 4, z >> 4) for x, z in cols}
	maps = []
	for dim in (a.dim, a.reference):
		maps.append({(d['xPos'], d['zPos']): d for d in read(dim) if (d['xPos'], d['zPos']) in want and R.full(d)})
	drops = []
	for x, z in cols:
		key = (x >> 4, z >> 4)
		if key not in maps[0] or key not in maps[1]: continue
		before, now = ground(maps[1][key], x, z), ground(maps[0][key], x, z)
		if before is not None and now is not None and before >= 72: drops.append((before - now, x, z, before, now))
	lowered = [d for d in drops if d[0] >= 3]
	check(len(drops) >= 200, '%d columns beside the villages have ground at y 72 or higher, wanted 200 (fewer: flat land, take other origins; not a failure of the villages)' % len(drops))
	if not drops: return
	to_floor = sum(1 for d in drops if d[4] <= 69)
	print('     median drop %s, columns cut to y 69 or lower: %d' % (statistics.median(d[0] for d in drops), to_floor))
	for d in sorted(lowered, reverse=True)[:5]: print('     lowered by %d at %d %d: y %d -> %d' % d)
	check(len(lowered) <= 0.08 * len(drops), '%d of %d hill columns (%.1f %%) are 3 or more blocks lower than without a village, wanted 8 %% at most (carved: nearly all)'
		% (len(lowered), len(drops), 100 * len(lowered) / len(drops)))


def cmd_reach(a):
	text = open('logs/latest.log', encoding='utf-8', errors='replace').read()
	at = text.rfind(a.marker)
	if at < 0: sys.exit('r1229_check: no "%s" in the log' % a.marker)
	rows = re.findall(r'verb=player name=%s dim=\S+ x=(-?[\d.]+) y=(-?[\d.]+) z=(-?[\d.]+)' % re.escape(a.bot), text[at:])
	far = [max(abs(float(x) - a.x), abs(float(z) - a.z)) for x, _, z in rows]
	print('     %s: farthest to a side %s' % (a.marker, [round(f, 1) for f in far]))
	check(len(far) >= 10, '%d landings read, wanted 10' % len(far))
	check(all(f <= a.limit + 1 for f in far), 'all within %d blocks to each side' % a.limit)
	check(sum(f > 0.6 for f in far) >= 8, '%d of %d moved' % (sum(f > 0.6 for f in far), len(far)))
	check(any(f > a.far for f in far), 'at least one farther than %d' % a.far)


p = argparse.ArgumentParser()
sub = p.add_subparsers(dest='mode', required=True)
q = sub.add_parser('chunks'); q.add_argument('dim'); q.add_argument('block'); q.add_argument('min', type=int)
q.add_argument('max', type=int, nargs='?', default=10**9); q.add_argument('--box', type=int, nargs=4); q.set_defaults(run=cmd_chunks)
q = sub.add_parser('census'); q.add_argument('label'); q.set_defaults(run=cmd_census)
q = sub.add_parser('bunkers'); q.add_argument('cx', type=int); q.add_argument('cz', type=int); q.add_argument('r', type=int)
q.add_argument('--secs', type=int, default=600); q.set_defaults(run=cmd_bunkers)
q = sub.add_parser('bunkers-sum'); q.set_defaults(run=cmd_bunkers_sum)
q = sub.add_parser('hills'); q.add_argument('dim'); q.add_argument('reference'); q.set_defaults(run=cmd_hills)
q = sub.add_parser('reach'); q.add_argument('bot'); q.add_argument('marker'); q.add_argument('x', type=float); q.add_argument('z', type=float)
q.add_argument('limit', type=int); q.add_argument('far', type=int); q.set_defaults(run=cmd_reach)
args = p.parse_args()
args.run(args)
sys.exit(1 if bad else 0)
