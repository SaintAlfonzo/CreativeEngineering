# SPDX-License-Identifier: GPL-3.0-only
"""Streams, first layer (feature_writeup/plan_rivers.md, section 6.0): from a lake above sea level to each of its ponds (ponds.py), then single
streams out of lakes, flowing rivers, ponds and source ponds to lower water nearby, where they are a real shortcut. Used by water_net.py; one value per 20 blocks."""
import heapq, math
import numpy as np
import flowing as FL
from sea_rivers import N8, away, field

Q = 20
KN = dict(pond=(1000, 30000, 12, 30., 1.), short=(1400, 84000, 18, 60., .5), source=(2400, 144000, 18, 60., .5),      # to a pond, to other water (an aggressive shortcut), out of a source pond: longest way, most blocks dug, deepest cut, blocks dug per block of way that cost as much as the way itself, strength of the bends
	south=.85, north=1.2, wander=.45, bed=1, slope=1., carve=5., roof=70, half=(2., 1.5),      # price by direction; bends; depth of the water; rise of the banks; deepest extra cut for an even fall; lowest water above a tunnel; half the width out of lakes and rivers, out of ponds
	most=3, into=3, beside=(5., 160), fork=100, ponds=.9, reach=900, ratio=(1.1, 1.3),                   # streams out of one lake, into one pond; price factor right beside other water, and how far away that ends; price of splitting off a stream of the same lake instead of leaving the shore; chance to look for a pond first, and how far; the way by water has to be this many times longer: to a pond, to other water
	lake=.6, river=(400, .6), out=(.85, .25))                                           # chance of a single stream: per lake, per so many blocks of a flowing river, first and second one out of a pond

def area(c, half): return 2 * half * (c + KN['bed']) + c * c / KN['slope']

