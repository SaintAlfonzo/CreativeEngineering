# SPDX-License-Identifier: GPL-3.0-only
"""Ponds below the lakes that lie above sea level (feature_writeup/plan_rivers.md, section 6.0). Every lake looks around for places lower than
its own water: hollows the ground already has first, a dent in flat ground where there are none. Used by water_net.py.

  python3 ponds.py patches LAYERS.npz SITES.npz OUT.npz          fine ground around the places; layers of lake_basins.py build; sites: z, x
"""
import sys, stat, os, heapq, math
from pathlib import Path
import numpy as np
HERE = Path(__file__).resolve().parent; ROOT = HERE.parents[2]; STEP, HALF, Q = 5, 160, 20
KN = dict(near=(120, 650), below=2, want=(.3, .4, .3), widest=130, narrow=30, depth=1.5, water=110, apart=260, clear=90, far=(300, 600, 250), flat=6, sink=3, dent=(3.5, 5.5), radius=(22, 42), roof=70,
	source=(62, .1, 100, .5), spare=1.35, top=100, around=10)
# blocks from the shore of the lake, least blocks below its water, chance of 1, 2, 3 ponds per lake, widest and narrowest pond, least depth of a hollow, least distance to other water, to
# another pond and to a stream that is already planned (blocks), distance from lake, pond, stream at which a place is no longer worse for being near them, largest difference of flat ground around a dent, how much deeper than usual a dent may lie to get below its lake, depth and radius of a dent, lowest pond above a tunnel;
# source ponds: per square kilometer at y 62 and at y 100 (goes on rising up to the tree line later), spots drawn per pond wanted (the rest have no way down), highest water, cells around a drawn spot in which a place is looked for

def flood(y):                                    # height at which every spot would spill over the edge of the patch
	h, w = y.shape; Y = y.tolist(); F = [[math.inf] * w for _ in range(h)]; q = []
	for i in range(h):
		for j in range(w) if i in (0, h - 1) else (0, w - 1): F[i][j] = Y[i][j]; q.append((Y[i][j], i, j))
	heapq.heapify(q)
	while q:
		v, i, j = heapq.heappop(q)
		for k, l in ((i - 1, j), (i + 1, j), (i, j - 1), (i, j + 1), (i - 1, j - 1), (i - 1, j + 1), (i + 1, j - 1), (i + 1, j + 1)):
			if 0 <= k < h and 0 <= l < w and F[k][l] == math.inf: F[k][l] = max(v, Y[k][l]); heapq.heappush(q, (F[k][l], k, l))
	return np.array(F)

def fill(y, F, spot, s, top=999):                        # water in the hollow around its deepest spot: as high as the shore allows, lower until it is no wider than a pond
	import sea_rivers as S
	lv = min(math.floor(F[spot] - .5), top)
	while lv > y[spot] + .5:
		L, _ = S.label(y < lv + .5); m = L == L[spot]; edge = m[0].any() or m[-1].any() or m[:, 0].any() or m[:, -1].any(); wide = 2 * math.sqrt(m.sum() * s * s / math.pi)
		if not edge and wide <= KN['widest']: return m, lv, wide
		lv -= 1

