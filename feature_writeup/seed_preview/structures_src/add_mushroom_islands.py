#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Puts the two larger mushroom islands (STP-14, STP-45) into approved world layers without changing anything else.

  python3 add_mushroom_islands.py <layers folder> <trial layers folder> <seed> [<seed> ...]

The trial layers come from the generator with mushroom_islands.patch. Only the island cells, the sea floor that rises
toward them and the depth class of the ocean around them are copied. An island below LEAST km² is scaled up about its
center. Refuses when a place is not open sea with BLOCKS clear blocks around it in the approved layers, and when the
islands are already in.
"""
import sys
from pathlib import Path
import numpy as np
sys.path.insert(0, str(Path(__file__).resolve().parents[3] / 'tools'))
from structure_map import label

CELL, LEAST, CLEAR, EDGE, RING = 20, .65, 20, 3, 30      # blocks per cell; km²; clear cells to other land; cells to the border; cells of sea floor copied
NAME = 'minecraft:mushroom_fields'


def islands(w, m):
	L = label(w['biome'] == m)
	return [L == i for i in range(1, L.max() + 1) if (L == i).sum() * CELL * CELL / 1e6 > .1]


def add(into, trial, seed):
	path = into / f'seed_{seed}.npz'
	a, b = dict(np.load(path)), dict(np.load(trial / f'seed_{seed}.npz'))
	names = [str(n) for n in a['names']]
	assert names == [str(n) for n in b['names']], 'biome lists differ'
	m, H, W = names.index(NAME), *a['biome'].shape
	land0 = ~a['sea']
	for I in islands(b, m):
		zs, xs = np.where(I); cz, cx = (zs.min() + zs.max()) / 2, (xs.min() + xs.max()) / 2
		km = len(zs) * CELL * CELL / 1e6; k = max(1, (LEAST / km) ** .5)
		hz, hx = (zs.max() - zs.min()) / 2 * k, (xs.max() - xs.min()) / 2 * k
		tz, tx = np.clip(cz, EDGE + hz, H - 1 - EDGE - hz), np.clip(cx, EDGE + hx, W - 1 - EDGE - hx)      # moved in when the larger island would leave the world
		z0, z1, x0, x1 = (int(v) for v in (max(0, tz - hz - RING), min(H, tz + hz + RING + 1), max(0, tx - hx - RING), min(W, tx + hx + RING + 1)))
		Z, X = np.mgrid[z0:z1, x0:x1]
		sz, sx = (np.clip(np.rint(c + (v - t) / k), 0, n - 1).astype(int) for v, t, c, n in ((Z, tz, cz, H), (X, tx, cx, W)))
		isl, box = I[sz, sx], (slice(z0, z1), slice(x0, x1))
		near = np.zeros_like(isl); iz, ix = np.where(isl)
		for dz in range(-CLEAR, CLEAR + 1, 4):
			for dx in range(-CLEAR, CLEAR + 1, 4):
				near[np.clip(iz + dz, 0, isl.shape[0] - 1), np.clip(ix + dx, 0, isl.shape[1] - 1)] = True
		if (land0[box] & near).any():
			sys.exit(f'seed {seed}: no open sea at the island ({int(tx * CELL - W * CELL / 2)}, {int(tz * CELL - H * CELL / 2)}); nothing written')
		th, bio, h = b['height'][sz, sx], a['biome'][box], a['height'][box]
		D = np.full(isl.shape, 99.); D[isl] = 0      # cells to the island: the copied floor fades into the old one
		for _ in range(RING):
			P = np.pad(D, 1, constant_values=99.)
			D = np.minimum.reduce([D] + [P[1 + i:P.shape[0] - 1 + i, 1 + j:P.shape[1] - 1 + j] + (i * i + j * j) ** .5 for i in (-1, 0, 1) for j in (-1, 0, 1)])
		f = np.clip(1 - D / (RING - 3), 0, 1); f = f * f * (3 - 2 * f)
		th = np.where(isl, th, np.rint(h + (th - h) * f)).astype(th.dtype)
		up = ~isl & a['sea'][box] & b['sea'][sz, sx] & (th > h)
		shallow = up & (th >= 40)
		for i in np.unique(bio[shallow]):
			s = names[i].replace('deep_', '') if 'deep_' in names[i] else None
			if s in names: bio[shallow & (bio == i)] = names.index(s)
		h[up] = th[up]
		h[isl], bio[isl] = th[isl], m
		a['sea'][box][isl] = False; a['lake'][box][isl] = False; a['zone'][box][isl] = b['zone'][sz, sx][isl]
		print(f'seed {seed}: {isl.sum() * CELL * CELL / 1e6:.2f} km² (was {km:.2f}) at x {int(tx * CELL - W * CELL / 2)}, z {int(tz * CELL - H * CELL / 2)}, highest {h[isl].max()}')
	np.savez_compressed(path, **a)


if __name__ == '__main__':
	into, trial = Path(sys.argv[1]), Path(sys.argv[2])
	for s in sys.argv[3:]: add(into, trial, int(s))