class Net:                                       # all water on the grid of the search
	def __init__(n, w, roll, y, sea, tunnel, lake, river):      # lake, river: at sea level
		n.y, n.sea, n.tunnel = y, sea, tunnel; n.stand = np.where(lake | river, 62., -1.); n.kind = np.where(lake, 1, np.where(river, 2, 0)).astype(np.int8); n.body = np.zeros(y.shape, np.int32); n.shore = away(sea, 3) <= 2; rng = np.random.default_rng([w.no, roll, 83]); n.rough = np.exp(KN['wander'] * (field(rng, y.shape, 10) + .6 * field(rng, y.shape, 5)))
	def put(n, c, level, kind, body): t = tuple(np.asarray(c).T); n.stand[t] = level; n.kind[t] = kind; n.body[t] = body      # kind: 1 lake, 2 river at sea level, 3 lake above it, 4 flowing river, 5 pond, 6 stream
	def line(n, p, v, kind, body):                # a river or stream along its points
		k = np.floor((p + (FL.W.HZ, FL.W.HX)) / Q).astype(int).clip(0, np.array(n.y.shape) - 1)
		for c, l in zip(map(tuple, k.tolist()), v):
			if n.stand[c] < 0: n.stand[c] = l; n.kind[c] = kind; n.body[c] = body
			if n.body[c] == body and kind != 5: n.y[c] = min(n.y[c], l + 1)
	def by_water(n, own, most):                   # blocks along the water from a start, up to a limit
		D = dict.fromkeys(own, 0.); q = [(0., c) for c in own]; h, w = n.y.shape
		while q:
			d, c = heapq.heappop(q)
			if d > D[c]: continue
			for a in range(-2, 3):
				for b in range(-2, 3):
					e = (c[0] + a, c[1] + b)
					if 0 <= e[0] < h and 0 <= e[1] < w and n.stand[e] >= 0:
						x = d + math.hypot(a, b) * Q
						if x < D.get(e, most): D[e] = x; heapq.heappush(q, (x, e))
		return D
	def near(n, own, length, free):               # price of staying near other water, but for the bodies of water in `free`; part of the grid and its corner
		k = int(KN['beside'][1] / Q); r = int(length / Q) + k + 2; c = np.array(own); i, j = np.maximum(c.min(0) - r, 0); at = (slice(i, c[:, 0].max() + r), slice(j, c[:, 1].max() + r)); m = (n.stand[at] >= 0) & ~np.isin(n.body[at], list(free)); return (1 + KN['beside'][0] * np.clip(1 - away(m, k) / k, 0, 1) ** 2).tolist(), i, j
	def search(n, own, level, end, half, most, ratio=0, least=1, free=(), fork=()):      # cheapest way to water that end(cell) accepts; never up, over no other water
		length, dug, deep, dig, wander = most; D = dict.fromkeys(own, 0.); L = dict.fromkeys(own, float(level)); by, bi, bj = n.near(own + list(fork), length, free)
		for c in fork: own = own + [c]; D[c] = float(KN['fork']); L[c] = float(n.stand[c])      # a stream of the same lake, to split off from
		far = dict.fromkeys(own, 0.); cut = dict.fromkeys(own, 0.); prev = {}; q = [(D[c], c) for c in own]; heapq.heapify(q); done = set(); h, wd = n.y.shape; mine = set(own); W = n.by_water(own, ratio * length + 1) if ratio else {}
		while q:
			d, c = heapq.heappop(q)
			if c in done: continue
			done.add(c)
			if n.stand[c] >= 0 and c not in mine:
				if W.get(c, 1e9) < ratio * far[c]: continue      # no shortcut
				p = [c]
				while p[-1] in prev: p.append(prev[p[-1]])
				return p[::-1], W.get(c, 1e9) / far[c]
			for a, b, t in N8:
				e = (c[0] + a, c[1] + b)
				if not (0 <= e[0] < h and 0 <= e[1] < wd) or e in done or e in mine or n.shore[e] or a and b and n.stand[e[0], c[1]] >= 0 and n.stand[c[0], e[1]] >= 0: continue      # the last: between two cells of a river
				if n.stand[e] >= 0:
					if not end(e) or n.stand[e] > min(L[c], level - least): continue
					l, k = n.stand[e], 0.
				else:
					l = min(L[c], n.y[e] - 1); k = max(0., n.y[e] - l)
					if l < 62 or k > deep or n.tunnel[e] and l < KN['roof']: continue
					k = area(k, half)
				f = far[c] + t * Q; o = cut[c] + k * t * Q
				if f > length or o > dug: continue
				x = d + t * Q * ((KN['south'] if a > 0 else KN['north'] if a < 0 else 1) * n.rough[e] ** wander * by[e[0] - bi][e[1] - bj] + max(0., k - area(0, half)) / dig)
				if x < D.get(e, 1e18): D[e] = x; L[e] = l; far[e] = f; cut[e] = o; prev[e] = c; heapq.heappush(q, (x, e))
	def finish(n, r, level, half, most, also=0):          # cells -> the stream with its water, or nothing when the real line does not work out
		if not r or len(r[0]) < 3: return None
		p, ratio = r; level = level if n.kind[p[0]] != 6 else float(n.stand[p[0]]); z = FL.line(p, 5); g = FL.at(n.y, z); k = tuple(np.floor((z + (FL.W.HZ, FL.W.HX)) / Q).astype(int).clip(0, np.array(n.y.shape) - 1).T); dry = n.stand[k] < 0; to = float(n.stand[p[-1]]); ours = {int(n.body[p[0]]), int(n.body[p[-1]]), also}; s = np.arange(len(z)) * 10.
		if not set(n.body[k][~dry].tolist()) <= ours: return None      # the bends of the finished line touch other water
		free = np.where(dry, g, 1e3); top = np.minimum.accumulate(np.minimum(free - 1, level)); top[0] = level
		if (to - top).max() > 1.5: return None
		top = np.maximum(top, to); top[-1] = to; v = FL.even(top, np.maximum(top - KN['carve'] * np.minimum(s / 60, 1), to)); c = np.where(dry, np.maximum(g - v, 0), 0); dug = float((area(c, half) * dry).sum() * 10)
		if dug > most[1]: return None
		return dict(points=z, water=v, half=half, length=round(s[-1]), dug=round(dug), cut=round(float(c.max()), 1), steep=round(float((v[:-1] - v[1:]).max() / 10), 2), fall=round(level - to, 1), ratio=round(min(ratio, 99), 1), end=int(n.kind[p[-1]]), into=int(n.body[p[-1]]), fork=int(n.body[p[0]]) if n.kind[p[0]] == 6 else 0)

