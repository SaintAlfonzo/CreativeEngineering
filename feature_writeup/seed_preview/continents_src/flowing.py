# SPDX-License-Identifier: GPL-3.0-only
"""Flowing rivers, first layer (feature_writeup/plan_rivers.md, section 6.0): out of the lakes a little above sea level, down to water at sea
level. Two checks per lake: a very cheap way to any lower water, then the cheapest way to a river or lake, with a larger budget. Used by
water_net.py; the ground is one value per 20 blocks."""
import heapq, math
import numpy as np
import sea_rivers as S
from sea_rivers import W, N8, away, field

Q = 20
KN = dict(near=(600, 75000), far=(2400, 260000),         # longest way and most blocks dug: first check (sea, river or lake), second check (river or lake)
	south=.85, north=1.2, wander=.5, dig=45., bed=2, slope=.5,           # price by direction; strength of the bends; blocks dug per block of way that cost as much as the way itself; depth of the water; rise of the banks
	carve=6., roof=74, apart=60)                         # deepest extra cut that lets the water go down evenly; lowest water above a tunnel; blocks between two flowing rivers

def area(c, half): return 2 * half * (c + KN['bed']) + c * c / KN['slope']      # blocks dug per block of way, c = ground above the water

def even(top, low):                              # the evenest way down between two limits, both ends fixed: no stretch steeper than it has to be
	v = top.copy()
	for _ in range(40 * len(v)):
		for k in (1, 2): v[k:-1:2] = np.clip((v[k - 1:-2:2] + v[k + 1::2]) / 2, low[k:-1:2], top[k:-1:2])
	return v

def line(c, k=9):                                # cells -> points (z, x), one per 10 blocks
	c = np.array(c, float); ker = np.hanning(k + 2)[1:-1]; ker /= ker.sum(); t = np.pad(c, ((k // 2, k // 2), (0, 0)), 'edge'); t = np.stack([np.convolve(t[:, a], ker, 'valid') for a in (0, 1)], 1); t[0], t[-1] = c[0], c[-1]
	r = np.r_[0, np.cumsum(np.hypot(*np.diff(t, axis=0).T))] * Q; u = np.linspace(0, r[-1], max(3, round(r[-1] / 10) + 1)); return np.stack([np.interp(u, r, t[:, a]) for a in (0, 1)], 1) * Q + Q / 2 - (W.HZ, W.HX)

def at(y, p): a = np.clip((p + (W.HZ, W.HX)) / Q - .5, 0, np.array(y.shape) - 1.001); i, j = a.astype(int).T; u, v = (a - np.floor(a)).T; return (y[i, j] * (1 - v) + y[i, j + 1] * v) * (1 - u) + (y[i + 1, j] * (1 - v) + y[i + 1, j + 1] * v) * u

def search(y, lv, own, ends, shut, tunnel, rough, half, most):      # cheapest way from a lake to one of the ends
	length, dug = most; D = {c: 0. for c in own}; L = {c: float(lv) for c in own}; far = dict.fromkeys(own, 0.); cut = dict.fromkeys(own, 0.); prev = {}; q = [(0., c) for c in own]; done = set(); h, wd = y.shape; lake = set(own)
	while q:
		d, c = heapq.heappop(q)
		if c in done: continue
		done.add(c)
		if ends[c]:
			p = [c]
			while p[-1] in prev: p.append(prev[p[-1]])
			return p[::-1]
		for a, b, t in N8:
			e = (c[0] + a, c[1] + b)
			if not (0 <= e[0] < h and 0 <= e[1] < wd) or e in done or e in lake or shut[e]: continue
			l = 62. if ends[e] else max(62., min(L[c], y[e] - 1)); n = far[c] + t * Q; o = cut[c] + (0 if ends[e] else area(max(0., y[e] - l), half) * t * Q)
			if n > length or o > dug or tunnel[e] and l < KN['roof'] and not ends[e]: continue
			x = d + t * Q * ((KN['south'] if a > 0 else KN['north'] if a < 0 else 1) * rough[e] + (0 if ends[e] else max(0., area(max(0., y[e] - l), half) - area(0, half)) / KN['dig']))
			if x < D.get(e, 1e18): D[e] = x; L[e] = l; far[e] = n; cut[e] = o; prev[e] = c; heapq.heappush(q, (x, e))

def rivers(w, roll, y, sea, lake, river, tunnel, high):      # y: ground with all lakes and valleys; lake, river: at sea level; high: (cells of a lake, its level, its width) -> one entry per lake
	rng = np.random.default_rng([w.no, roll, 71]); rough = np.exp(KN['wander'] * (field(rng, y.shape, 14) + .6 * field(rng, y.shape, 9))); still = np.zeros(y.shape, bool); out = []
	for c, _, _ in high: still[tuple(c.T)] = True
	still = away(still, 2) <= 1.5; busy = np.zeros(y.shape, bool)
	for n in sorted(range(len(high)), key=lambda n: high[n][1]):
		c, lv, wide = high[n]; half = float(np.clip(wide / 50, 4, 8)); own = [tuple(v) for v in c.tolist()]; shut = still | busy; mine = np.zeros(y.shape, bool); mine[tuple(c.T)] = True; shut &= away(mine, 3) > 2; e = dict(lake=n, level=lv, wide=wide, half=half, check=0); out.append(e)
		for k, (ends, closed, (length, dug)) in enumerate(((sea | lake | river, shut, KN['near']), (lake | river, shut | sea, KN['far']))):
			p = search(y, lv, own, ends, closed, tunnel, rough, half, (length, .7 * dug))      # the bends of the finished river cost a little more
			if not p or len(p) < 3: continue
			z = line(p); g = at(y, z); top = np.minimum.accumulate(np.minimum(g - 1, lv)); top[0] = lv; top = np.maximum(top, 62); top[-1] = 62; s = np.arange(len(z)) * 10.; low = np.maximum(top - KN['carve'] * np.minimum(s / 100, 1), 62); v = even(top, low); i = p[-1]; all_ = float(sum(area(np.maximum(g - v, 0), half)) * 10)
			if all_ <= dug: break
		else: continue
		e.update(check=k + 1, points=z, water=v, length=round(s[-1]), dug=round(all_), cut=round(float((g - v).max()), 1), steep=round(float((v[:-1] - v[1:]).max() / 10), 2), end='lake' if lake[i] else 'river' if river[i] else 'sea')
		for a in p: busy[a] = True
		busy = away(busy, 4) * Q <= KN['apart']
	return out
