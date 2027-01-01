# SPDX-License-Identifier: GPL-3.0-only
"""Trial of the water of Creative Streams on one area (feature_writeup/plan_rivers.md, section 6): lakes with real basins, the underground network and
rivers above sea level with falls at cliffs, on top of the sea level rivers of sea_rivers.py. Used by tools/topo_map.py --water trial."""
import heapq, math
import numpy as np
import sea_rivers as S
from sea_rivers import W, C, N8, away, field, label
Q = W.CELL
KN = dict(smooth=8, carve=10, cut=24, south=.85, north=1.2, to_sea=900,           # above sea level: blocks forward per block down that still flow smoothly, deepest cut made to get there (steeper than that is a waterfall), deepest cut of a route, price by direction, extra price of the coast as an end
	ridge=3., free=230, side=5., highland=14., low=25., roof=78, wander=1.1, pull=.55,          # underground: price near the range line, blocks to each side that cost no more, added at 350 blocks from it, in highland, under ground below 95; least ground above; strength of the meanders, of water at sea level nearby
		other=2.2, other_p=.3, high=.6,                                  # links that touch no lake or river at sea level: price, chance; least share of a link under mountain or highland
	alone=434, split=2600, split_apart=600, tries=90, loop=1200)                     # least length of an underground river that touches no other, length (blocks) at which a split off becomes rare, distance between two, starts tried, how close another part of the network must be for a loop

def lakes(w, roll):                              # basins of the ground itself below sea level; the placed lakes get a grown shape
	rng = np.random.default_rng([w.no, roll, 11]); low = (w.y < 62.5) & ~w.sea; L, n = label(low); c = np.bincount(L.ravel(), minlength=n + 1); real = np.isin(L, np.flatnonzero(c >= 28)) & low
	g = W.blur(W.grow(w.y.astype(np.float32), ~w.lake & ~w.sea, 60), 1); O, n = label(w.lake); shore = away(w.sea, 8); placed = []; taken = real | w.sea; rough = field(rng, g.shape, 9) * .6 + field(rng, g.shape, 4) * .35
	for k in range(1, n + 1):
		m = O == k; a = int(m.sum())
		if a < 12 or (real & m).sum() > .3 * a: continue
		most = int(math.pi * (S.KN['widest'] / 2 / Q) ** 2)
		if a > most and rng.random() >= S.KN['huge']: a = most
		P = np.argwhere(m); s = tuple(P[np.argmin(((P - P.mean(0)) ** 2).sum(1))]); r = math.sqrt(a / math.pi); q = [(0., int(s[0]), int(s[1]))]; seen = {s}; got = []
		while q and len(got) < a:
			_, i, j = heapq.heappop(q); got.append((i, j))
			for x, z, _ in N8:
				e = (i + x, j + z)
				if e in seen or not (0 <= e[0] < g.shape[0] and 0 <= e[1] < g.shape[1]) or taken[e] or shore[e] < 6: continue
				seen.add(e); heapq.heappush(q, (math.hypot(e[0] - s[0], e[1] - s[1]) / r + abs(g[e] - g[s]) / 7 + rough[e] * .8, *e))
		c = np.zeros_like(m); c[tuple(np.array(got).T)] = True; c = W.blur(c, 1) > .45
		if c.sum() >= 12: placed.append(c); taken |= c
	return real, placed, g

def dijkstra(price, starts, stop, least=0, most=1e9, box=None):      # price per block by cell; stop(cell, blocks) -> factor or None; the cheapest end wins
	h, w = price.shape; P = price; D = {s: 0. for s in starts}; far = {s: 0. for s in starts}; prev = {}; q = [(0., s) for s in starts]; done = set(); best = None
	while q:
		d, c = heapq.heappop(q)
		if c in done: continue
		if best and d > best[0]: break
		done.add(c)
		if far[c] * C >= least:
			f = stop(c, far[c] * C)
			if f is not None and (best is None or d * f[0] + f[1] < best[0]): best = (d * f[0] + f[1], c)
			if f is not None: continue
		if far[c] * C > most: continue
		for a, b, t in N8:
			e = (c[0] + a, c[1] + b)
			if not (0 <= e[0] < h and 0 <= e[1] < w) or e in done: continue
			v = P[e]
			if not v < 1e6: continue
			x = d + v * t
			if x < D.get(e, 1e18): D[e] = x; far[e] = far[c] + t; prev[e] = c; heapq.heappush(q, (x, e))
	if not best: return None
	p = [best[1]]
	while p[-1] in prev: p.append(prev[p[-1]])
	return p[::-1]