def places(w, roll, y, stand, tunnel, high, way):      # y, stand: ground and height of the water by cell (-1: dry); way(lake, cells, level) -> can a stream get there -> z, x, lake, dent (0: natural hollow), radius
	import sea_rivers as S; W = S.W; out = []; paths = np.full((1, 2), -1e6); r1 = math.ceil((KN['near'][1] + 200) / Q); wet = S.away((stand >= 0) | w.sea, 8) * Q; span = lambda c, r: (slice(max(c[0] - r, 0), c[0] + r + 1), slice(max(c[1] - r, 0), c[1] + r + 1))
	for n in sorted(range(len(high)), key=lambda n: high[n][1]):
		c, lv, wide = high[n]; rng = np.random.default_rng([w.no, roll, 81, *c[0].tolist()]); want = 1 + rng.choice(3, p=KN['want']); got = 0; (i0, j0), (i1, j1) = np.maximum(c.min(0) - r1, 0), c.max(0) + r1; at = (slice(i0, i1), slice(j0, j1)); g = y[at]; lake = np.zeros(g.shape, bool); lake[tuple((c - (i0, j0)).T)] = True; far = S.away(lake, r1) * Q; F = flood(g); ring = (far >= KN['near'][0]) & (far <= KN['near'][1]) & (stand[at] < 0) & ~w.sea[at]; C = []
		L, k = S.label((F - g >= KN['depth']) & (stand[at] < 0))
		for v in range(1, k + 1):                    # hollows of the ground
			P = np.argwhere(L == v); s = tuple(P[g[tuple(P.T)].argmin()]); q = fill(g, F, s, Q) if ring[s] else None
			if q and q[2] >= KN['narrow'] and KN['below'] <= lv - q[1] and q[1] >= 63: C.append((0, s, q[1], 0., q[2] / 2))
		flat = np.argwhere(ring); flat = flat[rng.permutation(len(flat))[:400]]
		def dents():
			for s in flat:
				v = g[span(s, 4)]; a, b = np.quantile(v, (.1, .9)); h = min(math.floor(a) - 1, lv - KN['below']); more = math.floor(a) - 1 - h
				if b - a <= KN['flat'] and more <= KN['sink'] and h >= 63: yield 0, tuple(s), h, rng.uniform(*KN['dent']) + more, rng.uniform(*KN['radius'])
		def worse(s):                            # the nearer to the lake, other ponds and planned streams, the worse
			p = np.array(s) + (i0, j0); return max(0, 1 - far[tuple(s)] / KN['far'][0]) + 1.5 * sum(max(0, 1 - math.hypot(*(p - e[0])) * Q / KN['far'][1]) for e in out) + max(0, 1 - np.hypot(*(paths - p).T).min() * Q / KN['far'][2])
		for some in (C, list(dents())):
			some = [(rng.uniform(0, .4), *e[1:]) for e in some]; tries = 0
			while some and got < want and tries < 12:
				e = min(some, key=lambda e: e[0] + worse(e[1])); some.remove(e); _, s, h, dent, R = e; p = (s[0] + i0, s[1] + j0)
				if wet[p] < KN['water'] + (0 if far[s] > KN['water'] + 30 else -KN['water']) or h < KN['roof'] and tunnel[span(p, 3)].any() or any(math.hypot(p[0] - a, p[1] - b) * Q < KN['apart'] + R for a, b in [e[0] for e in out]) or np.hypot(*(paths - p).T).min() * Q < KN['clear'] + R: continue
				tries += 1; r = way(n, p, h)
				if r: out.append((p, n, dent, R)); got += 1; paths = np.concatenate([paths, (r['points'] + (W.HZ, W.HX)) / Q])
	return np.array([((a + .5) * Q - W.HZ, (b + .5) * Q - W.HX, n, dent, R) for (a, b), n, dent, R in out]).reshape(-1, 5)

def sources(w, roll, y, stand, tunnel, land, way, hold):       # source ponds: drawn over all the land, more of them the higher it is; way(cell, level) -> can a stream leave there; hold(cell, level): it stands, higher ones may run into it -> as places(), lake -1
	import sea_rivers as S; W = S.W; rng = np.random.default_rng([w.no, roll, 86]); a = KN['source']; out = []; draw = rng.random(y.shape) / (np.interp(y, a[::2], a[1::2]) * KN['spare'] * Q * Q / 1e6); P = np.argwhere((draw < 1) & land & (y <= KN['top'] + 6)); wet = S.away((stand >= 0) | w.sea, 20) * Q; n = KN['around']
	for i, j in P[np.argsort(y[tuple(P.T)])]:
		if min(i, j, y.shape[0] - 1 - i, y.shape[1] - 1 - j) < n + 8: continue
		c = np.random.default_rng([w.no, roll, 87, int(i), int(j)]); m = n + 7; at = (slice(i - m, i + m + 1), slice(j - m, j + m + 1)); g = y[at]; F = flood(g); zz, xx = np.mgrid[-m:m + 1, -m:m + 1]; far = np.hypot(zz, xx); C = []; L, k = S.label((F - g >= KN['depth']) & (stand[at] < 0))
		for v in range(1, k + 1):
			Z = np.argwhere(L == v); s = tuple(Z[g[tuple(Z.T)].argmin()]); q = fill(g, F, s, Q) if far[s] <= n else None
			if q and q[2] >= KN['narrow'] and 63 <= q[1] <= KN['top']: C.append((far[s], s, q[1], 0., q[2] / 2))
		C.sort(); flat = np.argwhere((far <= n) & (stand[at] < 0)); flat = flat[np.argsort(far[tuple(flat.T)])]
		def dents():
			for s in flat[::3]:
				v = g[max(s[0] - 3, 0):s[0] + 4, max(s[1] - 3, 0):s[1] + 4]; lo, hi = np.quantile(v, (.1, .9)); h = math.floor(lo) - 1
				if hi - lo <= KN['flat'] and 63 <= h <= KN['top']: yield 0, tuple(s), h, c.uniform(*KN['dent']), c.uniform(*KN['radius'])
		done = False
		for some in (C, dents()):
			tries = 0
			for _, s, h, dent, R in some:
				p = (s[0] + i - m, s[1] + j - m)
				if done or tries >= 4: break
				if wet[p] < KN['water'] + R or h < KN['roof'] and tunnel[p[0] - 3:p[0] + 4, p[1] - 3:p[1] + 4].any() or any(math.hypot(p[0] - e[0][0], p[1] - e[0][1]) * Q < KN['apart'] + R + e[3] for e in out): continue
				tries += 1
				if way(p, h): out.append((p, -1, dent, R)); hold(p, h); done = True
	return np.array([((a + .5) * Q - W.HZ, (b + .5) * Q - W.HX, n, dent, R) for (a, b), n, dent, R in out]).reshape(-1, 5), len(P)

