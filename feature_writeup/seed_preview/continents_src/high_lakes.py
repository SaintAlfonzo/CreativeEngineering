# SPDX-License-Identifier: GPL-3.0-only
"""Lakes a little above sea level (feature_writeup/plan_rivers.md, section 6.0): set on flat ground after the rivers at sea level. Shore and bed are
those of a sea level lake at the same spot (lake_basins.py), lifted to the height of the ground there. Used by water_net.py.

  python3 high_lakes.py patches LAYERS.npz SITES.npz OUT.npz          layers of lake_basins.py build; sites: z, x, radius, stretch, angle, number, level
"""
import sys, stat, os, math
from pathlib import Path
import numpy as np
from scipy import ndimage as N
HERE = Path(__file__).resolve().parent; ROOT = HERE.parents[2]; STEP = 5
KN = dict(plateau=(150, 14, 110, .67), per=12., widest=560, narrow=130, low=64, high=92, relief=9, top=156, steep=(100, 12, 156, 30), rise=(85, .4, 156, 1.), close=(100, 350, 120, 120), small=(100, 560, 156, 260), ridge=350, shore=350, river=260, apart=700)
# plateau: lowest ground, largest difference within 200 blocks, least width of the flat core, share with a lake; square kilometers of land per lake, width, height of the water, [extra lakes: highest water (the tree line), largest difference of the ground by height, from this height this share of the usual rate, rising up to the tree line; to fall again above it; least distance to a range line by height; widest by height], largest difference of the ground around it (the middle 80 %), least distance of its shore to a range line, the sea, a river, another lake (blocks)

def sites(w, roll, g, sea, low, mass, only, ridge, busy, dense=1.):      # on the grid of the search; ridge, busy: blocks to a range line and to the nearest river
	import sea_rivers as S; W = S.W; C = S.C; apart = KN['apart'] / (2 if dense > 1 else 1); shore = S.away(sea, 30) * C; lake = S.away(low, 40) * C; out = []
	for k, up in [(k, False) for k in sorted(only)] + [(k, True) for k in sorted(only)]:      # the usual lakes, then extra ones higher up
		rng = np.random.default_rng([w.no, roll, 63 if up else 61, int(k)]); lo, hi, flat = (KN['rise'][0], KN['top'], 0) if up else (KN['low'], KN['high'], KN['relief']); P = np.argwhere((mass == k) & (g >= lo + 1) & (g <= hi + 4) & (ridge > (np.interp(g, KN['close'][::2], KN['close'][1::2]) if up else KN['ridge'])) & (shore > KN['shore']) & (busy > KN['river'])); want = round(((mass == k).sum() if not up else np.interp(g[(mass == k) & (g > lo) & (g <= hi + 4)], KN['rise'][::2], KN['rise'][1::2]).sum()) * C * C / 1e6 / KN['per'] * dense + rng.uniform(-.4, .4)); got = 0
		for i, j in P[rng.permutation(len(P))[:600 * max(want, 1)]] if len(P) else []:
			if got >= want: break
			at_ = lambda k: float(np.interp(g[i, j], KN[k][::2], KN[k][1::2])); R = .5 * math.exp(rng.uniform(math.log(KN['narrow']), math.log(at_('small') if up else KN['widest']))); n = math.ceil(1.6 * R / C)
			if shore[i, j] < R + KN['shore'] or busy[i, j] < R + KN['river'] or ridge[i, j] < min((at_('close') if up else KN['ridge']) + R / 2, 590) or lake[i, j] < min(R + apart, 1550) or any(math.hypot(i - a, j - b) * C < R + r + apart for a, b, r in [e[:3] for e in out]): continue
			zz, xx = np.mgrid[-n:n + 1, -n:n + 1]; d = np.hypot(zz, xx) * C; z, x = (zz + i).clip(0, g.shape[0] - 1), (xx + j).clip(0, g.shape[1] - 1); v = g[z, x]; a, b = np.quantile(v[d <= 1.6 * R], (.1, .9)); lv = math.floor(np.quantile(v[(d >= .9 * R) & (d <= 1.6 * R)], .1)) - 1
			if b - a > (at_('steep') if up else flat) or not lo <= lv <= hi: continue
			out.append((i, j, R, rng.uniform(1, 1.7), rng.uniform(0, math.pi), lv)); got += 1
	flat = N.maximum_filter(g, 5) - N.minimum_filter(g, 5) <= KN['plateau'][1]; L, m = N.label(flat & (g >= KN['plateau'][0]) & np.isin(mass, list(only))); rng = np.random.default_rng([w.no, roll, 67])      # plateaus (RIV-151): a large lake on two of three, whatever the distance to a range
	for k in range(1, m + 1):
		P = np.argwhere(L == k); wide = 2 * math.sqrt(len(P) * C * C / math.pi)
		if wide < KN['plateau'][2] or rng.random() > KN['plateau'][3]: continue
		d = N.distance_transform_edt(L == k); i, j = np.unravel_index(d.argmax(), d.shape); R = float(np.clip((d[i, j] * C + 90) * .6, 60, 190)); zz, xx = np.mgrid[-6:7, -6:7]; v = g[(zz + i).clip(0, g.shape[0] - 1), (xx + j).clip(0, g.shape[1] - 1)][np.hypot(zz, xx) * C <= 1.4 * R]
		if all(math.hypot(i - a, j - b) * C > R + r + 200 for a, b, r in [e[:3] for e in out]): out.append((i, j, R, rng.uniform(1, 1.5), rng.uniform(0, math.pi), math.floor(np.quantile(v, .1)) - 1))
	return np.array([((i + .5) * C - W.HZ, (j + .5) * C - W.HX, R, st, an, n, lv) for n, (i, j, R, st, an, lv) in enumerate(out)]).reshape(-1, 7)

