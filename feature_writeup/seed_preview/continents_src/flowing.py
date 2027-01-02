# SPDX-License-Identifier: GPL-3.0-only
"""Elevated rivers (feature_writeup/plan_rivers.md, section 6.0): out of the lakes above sea level, level for as long as possible, then a short
sharp drop to the next level stretch. Three checks per lake: a very cheap way to any lower water, the cheapest way to a river or lake with a
larger budget, and a tunnel down into an underground river. Used by
water_net.py; the ground is one value per 20 blocks."""
import heapq, math
import numpy as np
import sea_rivers as S
from sea_rivers import W, N8, away, field

Q = 20
KN = dict(near=(600, 75000), far=(2400, 260000),         # longest way and most blocks dug: first check (sea, river or lake), second check (river or lake)
	south=.85, north=1.2, wander=.5, dig=45., bed=2, slope=.5,           # price by direction; strength of the bends; blocks dug per block of way that cost as much as the way itself; depth of the water; rise of the banks
	roof=74, beside=4.,
	higher=(80, 25, 3000), deep=12, drop=6, start=8000, step=300, drain=(90, 20, 5), gorge=18)                         # lowest water above a tunnel; price factor right beside another flowing river;
	# above this height so many blocks longer and more dug per block of height in the second check; deepest cut that keeps a stretch level, most blocks of fall per 10 blocks of way, blocks dug that one more drop may save, price of 10 blocks of drop (many times as much where they fall less than 3 blocks); lowest water that may drain into an underground river, how exact the 45 degrees are, least rock above that tunnel; deepest cut of the way, deeper ones for the sake of level water cost many times as much

def area(c, half): return 2 * half * (c + KN['bed']) + c * c / KN['slope']      # blocks dug per block of way, c = ground above the water

def even(top, low):                              # the evenest way down between two limits, both ends fixed: no stretch steeper than it has to be
	v = top.copy()
	for _ in range(40 * len(v)):
		for k in (1, 2): v[k:-1:2] = np.clip((v[k - 1:-2:2] + v[k + 1::2]) / 2, low[k:-1:2], top[k:-1:2])
	return v

def steps(top, g, lv, to, half):                 # the water from one end to the other: as few drops as the digging allows, and short ones
	H = np.arange(to, lv + 1); n = len(H); most = np.minimum.accumulate(np.minimum(top, lv)); best = np.full(n, 1e15); best[-1] = 0; fall = np.full(n, 1e15); back = []
	for i in range(1, len(top)):
		f = np.full(n, 1e15); k_ = np.zeros(n, int)
		for k in range(1, KN['drop'] + 1):
			if k >= n: break
			c = np.full(n, 1e15); c[:-k] = np.minimum(best[k:] + KN['start'], fall[k:]) + KN['step'] * (1 + 20 * max(0, 3 - k)); m = c < f; f[m] = c[m]; k_[m] = k
		b = np.minimum(best, fall); dig = np.array([area(v, half) * 10 * (1 + max(0, v - KN['gorge'])) for v in np.maximum(g[i] - H, 0)]) if g[i] < 1e3 else np.zeros(n); dig = np.where((H > max(most[i], to)) | (H < min(max(most[i] - KN['deep'], to), lv)) & (i < len(top) - 1), 1e15, dig)
		back.append((k_, fall < best, np.array([fall[j + k] <= best[j + k] + KN['start'] if 0 < k and j + k < n else False for j, k in enumerate(k_)]))); best, fall = b + dig, f + dig
	j = 0; down = fall[0] < best[0]
	if min(best[0], fall[0]) >= 1e14: return None
	v = [H[0]]
	for k_, was, went in back[::-1]:
		if down: down, j = bool(went[j]), j + k_[j]
		else: down = bool(was[j])
		v.append(H[j])
	return np.array(v[::-1], float)

