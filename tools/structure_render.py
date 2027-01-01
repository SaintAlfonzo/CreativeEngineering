#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Isometric pictures and block lists of structures, straight from the mod jars (no game).

  python3 tools/structure_render.py structure <id> [<id> ...] [--seed N] [--ground BLOCK] [--biome KIND]
  python3 tools/structure_render.py pieces <name> <template prefix> [<template prefix> ...]
  python3 tools/structure_render.py blocks <file stem> <id> [<id> ...]
  python3 tools/structure_render.py compare <file stem> <id> [<id> ...] [--ground BLOCK] [--biome KIND] [--cols N] [--dry]
  python3 tools/structure_render.py vanilla <Mojang's server jar>

structure  one example of each worldgen structure: jigsaw structures are put together from their pools on flat ground
           as the game does (rotation, depth, collision), from two opposite corners. Names of `pieces` work too.
pieces     every template under the prefixes on one sheet, in one common scale.
compare    one example of each structure, one view, all in one scale on one sheet.
vanilla    vanilla's villages, outpost and bastions are code in 1.19.2: writes their pools as files into the ignored
           folder tools/.world_map/vanilla with the jar's own data generator, once per computer. Without them these
           structures cannot be drawn.
blocks     CSV: every block of every piece the structure can use, with counts and whether the pack has it.

