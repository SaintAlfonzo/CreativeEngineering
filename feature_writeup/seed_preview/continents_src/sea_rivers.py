#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Trial of the still water of Creative Streams on the saved layers of a reference world (feature_writeup/plan_rivers.md, section 7).

  python3 feature_writeup/seed_preview/continents_src/sea_rivers.py 34 --per 20 30 40 --rolls 1 2 3 --out sheet.png

Sea level rivers: one per so many square kilometers of a landmass, coast to coast or to a sea level lake. Open valley below TUNNEL, tunnel
from there up. High lakes and ponds: the closed hollows whose water would stand at HIGH or above. Heights are one value per 20 blocks.
"""
import argparse, heapq, json, math, sys
from multiprocessing import Pool
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw
ROOT = Path(__file__).resolve().parents[3]; sys.path.insert(0, str(ROOT / 'tools')); import world_map as W
SEA, TUNNEL, HIGH = 63, 95, 110
C = 40                                           # blocks per cell of the search
KN = dict(tunnel=12., highland=22., range=350, mouth=600., cut=7., coast=4., coast_reach=500, apart=1000, far=.45, wild=.5, link=.5, link_most=5000, link_tunnel=.4, second=.5, shore=10, tunnel_most=.5, attempts=6, closed=.3, closed_large=.1, join=1200, from_lake=1500, tries=2, taste=.6, mass=9., widest=600, lakes_apart=900, ponds_apart=650, huge=.12, huge_widest=2000, frozen=2.)
# price of a block of tunnel (flat low ground = 1) in mountains and in highland (high ground farther than `range` from a range line), of each tunnel mouth, cut depth that adds 1 (squared), factor and reach near the coast,
# distance between rivers, least length (x the root of the area), strength of the random field, factor on the price of a link that ends in another lake instead of the sea, longest link of a lake (blocks), largest share of it in tunnels, chance of a second way to the sea for a large lake, cells from the sea at which a river ends there, largest share of a river in tunnels, attempts per missing river, chance that a lake (from 350 blocks wide) gets no river of its own, least distance (blocks) from the start of a river to a lake or river it ends in, and from its start to any lake, starts tried, strength of the random taste for coasts, least landmass (km2),
# widest high lake: a wider hollow is filled less high, until it falls into lakes of at most this width; least distance between high lakes and to a pond;
# chance that a hollow wider than `widest` stays one huge lake, up to huge_widest; frozen land counts this many times less for the number of rivers
N16 = [(a, b, 2.2361) for a, b in ((-2, -1), (-2, 1), (-1, -2), (-1, 2), (1, -2), (1, 2), (2, -1), (2, 1))]
N8 = [(-1, 0, 1.), (1, 0, 1.), (0, -1, 1.), (0, 1, 1.), (-1, -1, 1.4142), (-1, 1, 1.4142), (1, -1, 1.4142), (1, 1, 1.4142)]
OPEN, UNDER, LAKE, POND = (22, 104, 206), (126, 40, 140), (74, 142, 216), (60, 190, 220)

def label(m):
	h, w = m.shape; L = np.zeros(h * w, np.int32); fl = m.ravel(); n = 0
	for c in np.flatnonzero(fl):
		if L[c]: continue
		n += 1; L[c] = n; st = [int(c)]
		while st:
			a = st.pop(); i, j = divmod(a, w)
			for b in (a - w if i else -1, a + w if i < h - 1 else -1, a - 1 if j else -1, a + 1 if j < w - 1 else -1):
				if b >= 0 and fl[b] and not L[b]: L[b] = n; st.append(b)
	return L.reshape(h, w), n

def away(m, cap):                                # distance in cells to the nearest True, up to cap
	d = np.where(m, 0., 1e9)
	for _ in range(int(cap)):
		p = np.pad(d, 1, constant_values=1e9); d = np.minimum.reduce([d] + [p[1 + a:p.shape[0] - 1 + a, 1 + b:p.shape[1] - 1 + b] + c for a, b, c in N8])
	return np.minimum(d, cap)

def field(rng, shape, cells):                    # smooth random field, about -1..1
	h, w = shape; a = rng.normal(size=(int(h / cells) + 4, int(w / cells) + 4)).astype(np.float32); return np.asarray(Image.fromarray(a).resize((int(a.shape[1] * cells), int(a.shape[0] * cells)), Image.BICUBIC))[:h, :w]

def hollows(w, roll=0, where=None):                                  # closed hollows of the ground without the old lake beds: water level, width, middle, cells
	sea = w.sea if where is None else w.sea | ~where; y = W.blur(W.grow(w.y.astype(np.float32), ~w.sea & ~w.lake, 40), 1).astype(float); h, wd = y.shape; F = np.where(sea, 62, np.inf).tolist(); Y = y.tolist(); q = []
	for i, j in np.argwhere(sea & ~(np.roll(sea, 1, 0) & np.roll(sea, -1, 0) & np.roll(sea, 1, 1) & np.roll(sea, -1, 1))): heapq.heappush(q, (62., int(i), int(j)))
	while q:
		v, i, j = heapq.heappop(q)
		for a, b, _ in N8:
			k, l = i + a, j + b
			if 0 <= k < h and 0 <= l < wd and F[k][l] == math.inf: F[k][l] = max(v, Y[k][l]); heapq.heappush(q, (F[k][l], k, l))
	F = np.where(np.isfinite(F) & ~sea, F, 0); L, n = label((F - y > 2) & (F >= HIGH) & (True if where is None else where)); R = []; wide = lambda k: 2 * math.sqrt(k * 400 / math.pi); o = np.argsort(L.ravel(), kind='stable'); parts = np.split(o, np.cumsum(np.bincount(L.ravel(), minlength=n + 1))[:-1])[1:]
	rng = np.random.default_rng([w.no, roll, 7]); todo = [(float(F.ravel()[c[0]]), np.stack(np.divmod(c, wd), 1)) for c in parts]; full = [wide(len(c)) for c in parts]; tried = set()      # one draw per hollow
	while todo:                                  # too wide: 1 block lower, in the parts it falls into
		v, c = todo.pop()
		if wide(len(c)) < 40 or v < HIGH: continue
		if wide(len(c)) <= KN['widest'] or wide(len(c)) <= KN['huge_widest'] and tuple(c[0]) not in tried and rng.random() < KN['huge']: R.append((v, wide(len(c)), c.mean(0), c)); continue
		if wide(len(c)) <= KN['huge_widest']: tried.update(map(tuple, c))
		(i0, j0), (i1, j1) = c.min(0), c.max(0); m = np.zeros((i1 - i0 + 1, j1 - j0 + 1), bool); m[c[:, 0] - i0, c[:, 1] - j0] = y[c[:, 0], c[:, 1]] < v - 3; K, k = label(m); todo += [(v - 1, np.argwhere(K == e) + (i0, j0)) for e in range(1, k + 1)]
	keep = []
	for e in sorted(R, key=lambda e: -e[1]):
		g = KN['lakes_apart'] if e[1] >= 120 else KN['ponds_apart']
		if all(math.hypot(*(e[2] - o[2])) * 20 > g for o in keep): keep.append(e)
	return keep, R, full

def base(no, w=None):                                    # ground, coast and lakes on the grid of the search
	w = w or W.World(no, W.Frame((-W.HX, -W.HZ, W.HX, W.HZ), W.CELL)); two = lambda a: a.reshape(a.shape[0] // 2, 2, a.shape[1] // 2, 2).mean((1, 3))
	sea = two(w.sea) > .5; g = two(W.blur(W.grow(w.y.astype(np.float32), ~w.sea & ~w.lake, 40), 1)); lake = two(w.lake) >= .5; mass, n = label(~sea); area = np.bincount(mass.ravel(), minlength=n + 1) * C * C / 1e6; big = [k for k in range(1, n + 1) if area[k] >= KN['mass']]
	ll, ln = label(lake); rim = {k: float(np.median(g[ll == k])) for k in range(1, ln + 1)}; low = np.isin(ll, [k for k, v in rim.items() if v < TUNNEL])
	near = np.zeros(w.sea.shape, bool); r = w.ridges; near[np.clip((r[:, 0] + W.HZ) / W.CELL, 0, near.shape[0] - 1).astype(int), np.clip((r[:, 1] + W.HX) / W.CELL, 0, near.shape[1] - 1).astype(int)] = True
	mount = away(two(near) > 0, KN['range'] / C + 1) * C < KN['range']; cold = np.bincount(mass.ravel(), (two(w.zone == 0) > .5).ravel(), minlength=n + 1) * C * C / 1e6
	return w, g, sea, low, mass, sorted(big, key=lambda k: -area[k]), area, mount, cold

def inland(p, shore, first, last):               # a river that comes back to the sea ends there: its longest stretch away from the coast, with the cells up to the sea where it has a coast end
	near = np.array([shore[v] <= KN['shore'] for v in p]); e = np.flatnonzero(np.diff(np.r_[1, near.astype(int), 1])); runs_ = [(e[k], e[k + 1]) for k in range(0, len(e) - 1, 2)]
	if not runs_: return ([] if first and last else p), first, last      # never away from the coast
	if not first: a, b = runs_[0] if runs_[0][0] <= 3 or not last else max(runs_, key=lambda v: v[1] - v[0])
	elif not last: a, b = runs_[-1]
	else: a, b = max(runs_, key=lambda v: v[1] - v[0])
	def mouth(c, rest):                          # from cell c to the sea: the rest of the route if it goes there directly, else the shortest way
		if len(rest) <= 2.2 * shore[c] + 4: return rest
		o = []
		while shore[c] > 1: c = min(((c[0] + x, c[1] + z) for x, z, _ in N8 if 0 <= c[0] + x < shore.shape[0] and 0 <= c[1] + z < shore.shape[1]), key=lambda v: shore[v]); o.append(c)
		return o
	return (mouth(p[a], p[:a][::-1])[::-1] if first else p[:a]) + p[a:b] + (mouth(p[b - 1], p[b:]) if last else p[b:]), first, last

def lake_links(rng, m, g, sea, low, shore, under, price):      # lakes come first: every one gets a way to another lake or to the sea
	L, n = label(m & low); size = np.bincount(L.ravel(), minlength=n + 1); ids = [int(k) for k in np.argsort(-size) if k and size[k] >= 6]; ids = [k for k in ids if rng.random() >= KN['closed_large' if size[k] * C * C >= math.pi * 175 ** 2 else 'closed']]; group = {k: k for k in ids}; out = []; taken = []; h, wd = g.shape; to_sea = {k: 0 for k in ids}; linked = {k: 0 for k in ids}; F = KN['link']
	def search(ks, lakes, coast):                # the cheapest way out of these lakes
		other = (L > 0) & ~np.isin(L, ks); pr = price * np.where(away(other, 5) <= 4, 5, 1) if other.any() else price.copy()      # not along the shore of another lake
		if taken: near = away(np.isin(np.arange(h * wd).reshape(h, wd), [a * wd + b for a, b in taken]), 10); pr = pr * np.where(near < 9, 6, 1)
		P = pr.tolist(); start = [tuple(v) for v in np.argwhere(np.isin(L, ks)).tolist()]; D = {s: 0. for s in start}; far = dict.fromkeys(start, 0.); prev = {}; q = [(0., s) for s in start]; done = set(); best = None
		while q:
			d, c = heapq.heappop(q)
			if c in done: continue
			done.add(c)
			if best and d * F > best[0]: break
			j = int(L[c]); kind = None
			if j and j not in ks and j not in group: continue      # a lake passed over: other rivers may still find it later
			if j and j not in ks:
				if lakes and group[j] != group[ks[0]]: kind = ('lake', j, d * F)
				else: continue
			elif j not in ks and shore[c] <= 1:
				if coast and far[c] * C > 300 and all(math.hypot(c[0] - a, c[1] - b) * C > 1500 for a, b in ends): kind = ('sea', 0, d)
				else: continue
			if kind:
				if best is None or kind[2] < best[0]: best = (kind[2], c, kind[0], j)
				continue
			if far[c] * C > KN['link_most']: continue
			for a, b, t in N8 + N16:
				e = (c[0] + a, c[1] + b)
				if not (0 <= e[0] < h and 0 <= e[1] < wd) or e in done or not m[e]: continue
				x = d + P[e[0]][e[1]] * t + (KN['mouth'] / C if under[e] != under[c] else 0)
				if x < D.get(e, 1e18): D[e] = x; far[e] = far[c] + t; prev[e] = c; heapq.heappush(q, (x, e))
		if not best: return None
		p = [best[1]]
		while p[-1] in prev: p.append(prev[p[-1]])
		return None if np.mean([under[v] for v in p]) > KN['link_tunnel'] else (p[::-1], best[2], best[3])
	ends = []
	def add(k, got):
		p, kind, j = got; taken.extend(p[2:-2])
		if kind == 'lake':
			a, b = group[k], group[j]; linked[j] += 1
			for e in group: group[e] = a if group[e] == b else group[e]
		else: ends.append(p[-1]); to_sea[k] += 1
		linked[k] += 1
		for v, s in ((k, 1), (j, -1)):           # a little way into the lake, so that river and lake meet
			if v: c = np.argwhere(L == v).mean(0); e = np.array(p[0 if s > 0 else -1]); w = c - e; x = tuple((e + w * min(1, 2 / max(np.hypot(*w), .1))).round().astype(int).tolist()); p = [x] + p if s > 0 else p + [x]
		out.append((p, False, kind == 'sea'))
	for k in ids:
		if linked[k] and rng.random() > .3: continue
		got = search([k], True, not linked[k])
		if got: add(k, got)
	for a in {group[k] for k in ids}:            # every chain of lakes reaches the sea, a large one often twice
		K = [k for k in ids if group[k] == a and linked[k]]
		if not K: continue
		for _ in range(2):
			n_ = sum(to_sea[k] for k in K)
			if n_ >= 2 or n_ == 1 and (size[K[0]] * C * C < math.pi * 175 ** 2 or rng.random() > KN['second']): break
			got = search(K, False, True)
			if not got: break
			add(int(L[got[0][0]]), got)
	return out, ends

def plan(q):
	no, per, roll, (g, sea, low, mass, big, area, mount, cold), only = q; rng = np.random.default_rng([no, roll]); h, wd = g.shape; shore = away(sea, KN['coast_reach'] / C); under = (g >= TUNNEL) & ~low
	price = np.where(under, np.where(mount, KN['tunnel'], KN['highland']), 1 + (np.maximum(g - SEA - 3, 0) / KN['cut']) ** 2); price = np.where(low, .15, price) * (1 + (KN['coast'] - 1) * (shore < KN['coast_reach'] / C)) * np.where(shore <= 4, 3, 1); price *= np.exp(KN['wild'] * (field(rng, g.shape, 30) * .8 + field(rng, g.shape, 9) * .7)); out = []; count = {}; how = {}
	def line(p, first, last, whole=True):                    # cells -> points, one per 10 blocks; first, last: these ends lie on the coast
		n0 = len(p); p, first, last = inland(p, shore, first, last)
		if len(p) < 8 or whole and (len(p) < .35 * n0 or len(p) < 30 or np.mean([under[v] for v in p]) > KN['tunnel_most']): return False
		p = np.array(p, float); used[tuple(p.astype(int).T)] = True
		t = np.pad(p, ((6, 6), (0, 0)), 'edge'); s = np.stack([np.convolve(t[:, v], np.hanning(15)[1:-1] / np.hanning(15)[1:-1].sum(), 'valid') for v in (0, 1)], 1); u = np.linspace(0, len(s) - 1, len(s) * 4); s = np.stack([np.interp(u, np.arange(len(s)), s[:, v]) for v in (0, 1)], 1)
		i, j = np.clip(np.round(s).astype(int), 0, (h - 1, wd - 1)).T; d = runs(under[i, j] & ~low[i, j], 16); y = g[i, j]; s = s * C + C / 2 - (W.HZ, W.HX); out.append(reach(s, d, np.where(low[i, j], SEA, y), sea, first, last)); return True
	for k in big:
		if only is not None and k not in only: continue
		rng = np.random.default_rng([no, roll, k]); m = mass == k; n = int((area[k] - cold[k] + cold[k] / KN['frozen']) / per + .5); count[k] = n; far = KN['far'] * math.sqrt(area[k]) * 1000 / C; used = np.zeros_like(m); coast = np.argwhere(m & (shore <= 1)); lake, _ = label(m & low); wet = lake > 0; lakeside = away(wet, KN['from_lake'] / C) * C
		links, ends = lake_links(rng, m, g, sea, low, shore, under, price); made = sum(min(1, len(out[-1][0]) / 150) for e in links if line(*e, False)); made = int(made + .5)      # a river of a lake counts in full from 1,500 blocks
		for _ in range(KN['attempts'] * max(n - made, 0)):
			if made >= n: break
			taste = np.exp(KN['taste'] * field(rng, g.shape, 45)); river = away(used, KN['apart'] / C) * C if used.any() else np.full(g.shape, KN['apart']); P = (price * np.where(wet, 1 / .15, 1) * (1 + 4 * (1 - river / KN['apart']))).tolist(); best = None
			for _ in range(KN['tries']):             # a start on the coast, far from lakes and other rivers; the cheapest way to a coast farther off, a lake or a river
				for _ in range(40):
					s = tuple(int(v) for v in coast[rng.integers(len(coast))])
					if lakeside[s] >= KN['from_lake'] and river[s] >= KN['apart'] and all(math.hypot(s[0] - a, s[1] - b) * C > 1500 for a, b in ends): break
				else: continue
				D = {s: 0.}; prev = {}; hq = [(0., s)]; done = set(); top = None
				while hq:
					d, c = heapq.heappop(hq)
					if c in done: continue
					done.add(c); i, j = c; r = math.hypot(i - s[0], j - s[1])
					if top and d > top[3] * 1.4: break
					kind = None
					if wet[c] or used[c]:            # never through a lake or across a river
						if r * C < KN['join'] or used[c] and under[c]: continue
						kind = 'lake' if wet[c] else 'river'
					elif shore[i, j] <= 1 and r >= far and all(math.hypot(i - a, j - b) * C > 1500 for a, b in ends): kind = 'sea'
					if kind:
						v = d * taste[i, j]
						if top is None or v < top[0]: top = (v, c, r, d, kind)
						continue
					if shore[i, j] <= 1 and r > 12: continue      # reached the sea: not on along the beach
					for a, b, t in N8 + N16:
						e = (i + a, j + b)
						if not (0 <= e[0] < h and 0 <= e[1] < wd) or e in done or not m[e]: continue
						x = d + P[e[0]][e[1]] * t + (KN['mouth'] / C if under[e] != under[c] else 0)
						if x < D.get(e, 1e18): D[e] = x; prev[e] = c; heapq.heappush(hq, (x, e))
				if top and (best is None or top[0] < best[0]):
					p = [top[1]]
					while p[-1] in prev: p.append(prev[p[-1]])
					best = (top[0], p, top[4])
			if not best: continue
			p, kind = best[1:]
			if kind == 'lake': c = np.argwhere(lake == lake[p[0]]).mean(0); e = np.array(p[0]); v = c - e; p = [tuple((e + v * min(1, 2 / max(np.hypot(*v), .1))).round().astype(int).tolist())] + p
			if kind == 'river': p = [p[0]] * 5 + p       # so that smoothing keeps the meeting point
			if line(p, kind == 'sea', True): made += 1; ends += [p[-1]] + ([p[0]] if kind == 'sea' else []); how[kind] = how.get(kind, 0) + 1
	count['how'] = how
	return per, roll, out, count

def reach(s, d, y, sea, first, last):            # the ends on the coast run on into the sea
	S = np.argwhere(sea[1:-1, 1:-1]) + 1
	for end in (0, -1):
		if not (last if end else first): continue
		c = (s[end] + (W.HZ, W.HX)) / C - .5; q = S[np.argmin(((S - c) ** 2).sum(1))] * C + C / 2 - (W.HZ, W.HX); v = q - s[end]; n = np.linspace(.1, 1, 10)[:, None] * v * (1 + 40 / max(np.hypot(*v), 1)) + s[end]; a = np.zeros(10, bool); b = np.full(10, SEA)
		s, d, y = (np.r_[s, n], np.r_[d, a], np.r_[y, b]) if end else (np.r_[n[::-1], s], np.r_[a, d], np.r_[b, y])
	return s, d, y, not (first and last)

def runs(d, least):                              # drop tunnels and gaps shorter than so many points (10 blocks each)
	d = d.copy()
	for v in (False, True):
		e = np.flatnonzero(np.diff(np.r_[0, (d == v).astype(int), 0]))
		for a, b in zip(e[::2], e[1::2]):
			if b - a < least and a and b < len(d): d[a:b] = not v
	return d

def numbers(R):
	L = U = V = 0.; Y = []; ends = 0; longest = 0
	for p, d, y, _ in R:
		s = np.hypot(*np.diff(p, axis=0).T); L += s.sum(); U += s[d[1:]].sum(); Y += y[1:][~d[1:]].tolist(); e = np.flatnonzero(np.diff(np.r_[0, d[1:].astype(int), 0])); ends += len(e) // 2; longest = max([longest] + [s[a:b].sum() for a, b in zip(e[::2], e[1::2])])
	return dict(rivers=len(R), km=L / 1000, tunnel=U / max(L, 1), tunnels=ends, longest_km=longest / 1000, valley_ground=float(np.median(Y)) if Y else 0, valley_high=float(np.mean(np.array(Y) > 85)) if Y else 0)

def main():
	a = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter); A = a.add_argument
	A('seed', type=int); A('--per', nargs='+', type=float, default=[20, 30, 40]); A('--rolls', nargs='+', type=int, default=[1, 2, 3]); A('--bpp', type=float, default=25); A('--out', required=True); q = a.parse_args()
	w, *B, = base(q.seed); g, sea, low, mass, big, area, mount, cold = B
	with Pool(5) as p: H = p.apply_async(hollows, (w,)); R = {(a, b): (r, n) for a, b, r, n in p.imap_unordered(plan, [(q.seed, a, b, B, None) for a in q.per for b in q.rolls])}; H, every, full = H.get()
	f = W.Frame((-W.HX, -W.HZ, W.HX, W.HZ), q.bpp); y = f.fit(W.blur(w.y.astype(np.float32), 1)); land = np.clip((f.fit(W.blur(~w.sea, 1)) - .5) * 4 + .5, 0, 1)[..., None]; gy, gx = np.gradient(y); sh = np.clip(1 - (gx + gy) * .018, .72, 1.1)[..., None]
	c = np.stack([np.interp(y, (63, 84, 94, 96, 130, 200), v) for v in ((246, 243, 226, 222, 196, 168), (246, 243, 226, 214, 186, 158), (240, 236, 218, 200, 168, 142))], -1) * sh; c = c * land + np.array((223, 233, 240)) * (1 - land); lk = np.clip((f.fit(W.blur(np.kron(low, np.ones((2, 2))), 1)) - .5) * 2 + .5, 0, 1)[..., None]; c = c * (1 - lk) + np.array(LAKE) * lk
	bg = Image.fromarray(np.clip(c, 0, 255).astype(np.uint8)); S = 2; bg = bg.resize((f.w * S, f.h * S), Image.BICUBIC); d = ImageDraw.Draw(bg); nl = np_ = 0
	for v, wide, mid, cells in H:
		if wide >= 120: nl += 1; [d.rectangle((*f.at([(i * 20 - W.HZ, j * 20 - W.HX)], S)[0], *f.at([(i * 20 + 20 - W.HZ, j * 20 + 20 - W.HX)], S)[0]), fill=OPEN) for i, j in cells]
		else: np_ += 1; (x, z), = f.at([(mid[0] * 20 + 10 - W.HZ, mid[1] * 20 + 10 - W.HX)], S); d.ellipse((x - 4, z - 4, x + 4, z + 4), fill=POND, outline=(20, 90, 120))
	(x, z), = f.at([(0, 0)], S); d.line((x - 12, z, x + 12, z), fill=(20, 20, 22), width=4); d.line((x, z - 12, x, z + 12), fill=(20, 20, 22), width=4)
	G, gap, top, row = 50, 26, 176, f.h + 86; out = Image.new('RGB', (2 * G + len(q.rolls) * f.w + (len(q.rolls) - 1) * gap, top + len(q.per) * row + 10), (252, 252, 250)); D = ImageDraw.Draw(out); T = W.font
	D.text((G, 24), f'Seed {q.seed}: sea level rivers by number and roll', font=T(34, True), fill=W.INK); D.text((G, 72), f'World 16,000 x 40,000 blocks, north at the top. Same ground, lakes and ponds in every map; only the river rolls differ. Cross: 0, 0.', font=T(18), fill=W.INK2); X = G
	for t, col, k in (('River, open valley', OPEN, 1), (f'River in a tunnel (ground from y {TUNNEL})', UNDER, 2), ('Sea level lake', LAKE, 0), (f'High lake (water from y {HIGH})', OPEN, 0), ('High pond', POND, 3), (f'Ground from y {TUNNEL}, darker = higher', (210, 200, 184), 0)):
		if k == 0: D.rectangle((X, 114, X + 28, 132), fill=col, outline=(130, 130, 134))
		elif k == 3: D.ellipse((X + 9, 118, X + 19, 128), fill=col, outline=(20, 90, 120))
		else: [D.line((X + v, 123, X + v + (28 if k == 1 else 8), 123), fill=col, width=5) for v in ((0,) if k == 1 else (0, 11, 22))]
		D.text((X + 36, 111), t, font=T(18), fill=W.INK); X += int(T(18).getlength(t)) + 66
	res = {}
	for r, a in enumerate(q.per):
		for k, b in enumerate(q.rolls):
			L, n = R[a, b]; im = bg.copy(); d = ImageDraw.Draw(im)
			for p, dn, _, _ in L:
				P = f.at(p, S)
				for wd, white in ((13, True), (8, False)):
					for e in range(len(P) - 1):
						if dn[e] and e % 12 > 7: continue
						d.line((*P[e], *P[e + 1]), fill=(255, 255, 255) if white else UNDER if dn[e] else OPEN, width=wd)
						if not dn[e]: x, z = P[e + 1]; d.ellipse((x - wd / 2, z - wd / 2, x + wd / 2, z + wd / 2), fill=(255, 255, 255) if white else OPEN)
			N = res[f'{a:g} roll {b}'] = numbers(L); x = G + k * (f.w + gap); z = top + r * row + 58; D.text((x, z - 54), f'One per {a:g} km\u00b2, roll {b}', font=T(23, True), fill=W.INK); D.text((x, z - 24), f'{N["rivers"]} rivers, {N["km"]:.0f} km, {N["tunnel"] * 100:.0f} % in tunnels', font=T(17), fill=W.INK2); out.paste(im.resize((f.w, f.h), Image.LANCZOS), (x, z)); D.rectangle((x - 1, z - 1, x + f.w, z + f.h), outline=W.INK2)
	out.save(q.out, compress_level=9); print(q.out, out.size, f'{Path(q.out).stat().st_size / 1e6:.1f} MB; high lakes {nl}, ponds {np_}; wanted per landmass', {round(float(area[k])): [R[a, q.rolls[0]][1][k] for a in q.per] for k in big})
	print('hollows from y', HIGH, 'by width 40-120, 120-300, 300 up: brimful', np.histogram(full, (40, 120, 300, 1e9))[0], 'widest %.0f' % max(full), '; split', np.histogram([e[1] for e in every], (40, 120, 300, 1e9))[0], '; kept', np.histogram([e[1] for e in H], (40, 120, 300, 1e9))[0])
	for k, v in res.items(): print(k, {a: round(b, 2) for a, b in v.items()})
if __name__ == '__main__': main()