def smooth(p, k=9):                              # cells -> blocks (z, x), one point per 10
	p = np.array(p, float); ker = np.hanning(k + 2)[1:-1]; ker /= ker.sum(); t = np.pad(p, ((k // 2, k // 2), (0, 0)), 'edge'); t = np.stack([np.convolve(t[:, v], ker, 'valid') for v in (0, 1)], 1); t[0], t[-1] = p[0], p[-1]
	u = np.linspace(0, len(t) - 1, max(2, (len(t) - 1) * 4 + 1)); t = np.stack([np.interp(u, np.arange(len(t)), t[:, v]) for v in (0, 1)], 1); return t * C + C / 2 - (W.HZ, W.HX)

def cells(p): return [tuple(v) for v in np.unique(np.clip(np.floor((np.asarray(p) + (W.HZ, W.HX)) / C).astype(int), 0, (2 * W.HZ // C - 1, 2 * W.HX // C - 1)), axis=0).tolist()]

def underground(w, roll, g, sea, mass, only, rivers, lake, mount):   # rivers at sea level below the ground: along the ranges, then short links
	rng = np.random.default_rng([w.no, roll, 23]); land = np.isin(mass, list(only)); near = np.zeros(w.sea.shape, bool); r = w.ridges; near[np.clip((r[:, 0] + W.HZ) / Q, 0, near.shape[0] - 1).astype(int), np.clip((r[:, 1] + W.HX) / Q, 0, near.shape[1] - 1).astype(int)] = True
	two = lambda a: a.reshape(a.shape[0] // 2, 2, a.shape[1] // 2, 2).max((1, 3)); D = away(two(near), 10) * C; price = np.where(g >= S.TUNNEL, np.where(mount, KN['ridge'] + KN['side'] * np.clip((D - KN['free']) / (350 - KN['free']), 0, 1), KN['highland']), np.where(g >= KN['roof'], KN['low'], np.where(land, 60., 1e9))); price = np.where(land, price, 1e9); bend = np.exp(KN['wander'] * (field(rng, g.shape, 8) + .8 * field(rng, g.shape, 3))); shore = away(sea, 9)
	surface = np.zeros_like(sea); owner = {}; net = []                       # every river: (id, points, cells)
	for p, down, _, _ in rivers:
		for v in cells(p): surface[v] = True; owner[v] = len(net)
		net.append((p, cells(p), down))
	wide = away(lake | surface, 30) * C; ridge = np.where(g >= S.TUNNEL, price, np.where(land, 200., 1e9)) * bend * (1 - KN['pull'] * np.exp(-wide / 500)); price = price * bend ** .4; starts = []       # along a range only under high ground
	for k in np.unique(r[:, 2]):                                             # where a range line meets the sea
		a = r[r[:, 2] == k][:, :2]; c = np.floor((a + (W.HZ, W.HX)) / C).astype(int).clip(0, np.array(g.shape) - 1); s = shore[c[:, 0], c[:, 1]]
		for e in np.flatnonzero(s <= 6):
			if land[tuple(c[e])] and all(math.hypot(*(c[e] - o)) * C > 1000 for o in starts): starts.append(c[e])
	coast = lambda c: shore[c] <= 1.01; out = []; tips = []
	for s in starts:                                                         # to the coast at its foot
		p = dijkstra(np.where(land, 1. + (shore > 7) * 99, 1e9), [tuple(int(v) for v in s)], lambda c, n: (1, 0) if coast(c) else None); tips.append((tuple(int(v) for v in s), p or []))
	foot_of = away(mount, 4) <= 3; under = np.zeros_like(sea); used = []; ride = []
	def add(p, kind): out.append((smooth(p, 7), kind)); [under.__setitem__(v, True) for v in p]; [owner.setdefault(v, len(net)) for v in p]; net.append((out[-1][0], p, None))
	for n, (s, foot) in enumerate(tips):
		if under[max(s[0] - 6, 0):s[0] + 7, max(s[1] - 6, 0):s[1] + 7].any(): continue
		ends = {t for m, (t, f) in enumerate(tips) if m != n}
		def stop(c, blocks):
			if c in ends: return .5, 0
			if under[c]: return 1, 0                  # lakes and surface rivers come in with the links
			return (2.2, 0) if coast(c) and foot_of[c] and math.hypot(c[0] - s[0], c[1] - s[1]) * C > 1500 else None
		p = dijkstra(ridge, [s], stop, 1000, 12000)
		if not p: continue
		last = next((f for t, f in tips if t == p[-1]), []); ride.append((np.mean([D[v] for v in p]), max(D[v] for v in p), np.mean([g[v] >= S.TUNNEL for v in p]), np.median([g[v] for v in p]))); add(foot[::-1][:-1] + p + last[1:], 'range'); used += [s, p[-1]]
	high = -np.minimum.reduce([np.roll(np.roll(-g, a, 0), b, 1) for a in range(-6, 7, 2) for b in range(-6, 7, 2)]); rim = [(-1, tuple(v)) for v in np.argwhere(lake & land & (away(~lake, 2) <= 1.5) & (high >= S.TUNNEL + 10)).tolist()][::3]; size = -1; tries = round(KN['tries'] * max(1, land.sum() * C * C / 2e7))
	for t in range(tries):                                             # split offs, the shorter the likelier; the first half of the tries looks only for lakes and rivers
		if size != len(net): size = len(net); pool = rim + [(k, v) for k, (p, c, down) in enumerate(net) for v in c if land[v] and (under[v] or high[v] >= S.TUNNEL)]
		if not pool: break
		k, s = pool[rng.integers(len(pool))]
		if any(math.hypot(s[0] - a, s[1] - b) * C < KN['split_apart'] for a, b in used) or shore[s] <= 4: continue
		mine = {v: n for n, v in enumerate(net[k][1])} if k >= 0 else {}; top = k < 0 or net[k][2] is not None      # top: starts from water at the surface
		def stop(c, blocks):
			if k < 0 and lake[c]: return None
			if c in mine: return (KN['other'], 0) if abs(mine[c] - mine.get(s, 0)) * C > 1.5 * KN['loop'] and math.hypot(c[0] - s[0], c[1] - s[1]) * C < KN['loop'] else None
			return (1, 0) if lake[c] or surface[c] or (top and under[c]) else (KN['other'], 0) if under[c] or coast(c) else None
		far = price.copy()
		beside = np.zeros_like(sea)
		for v in mine: beside[max(v[0] - 4, 0):v[0] + 5, max(v[1] - 4, 0):v[1] + 5] = True
		beside[max(s[0] - 5, 0):s[0] + 6, max(s[1] - 5, 0):s[1] + 6] = False; far[beside] *= 4      # not along its own river
		i, j = s; m = np.full_like(price, 1e9); b = (slice(max(i - 65, 0), i + 66), slice(max(j - 65, 0), j + 66)); m[b] = far[b]; p = dijkstra(m, [s], stop, 320, 2600)
		if not p: continue
		n = sum(math.hypot(a[0] - b[0], a[1] - b[1]) for a, b in zip(p, p[1:])) * C; roofed = np.mean([g[v] >= S.TUNNEL for v in p]); e = p[-1]; kind = 'lake or river' if lake[e] or surface[e] or (top and under[e]) else 'coast' if coast(e) else 'underground'
		if roofed < KN['high'] or rng.random() > np.clip(1.15 - n / KN['split'], .08, .95) or any(math.hypot(p[-1][0] - a, p[-1][1] - b) * C < 400 for a, b in used) or (kind != 'lake or river' and (t < tries / 2 or 2 * sum(k != 'range' and k != 'lake or river' for _, k in out) >= sum(k != 'range' for _, k in out) or rng.random() > KN['other_p'])): continue
		add(p, kind); used += [s, p[-1]]
	return out, ride

def joined(U):                                   # underground rivers that touch each other count as one; one that is short on its own goes
	c = [set(cells(p)) for p, _ in U]; c = [s | {(a + i, b + j) for a, b in s for i in (-1, 0, 1) for j in (-1, 0, 1)} for s in c]; size = [float(np.hypot(*np.diff(p, axis=0).T).sum()) for p, _ in U]; group = list(range(len(U)))
	for a in range(len(U)):
		for b in range(a):
			if c[a] & c[b]: x, y = group[a], group[b]; group = [y if k == x else k for k in group]
	return [e for n, e in enumerate(U) if sum(s for s, k in zip(size, group) if k == group[n]) >= KN['alone']]

HIGHLAND = ('forested_highlands', 'temperate_highlands', 'alpine_highlands', 'arid_highlands', 'windswept_forest', 'birch_taiga', 'shield', 'cloud_forest', 'haze_mountain', 'yellowstone')
UP = dict(length=400, flat=28, window=14, chance=.85, reach=2600, apart=400)      # still rivers above sea level: least length, largest difference between neighboring cells, deepest cut of the route, chance per highland, longest tunnel to a mouth, least distance between the two ends below
def walk(m, s):                                  # the farthest cell inside a mask
	D = {s: 0.}; q = [(0., s)]; last = s
	while q:
		d, c = heapq.heappop(q)
		if d > D[c]: continue
		last = c
		for a, b, t in N8:
			e = (c[0] + a, c[1] + b)
			if 0 <= e[0] < m.shape[0] and 0 <= e[1] < m.shape[1] and m[e] and d + t < D.get(e, 1e18): D[e] = d + t; heapq.heappush(q, (d + t, e))
	return last, D[last] * C

def still_rivers(w, roll, g, sea, mass, only, U, mount):      # one height from end to end on flat ground of a highland biome, both ends drain at 45 degrees into underground rivers that are there already; to be fed by flowing rivers later (RIV-56)
	rng = np.random.default_rng([w.no, roll, 41]); land = np.isin(mass, list(only)); b = np.isin(w.biome, [k for k, n in enumerate(w.short) if str(n) in HIGHLAND]); b = b.reshape(g.shape[0], 2, g.shape[1], 2).mean((1, 3)) >= .5; pad = np.pad(g, 1, 'edge')
	near = [pad[1 + i:pad.shape[0] - 1 + i, 1 + j:pad.shape[1] - 1 + j] for i in (-1, 0, 1) for j in (-1, 0, 1)]; flat = np.maximum.reduce(near) - np.minimum.reduce(near) <= UP['flat']; ok = b & flat & land & ~mount; L, n = label(b & land); size = np.bincount(L.ravel(), minlength=n + 1); noise = np.exp(.9 * field(rng, g.shape, 5)); out = []
	water = np.zeros_like(sea); price = np.where(g >= S.TUNNEL, np.where(mount, KN['ridge'], KN['highland']), np.where(land, 60., 1e9)) * np.exp(.5 * field(rng, g.shape, 5))
	for p, _ in U:
		for v in cells(p): water[v] = True
	for k in np.flatnonzero(size >= 40)[1:]:
		m = (L == k) & ok
		if not m.any() or rng.random() > UP['chance']: continue
		found = []
		for H in range(96, 170, 2):
			t = m & (g >= H + 1) & (g <= H + UP['window']); l, c = label(t); c = np.bincount(l[t], minlength=c + 1)
			for j in np.argsort(-c)[:2]:
				s = np.argwhere((l == j) & t)
				if len(s) < 8: continue
				a, _ = walk(t, tuple(s[0].tolist())); e, d = walk(t, a); found.append((d, a, e, (l == j) & t))
		if not found or max(f[0] for f in found) < UP['length']: continue
		good = [f for f in found if f[0] >= max(UP['length'], .7 * max(f[0] for f in found))]
		for v in rng.permutation(len(good))[:6]:     # a route that cannot be fed at both ends makes room for another
			_, a, e, t = good[v]; q = dijkstra(np.where(t, noise * (1 + 2. * (away(~t, 3) <= 1.01)), 1e9), [a], lambda c, n: (1, 0) if c == e else None)
			if not q: continue
			H = math.floor(min(g[v] for v in q)) - 1; climbs = []; used = []
			for end in (q[0], q[-1]):
				tail = dijkstra(price, [end], lambda c, n: (1, 0) if water[c] and not any(math.hypot(c[0] - u[0], c[1] - u[1]) * C < UP['apart'] for u in used) else None, H - 62, UP['reach'])
				if tail: used.append(tail[-1]); climbs.append(smooth(tail, 5))
			if len(climbs) < 2: continue
			parts = []
			for c in climbs:                         # the last stretch: straight, one block up per block forward
				far = np.hypot(*(c - c[0]).T); i = int(np.argmax(far >= H - 62)) if far.max() >= H - 62 else len(c) - 1; parts.append((c[i:], np.array([c[i], c[0]])))
			out.append((smooth(q, 5), H, parts)); break
	return out

def above(w, roll, g, sea, only, mass, rivers, lake, sources):       # one river out of every lake above sea level: downhill, never up
	rng = np.random.default_rng([w.no, roll, 31]); land = np.isin(mass, list(only)); rough = np.exp(.5 * field(rng, g.shape, 10)); low = lake.copy(); flow = {}; out = []; G = g.tolist()
	for p, down, _, _ in rivers:
		k = np.floor((p + (W.HZ, W.HX)) / C).astype(int).clip(0, np.array(g.shape) - 1); low[tuple(k[~down].T)] = True
	basins = {}
	for n, (lv, m) in enumerate(sources): basins.update({tuple(v): (n, lv) for v in np.argwhere(m).tolist()})
	for n in sorted(range(len(sources)), key=lambda n: -sources[n][0]):
		lv, m = sources[n]; own = [tuple(v) for v in np.argwhere(m).tolist()]
		if not own or not land[own[0]]: continue
		D = {v: 0. for v in own}; L = {v: float(lv) for v in own}; prev = {}; q = [(0., v) for v in own]; heapq.heapify(q); done = set(); end = None; most = {v: 0. for v in own}
		while q:
			d, c = heapq.heappop(q)
			if c in done: continue
			done.add(c)
			if c not in own_set(own) and (sea[c] or low[c] or (c in flow and flow[c] <= L[c]) or (c in basins and basins[c][0] != n and basins[c][1] <= L[c])): end = c; break
			for a, b, t in N8:
				e = (c[0] + a, c[1] + b)
				if not (0 <= e[0] < g.shape[0] and 0 <= e[1] < g.shape[1]) or e in done or (e in basins and basins[e][0] == n): continue
				if e in flow and flow[e] > L[c]: continue
				x = d
				if sea[e]: x += KN['to_sea'] / C * 1.; l = L[c]
				else:
					u = G[e[0]][e[1]] - 1; cut = max(0., u - L[c])
					if cut > KN['cut']: continue
					l = min(L[c], u); x += t * (1 + (cut / 4) ** 2) * (KN['south'] if a > 0 else KN['north'] if a < 0 else 1) * rough[e]
				if x < D.get(e, 1e18): D[e] = x; L[e] = l; prev[e] = c; heapq.heappush(q, (x, e))
		if not end: continue
		p = [end]
		while p[-1] in prev: p.append(prev[p[-1]])
		p = p[::-1]
		if len(p) < 6: continue
		for v in p: flow.setdefault(v, L[v])
		out.append((smooth(p, 7), 'sea' if sea[end] else 'sea level' if low[end] else 'other', lv))
	return out

_own = {}
def own_set(o):
	if _own.get('id') != id(o): _own.update(id=id(o), set=set(o))
	return _own['set']

def dug(y, near, floor, slope, reach=100):       # ground after a bed: near = blocks outside the water's edge, floor = its height; joins the old ground softly
	e = np.clip((near - reach) / 65, 0, 1); e = e * e * (3 - 2 * e); return np.where(near < 1e8, np.minimum(y, floor + np.maximum(near, 0) * slope) * (1 - e) + y * e, y)

def stamp(shape, s, x0, z0, P, half, skip=None, level=None, reach=170):  # distance to the edge of a river, and its height, on the fine ground
	near = np.full(shape, 1e9, np.float32); lv = np.zeros(shape, np.float32); h, w = shape; zz, xx = np.mgrid[:h, :w]; c = reach // s
	for n, (z, x) in enumerate(P):
		if skip is not None and skip[n]: continue
		a, b = (z - z0) / s, (x - x0) / s; i0, i1, j0, j1 = [int(v) for v in (max(a - c, 0), min(a + c, h), max(b - c, 0), min(b + c, w))]
		if i0 >= i1 or j0 >= j1: continue
		d = np.hypot(zz[i0:i1, j0:j1] - a, xx[i0:i1, j0:j1] - b) * s - half[n]; m = d < near[i0:i1, j0:j1]; near[i0:i1, j0:j1][m] = d[m]
		if level is not None: lv[i0:i1, j0:j1][m] = level[n]
	return near, lv

def edge(m, s, reach=170):                       # distance to a mask in blocks, negative inside
	k = reach // s; P = np.argwhere(m); (i0, j0), (i1, j1) = np.maximum(P.min(0) - k - 1, 0), P.max(0) + k + 2; o = np.full(m.shape, 1e9, np.float32); c = m[i0:i1, j0:j1]; d = np.where(c, -away(~c, k) * s, away(c, k) * s); o[i0:i1, j0:j1] = np.where(d >= k * s, 1e9, d); return o

def trial(w, box, per, roll, static=False):                    # everything in one area -> ground with beds, covers of the waters (fine grid), lines, falls, numbers
	y, s, x0, z0 = w.fine; y = y.copy(); real, placed, g20 = lakes(w, roll); placed = [] if static else placed; two = lambda a: a.reshape(a.shape[0] // 2, 2, a.shape[1] // 2, 2).mean((1, 3)); old = w.lake; w.lake = real; B = S.base(w.no, w)[1:]; w.lake = old; g, sea, low, mass, big, area, mount, cold = B
	i, j = [np.clip(np.array(v) // C, 0, None).astype(int) for v in ((box[1] + W.HZ, box[3] + W.HZ), (box[0] + W.HX, box[2] + W.HX))]; only = {k for k in np.unique(mass[i[0]:i[1], j[0]:j[1]]).tolist() if k in big}
	R, how = (lambda q: (q[2], q[3]['how']))(S.plan((w.no, per, roll, B, only))); open_ = np.zeros_like(w.sea)
	for p, down, _, _ in R: k = np.floor((p[~down] + (W.HZ, W.HX)) / Q).astype(int).clip(0, np.array(w.sea.shape) - 1); open_[tuple(k.T)] = True
	high = [(math.floor(e[0]), e[3]) for e in S.hollows(w, roll, np.kron(np.isin(mass, list(only)), np.ones((2, 2))) > 0)[0]]; ponds = [e for e in high if len(e[1]) * Q * Q < math.pi * 3600]; still = []; at_sea = []
	for m in placed:                             # a placed lake stands at the height of its shore
		ring = (W.blur(m, 1) > .02) & ~m & ~w.sea; lv = math.floor(np.quantile(g20[ring], .1)) - 1
		still.append((lv, m))      # the lakes at sea level are all made by the terrain
	for lv, c in high:
		if len(c) * Q * Q >= math.pi * 3600: m = np.zeros_like(w.sea); m[tuple(np.asarray(c).T)] = True; still.append((lv, m))
	U = []; ride = []; at = lambda p: int(mass[tuple(np.clip(np.floor((p[len(p) // 2] + (W.HZ, W.HX)) / C).astype(int), 0, np.array(mass.shape) - 1))])
	for k in sorted(only): a, b = underground(w, roll, g, sea, mass, {k}, [e for e in R if at(e[0]) == k], low, mount); U += a; ride += b       # one landmass at a time: the same rivers whatever the map shows
	U = joined(U); E = [] if static else still_rivers(w, roll, g, sea, mass, only, U, mount); U += [(c, 'to a climb') for _, _, q in E for c, _ in q if len(c) > 1]; climbs = [k for _, _, q in E for _, k in q]; A = [] if static else above(w, roll, g, sea, only, mass, R, two(real | (sum((m for _, m in at_sea), np.zeros_like(real)) > 0)) >= .5, [(lv, two(m) >= .5) for lv, m in still])
	if static: still = []; ponds = []
	h, wd = y.shape; view = tuple(slice(max(int(a) - 2, 0), int(a + n * s / Q) + 3) for a, n in (((z0 + W.HZ) / Q, h), ((x0 + W.HX) / Q, wd))); fine = W.Frame((x0, z0, x0 + wd * s, z0 + h * s), s); wob = field(np.random.default_rng([w.no, 5]), (h, wd), 9) * .14 + field(np.random.default_rng([w.no, 6]), (h, wd), 4) * .07; big_ = lambda m: (lambda v: (v > .12) & (v + np.clip(wob, -.33, .33) > .5))(fine.fit(W.blur(m, 1))); hill = np.clip((W.blur(y, 6) - 84) / 12, 0, 1); slope = .25 + .25 * hill; sea_f = fine.fit(w.sea) > .5
	natural = (y < 62.5) & ~(fine.fit(W.blur(w.sea, 1)) > .02); L, n = label(natural); c = np.bincount(L.ravel(), minlength=n + 1); natural &= c[L] * s * s >= 11300
	blue = np.zeros((h, wd), np.float32); dark = blue.copy(); river = blue.copy(); teal = blue.copy()      # sea level lakes, higher lakes, sea level rivers, rivers above
	for lv, m in at_sea:
		m = big_(m) if m[view].any() else np.zeros((h, wd), bool)
		if m.any(): d = edge(m, s); y = dug(y, d, 62, slope); y = np.where(m, np.minimum(y, 62 - np.minimum(1 + -d * .2, 9)), y); blue = np.maximum(blue, m)
	for p, down, _, _ in R:
		n = len(p); k = np.minimum(np.arange(n), np.arange(n)[::-1]) * 10; half = np.interp(k, (0, 500, 2500), (22, 17, 13)); d, _ = stamp((h, wd), s, x0, z0, p, half, down); y = dug(y, d, 62, slope); y = np.where(d < 0, np.minimum(y, 58), y); river = np.maximum(river, np.clip(.5 - d / s, 0, 1))
	for lv, m in still:
		m = big_(m) if m[view].any() else np.zeros((h, wd), bool)
		if m.any(): d = edge(m, s); y = dug(y, d, lv + .5, .4, 40); y = np.where(m, lv - np.minimum(1 + -d * .2, 8), y); dark = np.maximum(dark, m)
	blue = np.maximum(blue, natural); dry = lambda p: (lambda k: blue[k[:, 0].clip(0, h - 1), k[:, 1].clip(0, wd - 1)] < .5)(np.floor((p - (z0, x0)) / s).astype(int)); U = [(p[dry(p)], k) for p, k in U]; falls = []; lengths = []; coasts = []; runs = []
	for p, end, lv in A:
		a = (p - (z0, x0)) / s; inside = ((a >= 0) & (a < (h, wd))).all(1); lengths.append((len(p) * 10, end))
		if inside.sum() < 5: continue
		p, a = p[inside], a[inside].astype(int); wet = (blue[a[:, 0], a[:, 1]] > .5) | (dark[a[:, 0], a[:, 1]] > .5); land = y[a[:, 0], a[:, 1]]; first = np.flatnonzero(~wet); f = first[0] if len(first) else 0; v = np.minimum.accumulate(np.where(np.arange(len(p)) < f, lv, np.minimum(land - 1, lv))); v = np.maximum(np.minimum.accumulate(v - np.arange(len(p)) / 25 * .5), 62.); v = np.maximum(np.minimum(v, lv), 62)
		last = len(p)
		if end == 'sea' and inside[-1]: hit = np.flatnonzero(land < 63); last = hit[0] if len(hit) else len(p) - 1; coasts.append((round(p[last][1]), round(p[last][0]), round(float(v[max(last - 1, 0)])))); v[last:] = 62
		step = 10 / KN['smooth']; low_ = v - np.clip((np.arange(len(p)) - f) * step, 0, KN['carve'])          # cut from the lower end upward until it flows smoothly, as deep as allowed
		for e in range(len(p) - 2, -1, -1): v[e] = min(v[e], max(v[e + 1] + step, low_[e]))
		hard = np.flatnonzero(v[:-1] - v[1:] > step + .01); runs += [len(p) * 10]
		for q in np.split(hard, np.flatnonzero(np.diff(hard) > 3) + 1) if len(hard) else []:                   # what stays steeper is a waterfall
			if v[q[0]] - v[q[-1] + 1] >= 3: falls.append((p[q[0]:q[-1] + 2], v[q[0]] - v[q[-1] + 1], end))
		half = np.interp(np.arange(len(p)) * 10, (0, 1500), (5, 9)); d, l = stamp((h, wd), s, x0, z0, p, half, None, v, 120); m = d < 1e8; e = np.clip((d - 35) / 60, 0, 1); y = np.where(m & ~sea_f, np.minimum(y, l + 1 + np.maximum(d, 0) * .5) * (1 - e) + y * e, y); y = np.where((d < 0) & (blue < .5) & (dark < .5) & (river < .5), np.minimum(y, l - 2), y); teal = np.maximum(teal, np.clip(.5 - d / s, 0, 1))
	flat = []
	for p, H, _ in E:
		a = np.floor((p - (z0, x0)) / s).astype(int); inside = ((a >= 0) & (a < (h, wd))).all(1)
		if inside.any(): ground = y[a[inside][:, 0], a[inside][:, 1]]; flat.append((H, round(len(p) * 10), round(float((ground - H).max())), round(float((H + 1 - ground).max()))))
		d, _ = stamp((h, wd), s, x0, z0, p, np.full(len(p), 8.), None); m = d < 1e8; e = np.clip((d - 30) / 50, 0, 1); y = np.where(m & ~sea_f, np.minimum(y, H + 1 + np.maximum(d, 0) * .5) * (1 - e) + y * e, y); y = np.where((d >= 0) & (d < 8), np.maximum(y, H + 1), y); y = np.where(d < 0, H - 2, y); teal = np.maximum(teal, np.clip(.5 - d / s, 0, 1))
	n = lambda P: sum(float(np.hypot(*np.diff(p, axis=0).T).sum()) for p in P) / 1000; stats = dict(coast_heights=coasts, sea_rivers=len(R), range_rivers=sum(k == 'range' for _, k in U), range_mean_max_from_line_share_high_median_ground=[tuple(round(float(x), 2) for x in v) for v in ride], links=sorted(k for _, k in U if k not in ('range', 'to a climb')), underground_km=round(n([p for p, _ in U]), 1), split_blocks=sorted(round(n([p]) * 1000) for p, k in U if k not in ('range', 'to a climb')), continent_rivers=how, still_seed=[(H, len(p) * 10, round(p[len(p) // 2][1]), round(p[len(p) // 2][0])) for p, H, _ in E], still_in_view_height_length_cut_raise=flat, climb_ok=[round(float(min(g20[tuple(np.floor((c[0] + (c[1] - c[0]) * v + (W.HZ, W.HX)) / Q).astype(int))] - 62 - (H - 62) * v for v in (0, .25, .5, .75, .9)))) for _, H, q in E for _, c in q], above=len(A), above_km=round(n([p for p, _, _ in A]), 1), ends=[e for _, e, _ in A], falls=[(round(p[0][1]), round(p[0][0]), round(float(q)), (len(p) - 1) * 10, e) for p, q, e in falls], run_in_view=runs, lakes_at_sea=int((c[1:] * s * s >= 11300).sum()), lakes_above=sum(bool((m & np.kron(np.isin(mass, list(only)), np.ones((2, 2))).astype(bool)).any()) for _, m in still))
	return (y, s, x0, z0), dict(blue=blue, dark=dark, river=river, teal=teal), R, U, ponds, falls, stats, climbs