def settle(w, roll, E, ground, high_):           # fine ground -> the ponds that hold water: corner, dent, water, level, width, natural or not, lake
	import sea_rivers as S; out = []; zz, xx = np.mgrid[:2 * HALF // STEP, :2 * HALF // STEP]; far = np.hypot(zz + .5 - HALF / STEP, xx + .5 - HALF / STEP) * STEP
	for (z, x, n, dent, R), y in zip(E, ground):
		y = y.astype(float); z0, x0 = z - HALF, x - HALF
		for d, _, (zl, xl, lv) in high_:             # the basins of the lakes lower the ground around them
			i, j = round((zl - z0) / STEP), round((xl - x0) / STEP); a, b, c, e = max(i, 0), min(i + len(d), len(y)), max(j, 0), min(j + d.shape[1], len(y))
			if a < b and c < e: y[a:b, c:e] = np.minimum(y[a:b, c:e], y[a:b, c:e] + d[a - i:b - i, c - j:e - j] + lv - 62)
		rng = np.random.default_rng([w.no, roll, 82, int(z + W_HZ()), int(x + W_HX())]); q = np.clip((far / max(R, 1) * np.exp(.3 * S.field(rng, y.shape, 9)) - .5) / 1.2, 0, 1); low = dent * (1 - q * q * (3 - 2 * q)); g = y - low; F = flood(g); D = np.where(far < (R + 15 if dent else 70), F - g, 0); s = np.unravel_index(D.argmax(), D.shape); r = fill(g, F, s, STEP, high_[int(n)][2][2] - KN['below'] if n >= 0 else KN['top']) if D[s] >= 1 else None
		if r and r[2] >= KN['narrow'] - 6 and r[1] >= 63: out.append((z0, x0, low, r[0], r[1], r[2], not dent, int(n)))
	return out
def W_HZ(): import sea_rivers as S; return S.W.HZ
def W_HX(): import sea_rivers as S; return S.W.HX

def one(q):
	import lake_basins as B
	s, a, (z, x), tag = q; G = B.programs(); return B.window((s, (z - HALF + G.WB / 2) / 50, (x - HALF + G.WB / 2) / 50, 2 * HALF // STEP, STEP, a, f'p{tag}')).astype(np.float32)

def patches(layers, src, dst):
	from multiprocessing import Pool
	import lake_basins as B
	L = np.load(layers); E = np.load(src)['sites']; G = B.programs(); s = int(L['seed'][0]); a = B.shape(G, s); a = (a[0] + L['dip'], a[1], a[2])
	with Pool(max(1, min(3, len(E)))) as P: np.savez_compressed(dst, ground=np.array(P.map(one, [(s, a, tuple(e[:2]), f'{os.getpid()}_{k}') for k, e in enumerate(E)], 1)))

if __name__ == '__main__': sys.path[:0] = [str(HERE), str(ROOT / 'tools')]; patches(*[str(Path(v).resolve()) for v in sys.argv[2:5]])
