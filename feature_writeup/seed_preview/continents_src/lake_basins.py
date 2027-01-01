# SPDX-License-Identifier: GPL-3.0-only
"""Sea level lakes made by the terrain itself (feature_writeup/plan_rivers.md, section 6.0): the value that makes the oceans is lowered at a
spot inland, and the pack's own noises draw shore and bed. Needs the programs of this folder set up (tools/.world_map/source.txt).

  python3 lake_basins.py build SEED_NUMBER ROLL LAYERS.npz OUT.npz          layers with the new basins, and the lowering itself (key `dip`)
  python3 lake_basins.py ground X0 Z0 X1 Z1 STEP OUT_OF_BUILD.npz OUT.npz   finer ground of one section, as detail.py
"""
import sys, stat, os, math, time
from pathlib import Path
import numpy as np
HERE = Path(__file__).resolve().parent; ROOT = HERE.parents[2]
KN = dict(land=.7, pair=.65, near=2600, large=350, widest=600, huge=.12, huge_widest=1000, low=90, coast=300, apart=450, value=-.262)
# chance that a lake of the old design becomes a basin; chance that a large basin without company gets a second one, and how far away at most; width of a large one; widest, chance and
# width of a huge one; highest ground around a spot; least distance to the sea and between two shores (blocks); value in the middle of a basin (coast: -0.22, inland median 0.13)