def line(c, k=9):                                # cells -> points (z, x), one per 10 blocks
	c = np.array(c, float); ker = np.hanning(k + 2)[1:-1]; ker /= ker.sum(); t = np.pad(c, ((k // 2, k // 2), (0, 0)), 'edge'); t = np.stack([np.convolve(t[:, a], ker, 'valid') for a in (0, 1)], 1); t[0], t[-1] = c[0], c[-1]
	r = np.r_[0, np.cumsum(np.hypot(*np.diff(t, axis=0).T))] * Q; u = np.linspace(0, r[-1], max(3, round(r[-1] / 10) + 1)); return np.stack([np.interp(u, r, t[:, a]) for a in (0, 1)], 1) * Q + Q / 2 - (W.HZ, W.HX)

def at(y, p): a = np.clip((p + (W.HZ, W.HX)) / Q - .5, 0, np.array(y.shape) - 1.001); i, j = a.astype(int).T; u, v = (a - np.floor(a)).T; return (y[i, j] * (1 - v) + y[i, j + 1] * v) * (1 - u) + (y[i + 1, j] * (1 - v) + y[i + 1, j + 1] * v) * u

def search(y, lv, own, ends, stand, shut, tunnel, rough, half, most, drain=None):      # cheapest way from a lake to one of the ends
	length, dug = most; D = {c: 0. for c in own}; L = {c: float(lv) for c in own}; far = dict.fromkeys(own, 0.); cut = dict.fromkeys(own, 0.); prev = {}; q = [(0., c) for c in own]; done = set(); h, wd = y.shape; lake = set(own)
	while q:
		d, c = heapq.heappop(q)
		if c in done: continue
		done.add(c)
		if ends[c] or drain and c not in lake and drain(c, L[c]):
			p = [c]
			while p[-1] in prev: p.append(prev[p[-1]])
			return p[::-1]
		for a, b, t in N8:
			e = (c[0] + a, c[1] + b)
			if not (0 <= e[0] < h and 0 <= e[1] < wd) or e in done or e in lake or shut[e] or ends[e] and stand[e] > L[c]: continue
			l = float(stand[e]) if ends[e] else max(62., min(L[c], y[e] - 1)); n = far[c] + t * Q
			if not ends[e] and y[e] - l > KN['gorge']: continue
			o = cut[c] + (0 if ends[e] else area(max(0., y[e] - l), half) * t * Q)
			if n > length or o > dug or tunnel[e] and l < KN['roof'] and not ends[e]: continue
			x = d + t * Q * ((KN['south'] if a > 0 else KN['north'] if a < 0 else 1) * rough[e] + (0 if ends[e] else max(0., area(max(0., y[e] - l), half) - area(0, half)) / KN['dig']))
			if x < D.get(e, 1e18): D[e] = x; L[e] = l; far[e] = n; cut[e] = o; prev[e] = c; heapq.heappush(q, (x, e))

def stairs(v):                                   # share of a river that is level, its longest level stretch, its drops
	e = np.flatnonzero(np.diff(np.r_[1, np.diff(v) != 0, 1].astype(int))); flat = [(a, b) for a, b in zip(e[::2], e[1::2])]; return dict(flat=round(sum(b - a for a, b in flat) / (len(v) - 1), 2), longest=int(max((b - a for a, b in flat), default=0) * 10), drops=int((np.diff(np.r_[0, np.diff(v) != 0].astype(int)) == 1).sum()))

def rivers(w, roll, y, sea, lake, river, tunnel, high, under):      # y: ground with all lakes and valleys; lake, river: at sea level; under: points (row, column) of the underground rivers; high: (cells of a lake, its level, its width) -> one entry per lake
	rng = np.random.default_rng([w.no, roll, 71]); rough = np.exp(KN['wander'] * (field(rng, y.shape, 14) + .6 * field(rng, y.shape, 9))); out = []; y = y.copy()
	stand = np.where(sea | lake | river, 62., -1.); kind = np.where(lake, 1, np.where(river, 2, 0)); flows = np.zeros(y.shape, bool)
	for c, lv, _ in high: stand[tuple(c.T)] = lv; kind[tuple(c.T)] = 3
	sink = {}; U = np.array(under, float).reshape(-1, 2)
	def drain(c, l):                             # can the water leave this cell through a tunnel at 45 degrees into an underground river that is there already
		if l < KN['drain'][0] or not len(U): return False
		r = np.hypot(*(U - c).T) * Q; k = np.flatnonzero(abs(r - (l - 62)) <= KN['drain'][1])
		for m in k[np.argsort(abs(r[k] - (l - 62)))][:6]:
			if all(y[tuple(np.round(c + (U[m] - c) * s).astype(int))] >= l - (l - 62) * s + KN['drain'][2] + 3 for s in (.25, .5, .75, 1)): sink[c] = U[m]; return True
		return False
	for n in sorted(range(len(high)), key=lambda n: high[n][1]):
		c, lv, wide = high[n]; half = float(np.clip(wide / 50, 4, 8)); own = [tuple(v) for v in c.tolist()]; mine = np.zeros(y.shape, bool); mine[tuple(c.T)] = True; up = (stand > lv - 1) & ~mine; shut = away(up, 2) <= 1.5; shut &= away(mine, 3) > 2; shut |= up; low = (kind >= 3) & (stand >= 62) & ~up & ~mine; price = rough * (1 + KN['beside'] * np.clip(1 - away(flows, 6) / 6, 0, 1)); e = dict(lake=n, level=lv, wide=wide, half=half, check=0); out.append(e)
		more = max(lv - KN['higher'][0], 0); far = (KN['far'][0] + more * KN['higher'][1], KN['far'][1] + more * KN['higher'][2])
		for k, (ends, closed, (length, dug)) in enumerate(((sea | lake | river | low, shut, KN['near']), (lake | river | low, shut | sea, far), (np.zeros(y.shape, bool), shut | sea | (stand >= 0) & ~mine, far))):
			p = search(y, lv, own, ends, stand, closed, tunnel & (k < 2), price, half, (length, .7 * dug), drain if k == 2 else None)      # the bends of the finished river cost a little more
			if not p or len(p) < 3: continue
			i = p[-1]; z = line(p); to = math.floor(stand[i]) if k < 2 else 0; q = tuple(np.floor((z + (W.HZ, W.HX)) / Q).astype(int).clip(0, np.array(y.shape) - 1).T); g = np.where(stand[q] < 0, at(y, z), np.minimum(at(y, z), stand[q])); top = np.minimum.accumulate(np.minimum(np.where(stand[q] < 0, g, 1e3) - 1, lv)); top[0] = lv
			if k == 2: to = math.floor(top[-1])
			falls = False
			if k == 0 and kind[i] == 0:                  # the sea behind a cliff: the river keeps its height up to the edge and falls (RIV-44, RIV-127, RIV-146)
				dry = np.flatnonzero(g >= 68); lip = int(dry[-1]) if len(dry) else 0; edge_ = math.floor(top[:lip + 1].min()) if lip > 5 else 0
				if edge_ >= 69: falls = True; to = edge_; n_ = min(lip + 5, len(z)); z, g, top = z[:n_], np.r_[g[:lip + 1], np.full(n_ - lip - 1, g[lip])], np.full(n_, 1e3); q = tuple(v[:n_] for v in q); top[:lip + 1] = np.minimum.accumulate(np.minimum(g[:lip + 1] - 1, lv)); top[lip + 1:] = top[lip]; top[0] = lv
			if to > 62 and (to - top).max() > 1.5 or k == 2 and to < KN['drain'][0]: continue
			top = np.maximum(top, to); top[-1] = to; s = np.arange(len(z)) * 10.; v = steps(top + 1e-6, np.where(stand[q] < 0, g, 1e3), int(lv), int(to), half)
			if v is None: continue
			all_ = float(sum(area(np.maximum(g - v, 0), half)) * 10)
			if all_ <= dug and not flows[q][:-8].any(): break
		else: continue
		e.update(check=k + 1, points=z, water=v, length=round(s[-1]), dug=round(all_), cut=round(float((g - v).max()), 1), steep=round(float((v[:-1] - v[1:]).max() / 10), 2), end=('sea', 'lake', 'river', 'high lake', 'flowing river')[kind[i]] if k < 2 else 'tunnel', **stairs(v), falls=falls, to_lake=next((m for m, (c_, _, _) in enumerate(high) if k < 2 and kind[i] == 3 and (c_ == i).all(1).any()), None), **({'down': sink[i], 'to': to} if k == 2 else {}))
		for a, l in zip(zip(*[v_.tolist() for v_ in q]), v):
			if stand[a] < 0: stand[a] = l; kind[a] = 4; flows[a] = True; y[a] = min(y[a], l + 1)
	return out
