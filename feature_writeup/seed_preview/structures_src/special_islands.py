#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Special islands in approved world layers: spreads the floating islands out and adds two larger mushroom islands
(STP-14, STP-45, STP-65). Everything else in the layers stays as it is.

  python3 special_islands.py <layers folder without the islands> <output folder> <seed> [<seed> ...]

A special place is a group of floating islands of one season, a mushroom island, a mirage isle or a warped mesa of its own
in the sea. Two of them stand APART blocks from each other (center to center; one step less at a time when the sea has no
such place, and said so), and nothing of them lies nearer to the border than BORDER. A group of floating islands that
breaks this moves to the nearest open sea of its climate; places on land stay. The mushroom islands are round and ragged,
the sea floor rises toward them over SLOPE cells.
"""
import sys
from pathlib import Path
import numpy as np
sys.path.insert(0, str(Path(__file__).resolve().parents[3] / 'tools'))
from structure_map import far, pieces

CELL, HX, HZ = 20, 8000, 20000
APART, BORDER, COAST, SLOPE = 2500, 600, 450, 30           # blocks, blocks, blocks to other land, cells
AREAS = (1.3, .7)                                          # km² of the two islands
SEASONS = {'winter': (0, 1), 'spring': (1, 2), 'autumn': (2, 3), 'summer': (3, 4)}      # climate bands, as in continents_src/layout.py
at = lambda p: (int(p[1] * CELL - HX), int(p[0] * CELL - HZ))


def groups(sky):                                           # pieces of one season within 1,400 blocks belong together
	L, _ = pieces(sky > 0); C = []
	for i in np.unique(L[sky > 0]):
		z, x = np.where(L == i); C.append((z.mean(), x.mean(), int(sky[z[0], x[0]]), z, x))
	out = []
	for c in C:
		for g in out:
			if g[0][2] == c[2] and any(np.hypot(c[0] - o[0], c[1] - o[1]) * CELL < 1400 for o in g): g.append(c); break
		else: out.append([c])
	return [(g[0][2], np.concatenate([c[3] for c in g]), np.concatenate([c[4] for c in g])) for g in out]


def noise(rng, shape, size):                               # smooth noise with waves of about `size` cells, middle 0, spread 1
	from PIL import Image
	n = rng.normal(size=(shape[0] // size + 3, shape[1] // size + 3)).astype(np.float32); a = np.asarray(Image.fromarray(n).resize((shape[1], shape[0]), Image.BICUBIC)); return (a - a.mean()) / a.std()


def run(src, dst, seed):
	a = dict(np.load(src / f'seed_{seed}.npz')); names = [str(n).split(':')[1] for n in a['names']]; mush = names.index('mushroom_fields'); sea, bio, h, sky = a['sea'], a['biome'], a['height'], a['sky']; H, W = sea.shape
	rng = np.random.default_rng(int(seed) * 7919 + 5); zz, xx = np.mgrid[:H, :W]; land = far(~sea, 120) * CELL; rim = np.minimum(np.minimum(zz, H - 1 - zz), np.minimum(xx, W - 1 - xx)) * CELL
	away = lambda pts: np.min([np.hypot(zz - z, xx - x) for z, x in pts], 0) * CELL if pts else np.full(sea.shape, 1e9)
	fixed = []; L, A = pieces(~sea)
	for n in ('mushroom_fields', 'mirage_isles', 'warped_mesa'):
		if n not in names: continue
		M, S = pieces((bio == names.index(n)) & ~sea)
		for i in np.unique(M[(M > 0) & (S * 4e-4 > .1) & (A * 4e-4 < 4)]): z, x = np.where(M == i); fixed.append((z.mean(), x.mean())); print(f'seed {seed}: {n} stays at {at(fixed[-1])}')
	new = np.zeros_like(sky); G = groups(sky); G.sort(key=lambda g: min(rim[g[1], g[2]].min() >= BORDER - 200, 1), reverse=True)
	for s, z, x in G:
		c = (z.mean(), x.mean()); r = max(np.ptp(z), np.ptp(x)) / 2; name = names[s]; bad = min([np.hypot(c[0] - p[0], c[1] - p[1]) * CELL for p in fixed] or [1e9]); edge = rim[z, x].min()
		if bad >= APART and edge >= BORDER - 200: new[z, x] = s; fixed.append(c); print(f'seed {seed}: {name} stays at {at(c)}'); continue
		for apart in range(APART, 900, -250):
			ok = sea & np.isin(a['zone'], SEASONS[name.split('_')[1]]) & (land >= min(r * CELL + 200, 900)) & (rim >= r * CELL + BORDER) & (away(fixed) >= apart)
			if ok.any(): break
		else: new[z, x] = s; fixed.append(c); print(f'seed {seed}: {name} at {at(c)}: NO better place'); continue
		d = np.where(ok, np.hypot(zz - c[0], xx - c[1]), 1e9); p = np.unravel_index(int(d.argmin()), d.shape); dz, dx = int(round(p[0] - c[0])), int(round(p[1] - c[1])); new[z + dz, x + dx] = s; fixed.append(p)
		print(f'seed {seed}: {name} moved from {at(c)} (nearest special place {int(bad)}, border {edge}) to {at(p)}, {apart} apart')
	a['sky'] = sky = new
	for km in AREAS:
		n = int((km / np.pi) ** .5 * 1000 / CELL * 1.9); q = np.mgrid[-n:n + 1, -n:n + 1]; best = None
		for apart in range(APART, 1200, -250):
			lone = away(fixed)
			for t in range(12):
				turn = rng.uniform(0, np.pi); u, v = q[0] * np.cos(turn) + q[1] * np.sin(turn), q[1] * np.cos(turn) - q[0] * np.sin(turn); f = np.hypot(u * 1.15, v / 1.15) / n * (1 + .16 * noise(rng, u.shape, 24) + .07 * noise(rng, u.shape, 9)); lim = np.sort(f.ravel())[int(km * 1e6 / CELL ** 2)]
				I = f <= lim; P, S = pieces(I); S = S * I; I &= S == S.max(); O, _ = pieces(~I); I |= O != O[0, 0]      # one piece, no holes
				iz, ix = np.where(I); iz -= n; ix -= n; outer = np.arange(0, len(iz), 7)
				ok = sea & (a['zone'] >= 1) & (lone >= apart) & (rim >= BORDER + 200) & (land >= COAST + 300); C = np.argwhere(ok)
				if not len(C): break
				for c in C[rng.permutation(len(C))[:150]]:
					Z, X = c[0] + iz[outer], c[1] + ix[outer]
					if Z.min() < 0 or X.min() < 0 or Z.max() >= H or X.max() >= W: continue
					if rim[Z, X].min() >= BORDER and land[Z, X].min() >= COAST and not sky[Z, X].any(): best = c; break
				if best is not None: break
			if best is not None: break
		if best is None: print(f'seed {seed}: NO place for a mushroom island of {km} km²'); continue
		m = np.zeros(sea.shape, bool); m[best[0] + iz, best[1] + ix] = True; fixed.append(tuple(best)); D = far(m, SLOPE); deep = far(~m, 60)
		rough = noise(rng, sea.shape, 20); up = np.clip(deep / 14, 0, 1); hill = np.rint(63 + up * (6 + 3.2 * rough).clip(1, 14)).astype(h.dtype)
		s = np.clip(1 - D / SLOPE, 0, 1); s = s * s * (3 - 2 * s); floor = np.rint(h + (60 - h) * s).astype(h.dtype); rise = sea & ~m & (floor > h); shallow = rise & (floor >= 40)
		for i in np.unique(bio[shallow]):
			t = names[i].replace('deep_', '')
			if t != names[i] and t in names: bio[shallow & (bio == i)] = names.index(t)
		h[rise] = floor[rise]; h[m] = hill[m]; bio[m] = mush; sea[m] = False; a['lake'][m] = False; land = np.minimum(land, far(m, 120) * CELL)
		print(f'seed {seed}: mushroom island of {m.sum() * 4e-4:.2f} km² at {at(best)}, {apart} apart, height 63 to {h[m].max()}')
	np.savez_compressed(dst / f'seed_{seed}.npz', **a)


if __name__ == '__main__':
	for s in sys.argv[3:]: run(Path(sys.argv[1]), Path(sys.argv[2]), s)
