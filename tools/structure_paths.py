#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Streets and houses of a settlement on the ground of a saved world, for the maps of tools/structure_map.py (no game).

The pieces are the settlement's own jigsaw pieces and join as in the game (tools/structure_render.py, assemble). New is the
choice: every street piece that fits gets a price from the ground under it, cheap ones win more often, and a path budget says
how much street there is. A river costs hardly more than land and becomes a bridge, still water, slopes and wilderness are
expensive. Streets first, then their ends, then the houses. Values: seed_preview/structure_map_rules.json, "paths".
  python3 tools/structure_paths.py                    the pavements a town can get, on one sheet

Heights and water come from the saved layers (one value per 20 blocks), so small bumps are missing.
"""
import json, math, random, sys
from collections import Counter
from functools import lru_cache
from pathlib import Path
import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / 'tools'))
import structure_render as S  # noqa: E402

REACH = 120  # 15 chunks: seven on each side of the start chunk
ROAD, END = ('/roads/', '/streets/'), '/terminators/'
PLANKS = ('minecraft:spruce_planks', ())


class Ground:
	"""What lies under the box around a start point, one value per block."""

	def __init__(self, w, z_, x, z, reach=REACH + 8):
		import world_map as M
		f = M.Frame((x - reach, z - reach, x + reach, z + reach), 1)
		old, w.f = w.f, f
		land = w.__dict__.pop('land_', None)
		u, w.unit = w.unit, 1.
		core = lambda im, least: np.asarray(im)[..., 3] > least
		self.river = core(M.rivers(w), 200)
		self.still = core(M.ponds(w), 230) | (f.fit(M.blur(w.lake, 1)) > .5) | (w.land() < .5)
		self.river &= ~self.still
		self.y = w.height()
		self.wild = f.fit(M.blur(z_['wild'], 1)) > .5
		self.settled = f.fit(M.blur(z_['num'] > 0, 1)) > .5
		self.found = f.fit(M.blur(z_['found'], 1)) > .5
		w.f, w.unit = old, u
		w.__dict__.pop('land_', None)
		if land is not None:
			w.land_ = land
		self.reach = reach
		self.wet = self.river | self.still

	def price(self, c):
		p = np.where(self.wild, c['wild'], np.where(self.found, c['found'], np.where(self.settled, c['settled'], c['open'])))
		return np.where(self.still, c['water'], np.where(self.river, c['bridge'], p)).astype(np.float32)


@lru_cache(maxsize=None)
def cells(loc, r):
	"""Columns of a piece that hold a block, and the size of its box."""
	size, blocks = S.template(loc)
	q = {(a[0], a[2]) for p, st, _ in blocks if st[0] not in S.AIR and st[0] != 'minecraft:jigsaw' for a in [S.rot_pos(p, size, r)]}
	return np.array(sorted(q) or [(0, 0)])


def is_road(loc):
	return any(k in loc for k in ROAD)


class Plan:
	"""The choices of one settlement; structure_render.assemble asks it for every connection."""
	reach, depth = REACH, 60

	def __init__(self, g, rule, budget, rnd):
		self.g, self.r, self.left, self.budget, self.rnd = g, rule, budget, budget, rnd
		self.cost = g.price(rule['cost'])
		self.road = np.zeros(g.wet.shape, np.float32)
		self.phase, self.spent, self.parent, self.used, self.wet = 0, {}, {}, Counter(), set()
		self.over = {}  # blocks a bridge already has behind it
		w = np.argwhere(g.wet)
		self.water = w[np.argmin(((w - g.reach) ** 2).sum(1))] if len(w) else None

	def under(self, loc, b, r):
		c = cells(loc, r) + (b[0] + self.g.reach, b[2] + self.g.reach)
		return c[:, 1], c[:, 0]

	def first(self, piece):
		self.spent[piece[2]] = 0

	def order(self, queue):
		if not self.phase:
			queue = sorted(queue, key=lambda q: self.spent[q[0][2]] - 1e4 * (q[0][2] in self.wet))  # a bridge first reaches the other side
		self.now = queue[0][0]
		return queue

	def wanted(self, cand, pool, d):
		seen, out = set(), []
		self.weight = Counter(l[0] for e in cand if (l := S.locations(e)))
		for e in cand:
			l = S.locations(e)
			if not l or l[0] in seen:
				continue
			seen.add(l[0])
			kind = 1 if END in l[0] else 0 if is_road(l[0]) else 2 if '/houses/' in l[0] or '/professions' in l[0] else 3
			if kind == self.phase and (kind or self.left > 0 or self.now[2] in self.wet):
				out.append(e)
		return out

	def pick(self, fits, at, d):
		if self.phase == 1:
			fits = [f for f in fits if not self.g.wet[self.under(f[1], f[2], f[3])].any()]
			return fits[0] if fits else None
		return (self.house if self.phase else self.street)(fits)

	def street(self, fits):
		g, r, L = self.g, self.r, []
		for f in fits:
			i = self.under(*f[1:])
			y, n = g.y[i], len(i[0]) / 3
			rise = float(y[~g.wet[i]].max() - y[~g.wet[i]].min()) if (~g.wet[i]).any() else 0
			long = max(f[2][3] - f[2][0], f[2][5] - f[2][2])
			mean = float(self.cost[i].mean()) + r['slope'] * max(0, rise / long - r['slope_free'])
			wet = float(g.wet[i].mean())
			over = self.over.get(self.now[2], 0) + n * wet
			if g.still[i].mean() > .15 or wet > .2 and over > r['bridge_longest']:
				continue
			mean += r['bridge_turn'] * wet * (min(f[2][3] - f[2][0], f[2][5] - f[2][2]) > 5)  # bridges are straight
			mz, mx = i[0].mean(), i[1].mean()
			near = self.road[int(max(mz - 22, 0)):int(mz + 22), int(max(mx - 22, 0)):int(mx + 22)].mean()
			score = mean + r['crowd'] * near
			if self.water is not None:
				score += r['to_water'] * math.hypot(mz - self.water[0], mx - self.water[1]) / 100
			L.append((score, n * mean, f, i, wet, over))
		if not L:
			return None
		low = min(q[0] for q in L)
		if low > 4.5:
			return None
		s, c, f, i, wet, over = self.rnd.choices(L, [self.weight[q[2][1]] / sum(o[2][1] == q[2][1] for o in L) * math.exp(-self.r['least_cost_wins'] * (q[0] - low)) for q in L])[0]
		if wet > .2:
			self.wet.add(f[2])
			self.over[f[2]] = over
		self.left -= c
		self.spent[f[2]] = self.spent[self.now[2]] + c
		self.parent[f[2]] = self.now[2]
		self.road[i] = 1
		return f

	def house(self, fits):
		g, L = self.g, []
		for f in fits:
			b = f[2]
			s = np.s_[max(b[2] + g.reach, 0):b[5] + g.reach, max(b[0] + g.reach, 0):b[3] + g.reach]
			if g.wet[s].any() or g.wild[s].mean() > .2 or float(np.ptp(g.y[s])) > self.r['house_rise']:
				continue
			L.append(f)
		if not L:
			return None
		least = min(self.used[f[1]] for f in L)
		f = self.rnd.choice([f for f in L if self.used[f[1]] == least])
		self.used[f[1]] += 1
		return f

	def next(self, pieces):
		if not self.phase:  # a street that ends over water goes
			while True:
				has = Counter(self.parent.get(p[2]) for p in pieces)
				bad = [p for p in pieces[1:] if not has[p[2]] and self.g.wet[self.under(p[1], p[2], p[3])].mean() > .2]
				if not bad:
					break
				for p in bad:
					pieces.remove(p)
					p[4][1].remove(p[2])
		self.phase += 1
		return pieces if self.phase < 3 else None


def build(sid, g, rule, kind, style, seed):
	"""(blocks, counts): the settlement around 0, 0; streets lie on y 0 of the ground."""
	best = None
	for k in range(rule['tries']):  # again when the streets blocked each other early
		rnd = random.Random(seed + 7919 * k)
		plan = Plan(g, rule, rule['budget'][kind], rnd)
		pieces = S.assemble(sid, rnd, plan)
		if best is None or plan.left < best[1].left:
			best = pieces, plan, rnd
		if plan.left < .4 * plan.budget:
			break
	pieces, plan, rnd = best
	into, bridge, length = {}, 0, 0
	own = rule['styles'].get(rule['style'].get(style, 'own'))
	for el, _, b, r, _ in pieces:
		for loc in S.locations(el):
			if not S.template(loc):
				continue
			if not is_road(loc) and END not in loc:
				S.place(loc, b[:3], r, into, el.get('projection') == 'terrain_matching', S.lists_of(el, loc), rnd)
				continue
			q = {}
			S.place(loc, b[:3], r, q, True)
			main = Counter(st[0] for st in q.values()).most_common(1)[0][0] if q else None
			length += len(q) / 3
			for (x, y, z), st in q.items():
				if g.wet[min(max(z + g.reach, 0), 2 * g.reach - 1), min(max(x + g.reach, 0), 2 * g.reach - 1)]:
					st, bridge = PLANKS, bridge + 1
				elif st[0] == main and own and kind != 'siege':
					st = S.processed((own[0], ()), S.rules(own[1]), 'minecraft:grass_block', rnd)
				else:
					st = S.processed(st, S.lists_of(el, loc), 'minecraft:grass_block', rnd)
				into.setdefault((x, 0, z), st)
	return into, dict(streets=round(length), bridges=round(bridge / 3), houses=sum(plan.used.values()), pieces=len(pieces))


@lru_cache(maxsize=None)
def look(biome):
	return S.Look(8, biome, 0)


@lru_cache(maxsize=None)
def color(st, biome):
	"""Mean color of a block seen from above."""
	s = look(biome).sprite(st)
	if not s:
		return None
	a = np.asarray(s[0], np.float32)
	k = a[..., 3] > 128
	return tuple(np.minimum(a[k][:, :3].mean(0) * 1.18, 255)) if k.any() else None


def top(blocks, reach, biome):
	"""Seen from above, one pixel per block: RGBA, higher roofs lighter toward the northwest."""
	h = np.full((2 * reach, 2 * reach), -99, np.int16)
	c = np.zeros((2 * reach, 2 * reach, 4), np.float32)
	for (x, y, z), st in blocks.items():
		i, j = z + reach, x + reach
		if 0 <= i < 2 * reach and 0 <= j < 2 * reach and y > h[i, j] and (q := color(st, biome)):
			h[i, j] = y
			c[i, j] = (*q, 255)
	e = np.pad(np.maximum(h, 0), 1, 'edge').astype(np.float32)
	k = np.clip(1 + .06 * (e[1:-1, 1:-1] - e[:-2, :-2]), .72, 1.25)[..., None]
	c[..., :3] = np.clip(c[..., :3] * k, 0, 255)
	return Image.fromarray(c.astype(np.uint8), 'RGBA')


def styles():
	"""One crossing or corner of every pavement a town can get, with straight pieces: renders/structures/street_styles.png"""
	e = 'kaisyn:village/exclusives/'
	L = [('Tudor: tuff, mossy stone brick', e + 'tudor/streets/crossroad_01', e + 'street_tudor'), ('Mediterranean: stone brick, cobble, andesite', e + 'mediterranean/streets/promenade/promenade_03', e + 'street_mediterranean'),
		('Swedish: stone', e + 'swedish/streets/crossroad_03', e + 'street_swedish'), ('Iberian: mud brick, dirt', e + 'iberian/streets/crossroad_03', e + 'iberian/street_iberian'), ('Rustic: dirt path, coarse dirt', e + 'rustic/streets/crossroad_03', e + 'street_rustic'),
		('Fortified village, today: deepslate, basalt', 'terralith:village/fortified/roads/inter1', 'terralith:village/fortified/road'), ('Fortified desert village: smooth sandstone', 'terralith:village/desert/roads/inter1', 'terralith:village/desert/road')]
	out = []
	for name, loc, rules in L:
		b = {}
		S.place(loc, (0, 0, 0), 0, b, True, S.rules(rules), random.Random(3))
		b = {(x, 0, z): st for (x, _, z), st in b.items()}
		out.append((S.draw(S.ground(b, ('minecraft:grass_block', ()), 3), S.Look(9, 'plains', 0)), name))
	S.sheet(out, 'Street pavements', S.OUT / 'street_styles.png', 3)


if __name__ == '__main__':
	styles()