def reach(e): return 20 * math.ceil((2.6 * e[2] * math.sqrt(e[3]) + 150) / 20)      # half the side of a patch

def one(q):                                      # ground of one patch without and with the basin -> how much lower it gets, the lake, its level
	import lake_basins as B, sea_rivers as S
	s, a, e, n, tag = q; G = B.programs(); z0, x0 = e[0] - reach(e), e[1] - reach(e); c = ((z0 + G.WB / 2) / 50, (x0 + G.WB / 2) / 50); dip = B.dips(G, s, a, [(e[:2], e[2], (e[3], e[4]))], np.random.default_rng([s % 2**32, n, 62])); p = B.window((s, *c, 2 * reach(e) // STEP, STEP, a, f'h{tag}_a')); d = B.window((s, *c, 2 * reach(e) // STEP, STEP, (a[0] + dip, a[1], a[2]), f'h{tag}_b')) - p
	lv = int(e[6]); m = len(p) // 2; zz, xx = np.mgrid[:len(p), :len(p)]; far = np.hypot(zz - m, xx - m) * STEP
	while lv >= KN['low']:                         # lower until the shore closes
		y = np.minimum(p, p + d + lv - 62); L, k = S.label(y < lv + .5); near = L[(far < .5 * e[2]) & (L > 0)]; hit = np.bincount(near).argmax() if len(near) else 0; lake = L == hit
		if not hit: return None
		edge = lake[0].any() or lake[-1].any() or lake[:, 0].any() or lake[:, -1].any(); size = lake.sum() * STEP ** 2 / (math.pi * e[2] ** 2)
		if not edge and size < 2: return (d.astype(np.float32), lake, lv) if size > .25 else None
		lv -= 1
	return None

def patches(layers, src, dst):
	from multiprocessing import Pool
	import lake_basins as B
	L = np.load(layers); E = np.load(src)['sites']; G = B.programs(); s = int(L['seed'][0]); a = B.shape(G, s); a = (a[0] + L['dip'], a[1], a[2]); out = {}
	with Pool(max(1, min(3, len(E)))) as P: R = P.map(one, [(s, a, e, int(e[5]), f'{os.getpid()}_{k}') for k, e in enumerate(E)], 1)
	for e, r in zip(E, R):
		if r: out |= {f'd{int(e[5])}': r[0], f'm{int(e[5])}': r[1], f'v{int(e[5])}': np.array([e[0] - reach(e), e[1] - reach(e), r[2]])}
	np.savez_compressed(dst, **out); print(f'{len(E)} lakes above sea level, {len(out) // 3} stand; levels asked and kept', [(int(e[6]), r[2] if r else None) for e, r in zip(E, R)], flush=True)

if __name__ == '__main__': sys.path[:0] = [str(HERE), str(ROOT / 'tools')]; patches(*[str(Path(v).resolve()) for v in sys.argv[2:5]])