def streams(w, roll, n, high, rivers, ponds, sources):    # high, ponds: (number of the body, cells, level, ...); rivers: entries of flowing.py with their number -> entries, ponds no stream gets to
	out = []; gone = set(); pairs = set(); count = {}; fed = {}; near = lambda p, q: math.hypot(*(np.mean(p, 0) - np.mean(q, 0))) * Q
	def add(e, start, body, sort, lake=0):
		e.update(lake=lake, start=start, sort=sort, out_of=body, body=5000 + len(out)); out.append(e); pairs.add((body, e['into'])); n.line(e['points'], e['water'], 6, e['body']); fed[e['into']] = fed.get(e['into'], 0) + 1
	lakes = {b: (c, lv) for b, c, lv in high}
	for b, c, lv, lake in ponds:                     # every lake to its own ponds
		k, top = lakes[lake]; e = None
		for split in ([v for e in out if e['lake'] == lake for v in map(tuple, np.argwhere(n.body == e['body']).tolist())], []):      # leave the shore, or split off an earlier stream of this lake; from the shore only, when that fails
			if split or not e: e = e or n.finish(n.search([tuple(v) for v in k.tolist()], top, lambda e: n.body[e] == b, KN['half'][0], KN['pond'], free={lake, b}, fork=split), top, KN['half'][0], KN['pond'], lake)
		if e: add(e, 6 if e['fork'] else 3, e['fork'] or lake, 'pond', lake); count[lake] = count.get(lake, 0) + (not e['fork'])
		else: gone.add(b); n.put(c, -1, 0, 0)
	todo = [(lv, b, c, 7, k) for b, c, lv in sources for k in (0, 1)] + [(lv, b, c, 3, 0) for b, c, lv in high] + [(lv, b, c, 5, k) for b, c, lv, _ in ponds if b not in gone for k in (0, 1)]
	for b, e in rivers:
		rng = np.random.default_rng([w.no, roll, 84, b])
		for a in np.arange(0, e['length'] - 200, KN['river'][0]): k = int(rng.uniform(a + 100, min(a + KN['river'][0], e['length'] - 100)) / 10); z = e['points'][k]; todo.append((float(e['water'][k]), b, np.floor((z + (FL.W.HZ, FL.W.HX)) / Q).astype(int)[None], 4, 0))
	for lv, b, c, kind, k in sorted(todo, key=lambda t: (t[0], t[1], t[4])):      # the lowest first, so that higher ones run into them
		rng = np.random.default_rng([w.no, roll, 85, b, k, *c[0].tolist()]); chance = (1, KN['out'][1])[k] if kind == 7 else KN['lake'] if kind == 3 else KN['river'][1] if kind == 4 else KN['out'][k]
		go = rng.random() < chance
		if b in gone or k and not go or kind == 3 and count.get(b, 0) >= KN['most']: continue
		own = [tuple(v) for v in c.tolist()]; half = KN['half'][kind in (5, 7)]; free = () if kind == 4 else {b}; got = False; pond = lambda e: n.kind[e] in (5, 7) and fed.get(int(n.body[e]), 0) < KN['into'] and n.body[e] != b and (b, int(n.body[e])) not in pairs; other = lambda e: n.kind[e] in (1, 2, 3, 4, 6) and (kind == 4 or n.body[e] != b)
		for to, most, ratio, sort in ((pond, (KN['reach'], 60 * KN['reach'], *KN['short'][2:]), KN['ratio'][0], 'pond'), (other, KN['source' if kind == 7 else 'short'], KN['ratio'][1], 'shortcut')):
			if not (rng.random() < KN['ponds'] if sort == 'pond' else go): continue      # a pond in reach comes first, whatever the chance of a stream to other water
			e = n.finish(n.search(own, lv, to, half, most, ratio, free=free), lv, half, most)
			if e: add(e, kind, b, sort); count[b] = count.get(b, 0) + 1; got = True; break
		if kind == 7 and not k and not got: gone.add(b); n.put(c, -1, 0, 0)      # a source that nothing leaves is none
	return out, gone