Output: feature_writeup/renders/structures/. Data and art are read as the game sees them: resource packs, kubejs
overrides, mod jars, vanilla (tools/render_recipe.py). Rule processors (street patterns, aged walls) are applied, as on the ground block. Not drawn: entities, other processors,
features inside pools (trees); chests, beds, signs, banners and skulls are plain boxes. Glassy white blocks belong to
mods the pack does not have: they are air in the game.
"""
import argparse, csv, gzip, io, json, math, random, re, shutil, struct, subprocess, sys, tempfile
from collections import Counter
from functools import lru_cache
from multiprocessing import Pool
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, str(Path(__file__).resolve().parent))
import render_recipe as R  # noqa: E402

OUT = R.ROOT / 'feature_writeup' / 'renders' / 'structures'
AIR = {'minecraft:air', 'minecraft:cave_air', 'minecraft:void_air', 'minecraft:structure_void', 'minecraft:structure_block',
	'minecraft:barrier', 'minecraft:light'}
TINT = {'plains': (145, 189, 89), 'swamp': (106, 112, 57), 'jungle': (89, 201, 60), 'badlands': (144, 129, 77),
	'snowy': (128, 180, 151), 'desert': (191, 183, 85), 'forest': (121, 192, 90), 'savanna': (191, 183, 85)}
WATER = {'swamp': (97, 123, 100)}
GHOST = 'minecraft:block/white_stained_glass'  # blocks of mods the pack does not have: air in the game
BACK = (236, 238, 240)
VANILLA = R.ROOT / 'tools' / '.world_map' / 'vanilla'  # not tracked: Mojang's data


# ── data ─────────────────────────────────────────────────────────────────────

def split(rid):
	return tuple(rid.split(':', 1)) if ':' in rid else ('minecraft', rid)


def full(rid):
	return ':'.join(split(rid))


@lru_cache(maxsize=None)
def data(kind, rid):
	ns, p = split(rid)
	b, _ = R.asset(f'data/{ns}/{kind}/{p}.json')
	if b is None and ns == 'minecraft' and (f := VANILLA / kind / f'{p}.json').exists():
		b = f.read_bytes()
	return R.P.loads_lenient(b.decode('utf-8', 'replace')) if b else None


def nbt(b):
	if b[:2] == b'\x1f\x8b':
		b = gzip.decompress(b)
	f = io.BytesIO(b)

	def num(fmt, n):
		return struct.unpack('>' + fmt, f.read(n))[0]

	def text():
		return f.read(num('H', 2)).decode('utf-8', 'replace')

	def val(t):
		if t in (1, 2, 3, 4, 5, 6):
			return num('bhiqfd'[t - 1], (1, 2, 4, 8, 4, 8)[t - 1])
		if t == 7:
			return f.read(num('i', 4))
		if t == 8:
			return text()
		if t == 9:
			k, n = num('b', 1), num('i', 4)
			return [val(k) for _ in range(n)]
		if t == 10:
			d = {}
			while (k := num('b', 1)):
				key = text()
				d[key] = val(k)
			return d
		n = num('i', 4)
		return list(struct.unpack(f'>{n}{"i" if t == 11 else "q"}', f.read(n * (4 if t == 11 else 8))))
	num('b', 1), text()
	return val(10)


def state_text(s):
	"""'minecraft:oak_log[axis=y]' -> (name, props)"""
	m = re.match(r'([^\[]+)(?:\[(.*)\])?$', s)
	return full(m[1]), tuple(sorted(tuple(kv.split('=')) for kv in (m[2] or '').split(',') if '=' in kv))


@lru_cache(maxsize=None)
def template(rid):
	"""(size, [(pos, (name, props), nbt)]) or None"""
	ns, p = split(rid)
	b, _ = R.asset(f'data/{ns}/structures/{p}.nbt')
	if b is None:
		R.note(f'missing template {rid}')
		return None
	t = nbt(b)
	pal = t.get('palette') or (t.get('palettes') or [[]])[0]
	pal = [(full(e['Name']), tuple(sorted((e.get('Properties') or {}).items()))) for e in pal]
	return tuple(t['size']), [(tuple(v['pos']), pal[v['state']], v.get('nbt')) for v in t['blocks']]


def templates(prefix):
	ns, p = split(prefix)
	head = f'data/{ns}/structures/{p}'
	names = {n for s in R.sources() if s.names for n in s.names if n.startswith(head) and n.endswith('.nbt')}
	d = R.ROOT / 'kubejs' / 'data' / ns / 'structures'
	names |= {f'data/{ns}/structures/{f.relative_to(d).as_posix()}' for f in d.rglob('*.nbt')} if d.is_dir() else set()
	return sorted(f'{ns}:{n[len(f"data/{ns}/structures/"):-4]}' for n in names if n.startswith(head))


# ── rotation (clockwise quarter turns seen from above) ───────────────────────

DIRS = ['north', 'east', 'south', 'west']
STEP = {'north': (0, 0, -1), 'south': (0, 0, 1), 'west': (-1, 0, 0), 'east': (1, 0, 0), 'up': (0, 1, 0), 'down': (0, -1, 0)}


def turn(d, r):
	return DIRS[(DIRS.index(d) + r) % 4] if d in DIRS else d


def rot_pos(p, size, r):
	x, y, z = p
	sx, _, sz = size
	return [(x, y, z), (sz - 1 - z, y, x), (sx - 1 - x, y, sz - 1 - z), (z, y, sx - 1 - x)][r]


@lru_cache(maxsize=None)
def rot_state(st, r):
	if not r:
		return st
	name, props = st
	p = dict(props)
	q = dict(p)
	for k in DIRS:
		if k in p:
			q[turn(k, r)] = p[k]
	for k in ('facing', 'horizontal_facing'):
		if k in p:
			q[k] = turn(p[k], r)
	if p.get('axis') in ('x', 'z') and r % 2:
		q['axis'] = 'z' if p['axis'] == 'x' else 'x'
	if 'orientation' in p:
		a, b = p['orientation'].split('_', 1)
		q['orientation'] = f'{turn(a, r)}_{turn(b, r)}'
	if (p.get('rotation') or '').isdigit():
		q['rotation'] = str((int(p['rotation']) + 4 * r) % 16)
	return name, tuple(sorted(q.items()))


# ── jigsaw assembly on flat ground (first free height 1, ground block at 0) ──

def elements(pool):
	j = data('worldgen/template_pool', pool)
	if j is None:
		if pool != 'minecraft:empty':
			R.note(f'missing pool {pool}')
		return [], 'minecraft:empty'
	return [(e['element'], e.get('weight', 1)) for e in j['elements']], full(j.get('fallback', 'minecraft:empty'))


def locations(el):
	t = el['element_type'].split(':')[-1]
	if t == 'list_pool_element':
		return [x for e in el['elements'] for x in locations(e)]
	return [full(el['location'])] if 'location' in el and isinstance(el['location'], str) else []


@lru_cache(maxsize=None)
def tallest(pool):
	"""Height of the tallest piece in the pool and its fallback."""
	out = 0
	for p in (pool, elements(pool)[1]):
		out = max([out] + [template(l)[0][1] for e, _ in elements(p)[0] for l in locations(e) if template(l)])
	return out


@lru_cache(maxsize=None)
def jigsaws(loc, r):
	t = template(loc)
	out = []
	for p, st, n in (t[1] if t else []):
		if st[0] == 'minecraft:jigsaw' and n:
			front, top = dict(rot_state(st, r)[1]).get('orientation', 'north_up').split('_', 1)
			out.append((rot_pos(p, t[0], r), front, top, n))
	return out


def assemble(sid, rnd, plan=None):
	"""[(pool element, template, box, rotation, room)], piece by piece as the game does. A `plan` (tools/structure_paths.py)
	replaces the game's blind choice: it says how far and how deep to build, picks one of all pieces that fit, and goes
	over the pieces again for the next step (streets, street ends, houses)."""
	j = data('worldgen/structure', sid)
	if j is None:
		sys.exit(f'no worldgen structure {sid}')
	if 'start_pool' not in j:
		sys.exit(f'{sid}: type {j.get("type")} is built by code, not from pools')
	big, depth, hack = j.get('max_distance_from_center', 80), j.get('size', 7), j.get('use_expansion_hack', False)
	if plan:
		big, depth = plan.reach, plan.depth

	def pick(pool):
		els, _ = elements(full(pool))
		els = [e for e, w in els for _ in range(w)]
		rnd.shuffle(els)
		return els

	def box(loc, r, at):
		s = template(loc)[0]
		s = (s[2], s[1], s[0]) if r % 2 else s
		return tuple(at) + tuple(at[i] + s[i] for i in range(3))

	def grown(b, loc, r):
		"""use_expansion_hack: a low piece's box grows to the tallest piece its inner jigsaws can hold (houses on a street)"""
		if not hack or b[4] - b[1] > 16:
			return b
		e = 0
		for p, front, _, n in jigsaws(loc, r):
			to = tuple(b[i] + p[i] + STEP[front][i] for i in range(3))
			if all(b[i] <= to[i] < b[i + 3] for i in range(3)):
				e = max(e, tallest(full(n.get('pool', 'minecraft:empty'))))
		return b[:4] + (max(b[4], b[1] + e + 2),) + b[5:] if e else b

	def hits(a, b):
		return all(a[i] < b[i + 3] and b[i] < a[i + 3] for i in range(3))

	def within(a, b):
		return all(a[i] >= b[i] and a[i + 3] <= b[i + 3] for i in range(3))

	start = next((e for e in pick(j['start_pool']) if locations(e) and template(locations(e)[0])), None)
	if start is None:
		sys.exit(f'{sid}: empty start pool')
	loc, r = locations(start)[0], rnd.randrange(4)
	b = box(loc, r, (0, 0, 0))
	if plan:  # the middle of the first piece on the start point
		b = box(loc, r, (-((b[3]) // 2), 0, -((b[5]) // 2)))
	world = [(-big, -999, -big, big, 999, big), [b]]
	pieces = [(start, loc, b, r, world)]
	if plan:
		plan.first(pieces[0])
	queue, seen, out = [(pieces[0], 0)], 0, pieces
	while True:
		while seen < len(queue):
			if plan:
				queue[seen:] = plan.order(queue[seen:])
			(el, loc, b, r, room), d = queue[seen]
			seen += 1
			rigid = el.get('projection', 'rigid') == 'rigid'
			inner = [b, []]
			js = list(jigsaws(loc, r))
			rnd.shuffle(js)
			for p, front, top, n in js:
				at = tuple(b[i] + p[i] for i in range(3))
				to = tuple(at[i] + STEP[front][i] for i in range(3))
				ctx = inner if all(b[i] <= to[i] < b[i + 3] for i in range(3)) else room
				pool = full(n.get('pool', 'minecraft:empty'))
				cand = (pick(pool) if d != depth else []) + pick(elements(pool)[1])
				done, fits = False, []
				if plan:
					cand = plan.wanted(cand, pool, d)
				for ce in cand:
					if ce['element_type'].endswith(('empty_pool_element', 'feature_pool_element')):
						break
					if not locations(ce) or not template(locations(ce)[0]):
						continue
					cl, crig = locations(ce)[0], ce.get('projection', 'rigid') == 'rigid'
					for cr in rnd.sample(range(4), 4):
						cj = list(jigsaws(cl, cr))
						rnd.shuffle(cj)
						for cp, cf, ct, cn in cj:
							back = tuple(-v for v in STEP[front])
							if STEP[cf] != back or n.get('target') != cn.get('name') or (n.get('joint') == 'aligned' and top != ct):
								continue
							y = to[1] - cp[1] if rigid and crig else 1 - cp[1]
							cb = grown(box(cl, cr, (to[0] - cp[0], y, to[2] - cp[2])), cl, cr)
							if not within(cb, ctx[0]) or any(hits(cb, o) for o in ctx[1]):
								continue
							if plan:
								fits.append((ce, cl, cb, cr))
								continue
							ctx[1].append(cb)
							pc = (ce, cl, cb, cr, ctx)
							pieces.append(pc)
							if d + 1 <= depth:
								queue.append((pc, d + 1))
							done = True
							break
						if done:
							break
					if done:
						break
				if fits and (best := plan.pick(fits, at, d)):
					ctx[1].append(best[2])
					pieces.append((*best, ctx))
					if d + 1 <= depth:
						queue.append((pieces[-1], d + 1))
		if not plan or not (pieces := plan.next(pieces)):
			break
		queue, seen, out = [(q, 0) for q in pieces], 0, pieces
	return out if plan else pieces


@lru_cache(maxsize=None)
def rules(ref):
	"""[[(block, chance, block of the world or None, (name, props))]]: the rule processors of a list, given as its id or as JSON text"""
	d = json.loads(ref) if ref[:1] in '{[' else data('worldgen/processor_list', ref)
	out = []
	for q in (d if isinstance(d, list) else (d or {}).get('processors', [])):
		if q.get('processor_type', '').split(':')[-1] != 'rule':
			continue
		l = []
		for u in q['rules']:
			i, w = u['input_predicate'], u['location_predicate']
			if 'position_predicate' in u and not u['position_predicate'].get('predicate_type', '').endswith('always_true') or 'tag' in i or 'tag' in w:
				continue
			st = u['output_state']
			l.append((full(i['block']) if 'block' in i else full(i['block_state']['Name']) if 'block_state' in i else None, i.get('probability', 1),
				full(w['block']) if 'block' in w else None, (full(st['Name']), tuple(sorted((k.lower(), str(v).lower()) for k, v in (st.get('Properties') or {}).items())))))
		out.append(l)
	return out


def processed(st, lists, world, rnd):
	"""The block after the rule processors; in each list the first rule that fits decides, as in the game."""
	for l in lists:
		for block, chance, where, new in l:
			if block in (None, st[0]) and where in (None, world) and (chance >= 1 or rnd.random() < chance):
				st = new
				break
	return st


def place(loc, at, r, into, flat=False, lists=(), rnd=None, soil='minecraft:grass_block'):
	size, blocks = template(loc)
	for p, st, n in blocks:
		if st[0] == 'minecraft:jigsaw':
			st = state_text((n or {}).get('final_state', 'minecraft:air'))
		if st[0] == 'minecraft:structure_void':
			continue
		q = rot_pos(p, size, r)
		c = (at[0] + q[0], p[1] if flat else at[1] + q[1], at[2] + q[2])
		if lists:
			st = processed(st, lists, soil if flat or c[1] <= 0 else 'minecraft:air', rnd)
		if st[0] in AIR:
			into.pop(c, None)
		else:
			into[c] = rot_state(st, r)


def lists_of(el, loc):
	"""Rule processors of a pool element (of the part with this template in a list element)."""
	for e in el.get('elements', []):
		if loc in locations(e):
			return lists_of(e, loc)
	p = el.get('processors', 'minecraft:empty')
	return rules(p if isinstance(p, str) else json.dumps(p))


def build(sid, seed, soil='minecraft:grass_block'):
	if sid.startswith('template:'):
		into = {}
		place(sid[9:], (0, 0, 0), 0, into)
		return into, 1
	pieces, into, rnd = assemble(sid, random.Random(seed)), {}, random.Random(seed + 1)
	for el, _, b, r, _ in pieces:
		for loc in locations(el):
			if template(loc):
				place(loc, b[:3], r, into, el.get('projection') == 'terrain_matching', lists_of(el, loc), rnd, soil)
	return into, len(pieces)


# ── block sprites ────────────────────────────────────────────────────────────

FACE = {  # corner of u0 v0, of u1 v0, of u0 v1 (indices into from/to per axis), default uv
	'up': ((0, 1, 0), (1, 1, 0), (0, 1, 1)), 'down': ((0, 0, 1), (1, 0, 1), (0, 0, 0)),
	'north': ((1, 1, 0), (0, 1, 0), (1, 0, 0)), 'south': ((0, 1, 1), (1, 1, 1), (0, 0, 1)),
	'west': ((0, 1, 0), (0, 1, 1), (0, 0, 0)), 'east': ((1, 1, 1), (1, 1, 0), (1, 0, 1))}


def default_uv(f, a, b):
	(x1, y1, z1), (x2, y2, z2) = a, b
	return {'up': (x1, z1, x2, z2), 'down': (x1, 16 - z2, x2, 16 - z1), 'north': (16 - x2, 16 - y2, 16 - x1, 16 - y1),
		'south': (x1, 16 - y2, x2, 16 - y1), 'west': (z1, 16 - y2, z2, 16 - y1), 'east': (16 - z2, 16 - y2, 16 - z1, 16 - y1)}[f]


def spin(p, axis, deg, o=(8, 8, 8)):
	a = math.radians(deg)
	c, s = math.cos(a), math.sin(a)
	x, y, z = (p[i] - o[i] for i in range(3))
	x, y, z = {'x': (x, y * c - z * s, y * s + z * c), 'y': (x * c + z * s, y, -x * s + z * c), 'z': (x * c - y * s, x * s + y * c, z)}[axis]
	return x + o[0], y + o[1], z + o[2]


def simple(a, b, tex, tint=None):
	fs = {f: {'texture': tex, **({'tintindex': 0} if tint else {})} for f in FACE}
	return {'from': a, 'to': b, 'faces': fs}


def stand_in(name, props):
	"""Boxes for blocks that the game draws with an entity renderer."""
	n = split(name)[1]
	color = next((c for c in ('light_blue', 'light_gray', 'white', 'orange', 'magenta', 'yellow', 'lime', 'pink', 'gray', 'cyan', 'purple',
		'blue', 'brown', 'green', 'red', 'black') if n.startswith(c + '_')), None)
	if name in ('minecraft:water', 'minecraft:flowing_water'):
		return [simple((0, 0, 0), (16, 14, 16), 'minecraft:block/water_still', True)]
	if name == 'minecraft:lava':
		return [simple((0, 0, 0), (16, 14, 16), 'minecraft:block/lava_still')]
	if n.endswith('chest'):
		return [simple((1, 0, 1), (15, 14, 15), 'minecraft:block/' + ('obsidian' if 'ender' in n else 'barrel_side'))]
	if n.endswith('_bed'):
		return [simple((0, 3, 0), (16, 9, 16), f'minecraft:block/{color or "red"}_wool')]
	if n.endswith('banner'):
		return [simple((2, 0, 7), (14, 28, 9), f'minecraft:block/{color or "white"}_wool')]
	if n.endswith('sign'):
		return [simple((0, 6, 7), (16, 14, 9), 'minecraft:block/oak_planks')]
	if n.endswith(('_skull', '_head')):
		return [simple((4, 0, 4), (12, 8, 12), 'minecraft:block/bone_block_side')]
	if n.endswith('shulker_box'):
		return [simple((0, 0, 0), (16, 16, 16), f'minecraft:block/{n}')]
	return None


def when(cond, p):
	if 'OR' in cond:
		return any(when(c, p) for c in cond['OR'])
	if 'AND' in cond:
		return all(when(c, p) for c in cond['AND'])
	return all(p.get(k, 'false') in str(v).lower().split('|') for k, v in cond.items())


@lru_cache(maxsize=None)
def blockstate(name):
	ns, p = split(name)
	b, _ = R.asset(f'assets/{ns}/blockstates/{p}.json')
	try:
		return R.P.loads_lenient(b.decode('utf-8', 'replace')) if b else None
	except ValueError:
		return None


def variants(name, props):
	j, p = blockstate(name), dict(props)
	if not j:
		return []
	out = []
	if 'multipart' in j:
		for part in j['multipart']:
			if 'when' not in part or when(part['when'], p):
				a = part['apply']
				out.append(a[0] if isinstance(a, list) else a)
		return out
	best = None
	for k, a in (j.get('variants') or {}).items():
		kv = [x.split('=') for x in k.split(',') if '=' in x]
		miss = sum(p.get(x[0]) != x[1] for x in kv)
		if best is None or miss < best[0]:
			best = (miss, a)
	return [best[1][0] if isinstance(best[1], list) else best[1]] if best else []


class Look:
	"""Sprites of one picture: view corner, pixel size, tint."""

	def __init__(self, px, biome, view):
		self.px, self.biome, self.view = px, biome, view
		self.k = px / 16  # px: half the width of a block
		self.cache = {}

	def quads(self, st):
		name, props = st
		box = stand_in(name, props) or (None if blockstate(name) else [simple((0, 0, 0), (16, 16, 16), GHOST)])
		out = []
		if box:
			turned = {'facing': dict(props).get('facing')}
			y = 90 if turned['facing'] in ('east', 'west') else 0
			return [q for e in box for q in self.element(e, {}, 0, y)]
		for v in variants(name, props):
			tex, els, _, _, _ = R.load_model(v.get('model', ''))
			if els is None:
				t = R.resolve_tex(tex, '#particle') or next((R.resolve_tex(tex, x) for x in tex.values() if R.resolve_tex(tex, x)), None)
				els = [simple((0, 0, 0), (16, 16, 16), t)] if t else []
			for e in els:
				out += self.element(e, tex, v.get('x', 0), v.get('y', 0))
		return out

	def element(self, e, tex, rx, ry):
		a, b = e['from'], e['to']
		er = e.get('rotation') or {}
		out = []
		for f, d in (e.get('faces') or {}).items():
			t = R.resolve_tex(tex, d.get('texture', '')) if f in FACE else None
			if not t:
				continue
			ps = []
			for c in FACE[f]:
				p = tuple((a, b)[c[i]][i] for i in range(3))
				if er.get('angle'):
					p = spin(p, er['axis'], er['angle'], er.get('origin', (8, 8, 8)))
				p = spin(spin(p, 'x', -rx), 'y', -ry)
				if self.view:
					p = (16 - p[0], p[1], 16 - p[2])
				ps.append(p)
			out.append((ps, t, d.get('uv') or default_uv(f, a, b), d.get('rotation', 0), 'tintindex' in d))
		return out

	def scr(self, p):
		"""Block pixels (0..16) -> picture pixels; the viewer stands at +x +y +z."""
		return ((p[0] - p[2]) * self.k, (p[0] + p[2]) * self.k / 2 - p[1] * self.k * 1.22)

	def tint(self, name):
		if 'water' in name:
			return WATER.get(self.biome, (63, 118, 228))
		if 'birch_leaves' in name:
			return 128, 167, 85
		if 'spruce_leaves' in name:
			return 97, 153, 97
		if split(name)[1] in ('redstone_wire',):
			return 160, 0, 0
		c = TINT.get(self.biome, TINT['plains'])
		return tuple(int(v * .82) for v in c) if 'leaves' in name or 'vine' in name else c

	def sprite(self, st):
		"""(picture, x, y of the block origin inside it, hides what is behind it)"""
		if st in self.cache:
			return self.cache[st]
		s = 3
		pad, w = self.px * 2, self.px * 6
		im = Image.new('RGBA', (w * s, w * s))
		cx, cy = (self.px + pad) * s, (int(self.px * 1.22) + pad + self.px) * s
		qs = []
		for ps, t, uv, ur, ti in self.quads(st):
			o, u, v = ps
			e1, e2 = [u[i] - o[i] for i in range(3)], [v[i] - o[i] for i in range(3)]
			n = (e2[1] * e1[2] - e2[2] * e1[1], e2[2] * e1[0] - e2[0] * e1[2], e2[0] * e1[1] - e2[1] * e1[0])
			ln = math.sqrt(sum(c * c for c in n)) or 1
			n = [c / ln for c in n]
			if n[0] + n[1] + n[2] <= 1e-3:
				continue
			mid = [o[i] + (e1[i] + e2[i]) / 2 for i in range(3)]
			qs.append((sum(mid), ps, t, uv, ur, ti, min(1, .6 * n[0] ** 2 + n[1] ** 2 + .8 * n[2] ** 2)))
		solid = [0, 0, 0]
		for _, ps, t, uv, ur, ti, shade in sorted(qs, key=lambda q: q[0]):
			tx = R.texture(t)
			q = tx.width / 16
			u1, v1, u2, v2 = (c * q for c in uv)
			crop = tx.crop((int(min(u1, u2)), int(min(v1, v2)), max(int(min(u1, u2)) + 1, math.ceil(max(u1, u2))), max(int(min(v1, v2)) + 1, math.ceil(max(v1, v2)))))
			if u2 < u1:
				crop = crop.transpose(Image.FLIP_LEFT_RIGHT)
			if v2 < v1:
				crop = crop.transpose(Image.FLIP_TOP_BOTTOM)
			if ur:
				crop = crop.transpose({90: Image.ROTATE_270, 180: Image.ROTATE_180, 270: Image.ROTATE_90}[ur])
			tc = self.tint(st[0]) if ti else (255, 255, 255)
			ch = crop.split()
			crop = Image.merge('RGBA', [c.point(lambda v, m=shade * tc[i] / 255: int(v * m)) for i, c in enumerate(ch[:3])] + [ch[3]])
			P0, PU, PV = (tuple(c * s + d for c, d in zip(self.scr(p), (cx, cy))) for p in ps)
			ax, ay, bx, by = PU[0] - P0[0], PU[1] - P0[1], PV[0] - P0[0], PV[1] - P0[1]
			det = ax * by - ay * bx
			if abs(det) < 1e-6:
				continue
			cw, chh = crop.size
			ia, ib, ic, id_ = by / det, -bx / det, -ay / det, ax / det
			layer = crop.transform(im.size, Image.AFFINE, (ia * cw, ib * cw, -(ia * P0[0] + ib * P0[1]) * cw, ic * chh, id_ * chh,
				-(ic * P0[0] + id_ * P0[1]) * chh), resample=Image.NEAREST)
			mask = Image.new('L', im.size)
			ImageDraw.Draw(mask).polygon([P0, PU, (PU[0] + bx, PU[1] + by), PV], fill=255)
			layer.putalpha(R.ImageChops.multiply(layer.split()[3], mask))
			im.alpha_composite(layer)
			o, u, v = ps
			if all(abs(sum((u[i] - o[i], v[i] - o[i])) - (0 if i == a else 16 * (1 if sum((u[i] - o[i], v[i] - o[i])) > 0 else -1))) < .01 for a in [min(range(3), key=lambda i: abs(u[i] - o[i]) + abs(v[i] - o[i]))] for i in range(3)) and crop.getextrema()[3][0] > 250:
				a = min(range(3), key=lambda i: abs(u[i] - o[i]) + abs(v[i] - o[i]))
				solid[a] |= o[a] > 15.9
		im = im.resize((w, w), Image.BOX)
		self.cache[st] = (im, cx // s, cy // s, all(solid)) if qs else None
		return self.cache[st]


def draw(blocks, look):
	"""Painter's order from the far corner; blocks behind three full blocks are left out."""
	if look.view:
		blocks = {(-x, y, -z): st for (x, y, z), st in blocks.items()}
	full_ = {p for p, st in blocks.items() if (s := look.sprite(st)) and s[3]}
	vis = [p for p in blocks if not ((p[0] + 1, p[1], p[2]) in full_ and (p[0], p[1] + 1, p[2]) in full_ and (p[0], p[1], p[2] + 1) in full_)]
	if not vis:
		return Image.new('RGBA', (10, 10))
	pos = {p: look.scr([c * 16 for c in p]) for p in vis}
	m = look.px * 3
	x0, y0 = min(v[0] for v in pos.values()) - m, min(v[1] for v in pos.values()) - m
	im = Image.new('RGBA', (int(max(v[0] for v in pos.values()) - x0 + 2 * m), int(max(v[1] for v in pos.values()) - y0 + 2 * m)))
	wet = 'minecraft:water'
	for p in sorted(vis, key=lambda p: (sum(p), p[1])):
		s = look.sprite(blocks[p])
		if s is None or (blocks[p][0] == wet and blocks.get((p[0], p[1] + 1, p[2]), ('',))[0] == wet):
			continue
		x, y = int(pos[p][0] - x0 - s[1]), int(pos[p][1] - y0 - s[2])
		w = s[0].width
		sx, sy = max(0, -x), max(0, -y)
		if sx or sy or x + w > im.width or y + w > im.height:
			im.alpha_composite(s[0].crop((sx, sy, min(w, im.width - x), min(w, im.height - y))), (max(0, x), max(0, y)))
		else:
			im.alpha_composite(s[0], (x, y))
	return im.crop(im.getbbox() or (0, 0, 1, 1))


# ── pictures and lists ───────────────────────────────────────────────────────

def font(n):
	for f in ('DejaVuSans.ttf', 'LiberationSans-Regular.ttf'):
		try:
			return ImageFont.truetype(f, n)
		except OSError:
			pass
	return ImageFont.load_default()


def extent(blocks):
	return [max(p[i] for p in blocks) - min(p[i] for p in blocks) + 1 for i in range(3)]


def ground(blocks, st, margin=5):
	"""Flat ground under the structure and a few blocks around it."""
	foot = {(p[0], p[2]) for p in blocks}
	near = [(dx, dz) for dx in range(-margin, margin + 1) for dz in range(-margin, margin + 1) if dx * dx + dz * dz <= margin * margin + 1]
	out = {(x + dx, 0, z + dz): st for x, z in foot for dx, dz in near}
	out.update(blocks)
	return out


def pixels(blocks, want=None):
	if want:
		return want
	e = extent(blocks)
	return max(5, min(16, int(1700 / (e[0] + e[2]))))


def sheet(cells, title, out, cols=None):
	"""cells: [(picture, caption)]"""
	f, g = font(15), font(22)
	cols = cols or min(len(cells), 6)
	rows = [cells[i:i + cols] for i in range(0, len(cells), cols)]
	cw = max(max(c[0].width for c in cells), max(int(f.getlength(c[1])) for c in cells)) + 24
	hs = [max(c[0].height for c in r) + 44 for r in rows]
	im = Image.new('RGB', (max(cw * cols, int(g.getlength(title)) + 40), sum(hs) + 50), BACK)
	d = ImageDraw.Draw(im)
	d.text((16, 12), title, fill=(20, 20, 20), font=g)
	y = 50
	for r, h in zip(rows, hs):
		for i, (p, cap) in enumerate(r):
			im.paste(p, (i * cw + (cw - p.width) // 2, y + h - 34 - p.height), p)
			d.text((i * cw + (cw - f.getlength(cap)) / 2, y + h - 28), cap, fill=(40, 40, 40), font=f)
		y += h
	out.parent.mkdir(parents=True, exist_ok=True)
	im.save(out, optimize=True)
	print(f'{out.relative_to(R.ROOT)} {im.width}x{im.height}')


def safe(sid):
	return re.sub(r'[^a-z0-9_]+', '_', sid.split(':', 1)[1] if sid.startswith('template:') else split(sid)[1])


def pools_of(sid):
	"""every template the structure can use"""
	if sid.startswith('template:'):
		return [sid[9:]]
	todo, pools, locs = [full(data('worldgen/structure', sid)['start_pool'])], set(), []
	while todo:
		p = todo.pop()
		if p in pools or p == 'minecraft:empty':
			continue
		pools.add(p)
		els, fall = elements(p)
		todo.append(fall)
		for e, _ in els:
			for l in locations(e):
				if l not in locs and template(l):
					locs.append(l)
					todo += [full(n.get('pool', 'minecraft:empty')) for _, _, _, n in jigsaws(l, 0)]
	return locs


def block_list(ids, stem):
	rows = []
	for sid in ids:
		count, where = Counter(), Counter()
		locs = pools_of(sid)
		for l in locs:
			c = Counter()
			for _, st, n in template(l)[1]:
				name = state_text((n or {}).get('final_state', 'minecraft:air'))[0] if st[0] == 'minecraft:jigsaw' else st[0]
				if name not in AIR:
					c[name] += 1
			count += c
			where.update(c.keys())
		have = lambda b: 'yes' if blockstate(b) or b in ('minecraft:water', 'minecraft:lava') else 'NO'
		rows += [[sid.replace('template:', ''), len(locs), b, split(b)[0], n, where[b], have(b)] for b, n in count.most_common()]
	out = OUT / f'{stem}_blocks.csv'
	out.parent.mkdir(parents=True, exist_ok=True)
	with open(out, 'w', newline='', encoding='utf-8') as f:
		w = csv.writer(f, lineterminator='\n')
		w.writerow(['structure', 'pieces', 'block', 'mod', 'count_all_pieces', 'pieces_with_it', 'in_pack'])
		w.writerows(rows)
	print(f'{out.relative_to(R.ROOT)} {len(rows)} rows; not in the pack: {sorted({r[2] for r in rows if r[6] == "NO"})}')


def dried(b):
	return {p: st for p, st in b.items() if st[0] not in ('minecraft:water', 'minecraft:flowing_water')}


def compared(sid, seed, soil, st, biome, px, dry=False):
	b, n = build(sid, seed, soil)
	b = dried(b) if dry else b
	e = extent(b)
	name = sid.split('/')[-1].split(':')[-1].replace('_', ' ').capitalize()
	return draw(ground(b, state_text(st)) if st else b, Look(px, biome, 0)), f'{name} ({split(sid.replace("template:", ""))[0]}): {e[0]} x {e[2]} blocks' + (f', {n} pieces' if n > 1 else '')


def main():
	a = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
	a.add_argument('what', choices=['structure', 'pieces', 'blocks', 'compare', 'vanilla'])
	a.add_argument('names', nargs='+')
	a.add_argument('--seed', type=int, default=1)
	a.add_argument('--ground', help='block for a flat ground around the structure')
	a.add_argument('--biome', default='plains', choices=sorted(TINT))
	a.add_argument('--px', type=int, help='half the width of a block in pixels')
	a.add_argument('--cols', type=int)
	a.add_argument('--dry', action='store_true', help='leave the water out, for structures on the sea floor')
	o = a.parse_args()
	soil = full((o.ground or 'grass_block').split('[')[0])
	if o.what == 'vanilla':
		with tempfile.TemporaryDirectory() as d:
			subprocess.run(['java', '-Xmx1500M', '-DbundlerMainClass=net.minecraft.data.Main', '-jar', str(Path(o.names[0]).resolve()), '--reports', '--output', 'out'], cwd=d, check=True, capture_output=True)
			shutil.copytree(Path(d) / 'out' / 'reports' / 'minecraft' / 'worldgen', VANILLA / 'worldgen', dirs_exist_ok=True)
		print('vanilla pools written')
	elif o.what == 'compare':
		with Pool(4) as q:
			sheet(q.starmap(compared, [(i, o.seed, soil, o.ground, o.biome, o.px or 4, o.dry) for i in o.names[1:]], chunksize=1), o.names[0].replace('_', ' ').capitalize(), OUT / f'{o.names[0]}.png', o.cols)
	elif o.what == 'blocks':
		block_list(o.names[1:], o.names[0])
	elif o.what == 'pieces':
		locs = [t for p in o.names[1:] for t in templates(p)]
		looks, folders = Look(o.px or 6, o.biome, 0), len({t.rsplit('/', 1)[0] for t in locs})
		cells = []
		for t in locs:
			b = {}
			place(t, (0, 0, 0), 0, b)
			b = dried(b) if o.dry else b
			if b:
				e = extent(b)
				cells.append((draw(b, looks), f'{split(t)[1].split("/")[-2] + " " if folders > 1 else ""}{split(t)[1].rsplit("/", 1)[-1]} {e[0]}x{e[2]}x{e[1]}'))
		sheet(cells, f'{o.names[0].replace("_", " ")}: {len(cells)} pieces (width x depth x height)', OUT / f'{o.names[0]}_pieces.png', o.cols)
	else:
		for sid in o.names:
			b, n = build(sid, o.seed, soil)
			b = dried(b) if o.dry else b
			e = extent(b)
			g = ground(b, state_text(o.ground)) if o.ground else b
			px = pixels(g, o.px)
			cells = [(draw(g, Look(px, o.biome, v)), ('From the southeast', 'From the northwest')[v]) for v in (0, 1)]
			title = f'{sid.replace("template:", "")}: {n} piece{"s" * (n != 1)}, {e[0]} x {e[2]} blocks, {e[1]} high'
			wide = cells[0][0].width > 1300
			sheet(cells, title, OUT / f'{safe(sid)}.png', 1 if wide else 2)
	for m in R.notes:
		if not re.search('missing texture|custom model loader|builtin entity|rotation', m):
			print('note:', m)


if __name__ == '__main__':
	main()
