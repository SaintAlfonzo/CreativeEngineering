# SPDX-License-Identifier: GPL-3.0-only
"""Last step of a clustered world (CNT-142): the whole finished map is bent a little, in short waves, so that no shore, climate line or biome border runs as a
straight line. Coast, heights, biomes, rivers, ridges and ponds move together, so nothing is redrawn and no land joins or splits.
Before that, thin strips of land that two cuts leave standing in the sea are taken away.

  python3 feature_writeup/seed_preview/structures_src/bend.py 34 35 36      bends the saved layers of these seeds once; a file that is already bent is left alone

In the game the same step is a shift of x and z in front of the land, climate and river fields, as Minecraft does with its own shift noise."""
import sys, numpy as np
from scipy import ndimage as ndi
F, HX, HZ = 20, 8000, 20000; WAVES = ((480, 54), (210, 24)); MOST = 2.6; FADE = 600      # length and height of the waves in blocks; no wave higher than so many times its height; nothing moves at the border, all of it from so far in
def shift(seed, H=2000, W=800):                  # how far north or south and east or west every cell looks for its content, in cells
	r = np.random.default_rng((abs(seed) * 5 + 44) % 2 ** 63); i, j = np.mgrid[:H, :W]; fade = np.clip(np.minimum(np.minimum(i, H - 1 - i), np.minimum(j, W - 1 - j)) * F / FADE, 0, 1)
	def soft(c): a = ndi.zoom(r.normal(size=(H * F // c + 5, W * F // c + 5)), c / F, order=3)[:H, :W]; return np.clip(a / a.std(), -MOST, MOST)
	return [sum(h * soft(c) for c, h in WAVES) * fade / F for _ in (0, 1)]
CRATER = dict(biomes=('volcanic_crater', 'caldera'), still=40, back=280)      # craters keep their round shape (CNT-143): nothing moves in them and so many blocks around, all of it again so much farther out
def field(z):                                    # the shift of one world: shift(seed), still at its craters
	v = shift(int(z['seed'][0]), *z['sea'].shape); m = np.isin(z['biome'], [k for k, n in enumerate(z['names']) if str(n).split(':')[-1] in CRATER['biomes']])
	if not m.any(): return v
	t = np.clip((ndi.distance_transform_edt(~m) * F - CRATER['still']) / CRATER['back'], 0, 1); t = t * t * (3 - 2 * t); return [a * t for a in v]
THIN = dict(half=3, long=160)                     # strips of land up to five cells wide that the cuts leave standing in the sea
def trim(z):                                     # they turn into sea, unless they join two pieces of land; crumbs beside them too
	land = ~z['sea']; core = ndi.distance_transform_edt(land) >= THIN['half']; core = ndi.distance_transform_edt(~core) <= THIN['half'] + 1; C, _ = ndi.label(core & land, np.ones((3, 3))); L, n = ndi.label(land & ~core, np.ones((3, 3))); gone = np.zeros(land.shape, bool); H, W = land.shape
	for k, b in enumerate(ndi.find_objects(L), 1):
		c = tuple(slice(max(q.start - 1, 0), q.stop + 1) for q in b); m = L[c] == k; touch = np.unique(C[c][ndi.binary_dilation(m, np.ones((3, 3)))]); long = np.hypot(b[0].stop - b[0].start, b[1].stop - b[1].start) * F
		if (touch > 0).sum() < 1 or (touch > 0).sum() < 2 and long >= THIN['long']: gone[c] |= m
	gone &= ~z['lake'] & (z['height'] < 90); i, j = ndi.distance_transform_edt(~z['sea'], return_distances=False, return_indices=True); z = dict(z)
	for k in ('biome', 'height'): z[k] = np.where(gone, z[k][i, j], z[k])
	z['sea'] = z['sea'] | gone; return z
def bend(z):
	z = trim(z); v = field(z); H, W = z['sea'].shape; i, j = np.mgrid[:H, :W]; a, b = np.rint(i + v[0]).astype(int).clip(0, H - 1), np.rint(j + v[1]).astype(int).clip(0, W - 1); z = dict(z)
	for k in ('biome', 'height', 'sea', 'lake', 'sky', 'zone'): z[k] = z[k][a, b]
	for k in ('rivers', 'ridges', 'ponds'):      # points go the other way: where does the cell lie that looks here
		q = (z[k][:, :2] + (HZ, HX)) / F - .5; p = q.copy()
		for _ in range(15): p = .5 * p + .5 * (q - np.stack([ndi.map_coordinates(u, p.T, order=1, mode='nearest') for u in v], 1))
		z[k] = z[k].copy(); z[k][:, :2] = (p + .5) * F - (HZ, HX)
	z['bent'] = np.array([WAVES], np.float32); return z
if __name__ == '__main__':
	for no in sys.argv[1:]:
		f = f'feature_writeup/seed_preview/layers/seed_{no}.npz'; z = dict(np.load(f))
		if 'bent' in z: print(no, 'is bent already'); continue
		np.savez_compressed(f, **bend(z)); print(no, 'bent')