def sites(no, roll, L):                          # where the ground is lowered: (z, x, radius, stretch, angle)
	import sea_rivers as S; W = S.W; w = type('w', (), {})(); w.no = no; y = L['height'].astype(np.float32); sea, lake = L['sea'], L['lake']; rng = np.random.default_rng([no, roll, 51]); Q = 20; two = lambda a: a.reshape(a.shape[0] // 2, 2, a.shape[1] // 2, 2).mean((1, 3))
	g = two(W.blur(W.grow(y, ~sea & ~lake, 40), 1)); s2 = two(sea) > .5; shore = S.away(s2, 40) * S.C; near = np.zeros(sea.shape, bool); r = L['ridges']; near[np.clip((r[:, 0] + W.HZ) / Q, 0, sea.shape[0] - 1).astype(int), np.clip((r[:, 1] + W.HX) / Q, 0, sea.shape[1] - 1).astype(int)] = True; ridge = S.away(two(near) > 0, 15) * S.C; mass, _ = S.label(~s2)
	def parts(m, least):
		K, n = S.label(m); o = []
		for k in np.flatnonzero(np.bincount(K.ravel(), minlength=n + 1) >= least):
			if k: P = np.argwhere(K == k); o.append(((P.mean(0) + .5) * Q - (W.HZ, W.HX), math.sqrt(len(P) * Q * Q / math.pi)))
		return o
	cell = lambda p: tuple(np.clip(((p + (W.HZ, W.HX)) / S.C).astype(int), 0, np.array(g.shape) - 1)); real = [(p, a, None) for p, a in parts((y < 62.5) & ~sea, 28)]; have = list(real); new = []; spare = []
	fits = lambda p, a: (lambda c: g[c] < KN['low'] and ridge[c] > 350 + a * .5 and shore[c] > a + KN['coast'] and all(math.hypot(*(p - q)) > a + b + KN['apart'] for q, b, _ in have))(cell(p))
	def take(p, a): e = (p, a, (rng.uniform(1, 1.7), rng.uniform(0, math.pi))); have.append(e); new.append(e)
	old = parts(lake, 28); rng.shuffle(old)
	for p, a in old:
		a = min(a, KN['huge_widest'] / 2) if a > KN['widest'] / 2 and rng.random() < KN['huge'] else min(a, KN['widest'] / 2)
		if not fits(p, a): continue
		if rng.random() < KN['land']: take(p, a)
		else: spare.append((p, a))
	for p, a, _ in list(have):                   # a large one likes a smaller one nearby
		if 2 * a < KN['large'] or any(q is not p and math.hypot(*(p - q)) < KN['near'] for q, _, _ in have) or rng.random() > KN['pair']: continue
		c = [e for e in spare if math.hypot(*(e[0] - p)) < KN['near'] and fits(*e)]
		if c: take(*min(c, key=lambda e: math.hypot(*(e[0] - p)))); continue
		for _ in range(60):
			b = rng.uniform(80, 150); t = rng.uniform(0, 2 * math.pi); d = rng.uniform(a + b + 700, KN['near']); q = p + d * np.array((math.sin(t), math.cos(t)))
			if mass[cell(q)] == mass[cell(p)] and fits(q, b): take(q, b); break
	return real, new

def programs():                                  # the programs in their own folder; they need the repository as working folder
	os.chdir(ROOT); import sea_rivers; p = (ROOT / 'tools/.world_map/source.txt').read_text().strip(); sys.path[:] = [p] + [v for v in sys.path if v != p]; import pangea; return pangea
def shape(G, s):
	f = f'{G.D}shape_{s}.npz'
	if not os.path.exists(f): a, ld, _ = G.shape_big(s, G.P); a = (a.astype(np.float32), *G.B.north(s, G.edt(~ld))); np.savez_compressed(f, a=a[0], u=a[1], e=a[2])
	z = np.load(f); return z['a'], z['u'], z['e']
def raw(G, s, cx, cz, n, tag): g = f'{G.D}lb{s}_{tag}'; G.run([f"{g} {s} -10 1,1,2,2,1,1,0,0 {G.SET['D']['z']} 0 0 {cx} {cz} {n * 50} {n} raw"]); r = np.fromfile(g, '<f4').reshape(n, n); os.remove(g); return r

def dips(G, s, a, new, rng):                     # what is taken from the land value, on its grid of 50 blocks
	out = np.zeros_like(a[0]); N = out.shape[0]
	from sea_rivers import field
	for k, (p, R, (st, an)) in enumerate(new):
		n = 2 * int((3.6 * R * math.sqrt(st) + 300) / 50); i0, j0 = [int((v + G.WB / 2) / 50) - n // 2 for v in p]; c = [(v + n / 2) * 50 - G.WB / 2 for v in (i0, j0)]; r = raw(G, s, c[1], c[0], n, f'd{os.getpid()}_{k}') + a[0][i0:i0 + n, j0:j0 + n]
		z, x = [(np.arange(n) + .5 + v) * 50 - G.WB / 2 - q for v, q in zip((i0, j0), p)]; z, x = z[:, None], x[None]; u = (x * math.cos(an) + z * math.sin(an)) / math.sqrt(st); v = (z * math.cos(an) - x * math.sin(an)) * math.sqrt(st); d = np.hypot(u, v) / R * np.exp(.3 * field(rng, (n, n), max(2, R / 50)) + .22 * field(rng, (n, n), max(1.3, R / 120)))
		q = np.clip((d - .55) / 2.4, 0, 1); m = 1 - q * q * (3 - 2 * q); k_ = max(1, int(R / 60)); f = np.pad(r, k_, 'edge'); mean = np.mean([f[k_ + b:k_ + b + n, k_ + e:k_ + e + n] for b in range(-k_, k_ + 1) for e in range(-k_, k_ + 1)], 0)
		out[i0:i0 + n, j0:j0 + n] = np.minimum(out[i0:i0 + n, j0:j0 + n], np.minimum(KN['value'] - mean, 0) * m)
	return out

def window(q): return programs().ground_at(q)[2]
def build(no, roll, src, dst):
	from multiprocessing import Pool
	t = time.time(); L = dict(np.load(src)); sys.path.insert(0, str(HERE)); real, new = sites(no, roll, L); G = programs(); s = int(L['seed'][0]); a = shape(G, s); dip = dips(G, s, a, new, np.random.default_rng([no, roll, 52])); b = (a[0] + dip, a[1], a[2]); H = L['height'].astype(np.float32); T = []
	for k, (p, R, (st, _)) in enumerate(new):
		n = 2 * int((3.6 * R * math.sqrt(st) + 300) / 20) // 10 * 10; n = min(n, 240); i0, j0 = [int((v + h) / 20) - n // 2 for v, h in zip(p, (20000, 8000))]; i0, j0 = max(0, min(i0, H.shape[0] - n)), max(0, min(j0, H.shape[1] - n)); c = ((i0 * 20 - 20000 + G.WB / 2) / 50, (j0 * 20 - 8000 + G.WB / 2) / 50); T += [(k, i0, j0, n, c)]
	with Pool(4) as P: Y = P.map(window, [(s, *c, 2 * n, 10, v, f'l{os.getpid()}_{k}_{e}') for k, i0, j0, n, c in T for e, v in enumerate((a, b))], 1)
	old = H.copy()
	for m, (k, i0, j0, n, _) in enumerate(T): H[i0:i0 + n, j0:j0 + n] = np.minimum(H[i0:i0 + n, j0:j0 + n], old[i0:i0 + n, j0:j0 + n] + (Y[2 * m + 1] - Y[2 * m])[::2, ::2])
	low = (H < 62.5) & ~L['sea']; import sea_rivers as S
	K, n = S.label(L['lake']); hit = np.unique(K[low & (K > 0)]); L['lake'] = L['lake'] & ~np.isin(K, hit); L['height'] = H.round(1); np.savez_compressed(dst, dip=dip.astype(np.float32), sites=np.array([(*p, R, st, an) for p, R, (st, an) in new]).reshape(-1, 5), **L)
	K, n = S.label(low); c = np.bincount(K.ravel(), minlength=n + 1)[1:]; wd = 2 * np.sqrt(c * 400 / math.pi); print(f'seed {no} roll {roll}: {len(real)} basins of the pack, {len(new)} spots lowered -> by width 120-200, 200-350, 350-600, 600+:', np.histogram(wd, (120, 200, 350, 600, 9999))[0].tolist(), f'{time.time() - t:.0f} s', flush=True)

def ground(x0, z0, x1, z1, fs, src, dst):        # like detail.py, with the lowered land value
	from multiprocessing import Pool
	t = time.time(); L = np.load(src); G = programs(); s = int(L['seed'][0]); a = shape(G, s); a = (a[0] + L['dip'], a[1], a[2]); H = L['height'].astype(np.float32); M = 60; X0, Z0 = x0 - M, z0 - M; h, w = -(-(z1 + M - Z0) // fs), -(-(x1 + M - X0) // fs); n = min(480, max(h, w)); n += n * fs % 2; WB = G.WB
	T = [(i, j) for i in range(0, h, n) for j in range(0, w, n)]; y = np.zeros((h + n, w + n), np.float32)
	with Pool(min(4, len(T))) as P:
		for (i, j), v in zip(T, P.imap(window, [(s, (Z0 + i * fs + WB / 2) / 50, (X0 + j * fs + WB / 2) / 50, n, fs, a, f'g{os.getpid()}_{i}_{j}') for i, j in T], 1)): y[i:i + n, j:j + n] = v
	y = y[:h, :w]
	def at(a, z, x): i = np.clip(np.floor(z).astype(int), 0, a.shape[0] - 2); j = np.clip(np.floor(x).astype(int), 0, a.shape[1] - 2); u = np.clip(z - i, 0, 1)[:, None]; v = np.clip(x - j, 0, 1)[None]; return a[i][:, j] * (1 - u) * (1 - v) + a[i + 1][:, j] * u * (1 - v) + a[i][:, j + 1] * (1 - u) * v + a[i + 1][:, j + 1] * u * v
	cz = np.arange(-20000 + 5, 20000, 20); cx = np.arange(-8000 + 5, 8000, 20); I = np.flatnonzero((cz >= Z0 + fs) & (cz <= z1 + M - fs)); J = np.flatnonzero((cx >= X0 + fs) & (cx <= x1 + M - fs)); dl = H[I][:, J] - at(y, (cz[I] - Z0) / fs - .5, (cx[J] - X0) / fs - .5); g = lambda o, k, c: ((o + (np.arange(k) + .5) * fs) - c[0]) / 20
	ld = ~L['sea'][I][:, J]; y = y + at(dl, g(Z0, h, cz[I]), g(X0, w, cx[J])); k = M // fs; y = y[k:k + (z1 - z0) // fs, k:k + (x1 - x0) // fs]; np.savez_compressed(dst, height=y.astype(np.float32).round(1)); q = abs(dl[ld]) if ld.any() else abs(dl); print(f'ground {y.shape}, off from the saved heights: 90 % within {np.quantile(q, .9):.1f} blocks, {time.time() - t:.0f} s', flush=True)

if __name__ == '__main__':
	sys.path.insert(0, str(ROOT / 'tools'))
	if sys.argv[1] == 'build': build(int(sys.argv[2]), int(sys.argv[3]), *[str(Path(v).resolve()) for v in sys.argv[4:6]])
	else: ground(*map(int, sys.argv[2:7]), *[str(Path(v).resolve()) for v in sys.argv[7:9]])
