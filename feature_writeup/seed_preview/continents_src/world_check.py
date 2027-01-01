# SPDX-License-Identifier: GPL-3.0-only
"""Reads a pregenerated preview world (Creative Preview, feature_writeup/plan_rivers.md section 8) and compares it with its world file: height of the
ground, height of the water along rivers and in lakes, and places where water stands beside or over air. Draws the world from above with --png.

  python3 feature_writeup/seed_preview/continents_src/world_check.py WORLD.zip SAVE/dimensions/creativepreview/NAME/region [--png OUT.png] [--box X0 Z0 X1 Z1]
"""
import argparse, collections, glob, json, os, sys, zipfile
from multiprocessing import Pool
from pathlib import Path
import numpy as np
sys.path.insert(0, str(Path(__file__).resolve().parents[3] / 'tools')); import block_census as C
LOW, HIGH = 40, 260                              # the part of the world that is looked at
AIR, ROCK, SOFT, SOURCE, FLOW, ICE = range(6)
def sort(s):
	n = s['Name'].split(':')[1]
	if n in ('air', 'cave_air', 'void_air'): return AIR
	if n in ('water', 'bubble_column'): return SOURCE if s.get('Properties', {}).get('level', '0') == '0' else FLOW
	if n in ('kelp', 'kelp_plant', 'seagrass', 'tall_seagrass'): return SOURCE
	if n in ('ice', 'frosted_ice'): return ICE
	if s.get('Properties', {}).get('waterlogged') == 'true': return SOURCE
	return SOFT if any(k in n for k in ('leaves', 'log', 'wood', 'grass', 'fern', 'flower', 'vine', 'bush', 'bamboo', 'mushroom', 'snow', 'sapling', 'tulip', 'daisy', 'poppy', 'dandelion', 'cornflower', 'azalea', 'lichen', 'orchid', 'allium', 'bluet', 'lilac', 'rose', 'peony', 'lily', 'pumpkin', 'melon', 'cane', 'fence', 'carpet', 'moss', 'root', 'petal')) and n not in ('grass_block', 'moss_block', 'snow_block', 'rooted_dirt') else ROCK
def read(q):
	path, x0, z0, x1, z1 = q; out = []
	for d in C.chunks(path):
		X, Z = d['xPos'] * 16, d['zPos'] * 16
		if not (x0 <= X < x1 and z0 <= Z < z1) or 'full' not in d.get('Status', ''): continue
		v = np.zeros((HIGH - LOW, 16, 16), np.uint8); seen = False
		for s in d.get('sections', []):
			y = s['Y'] * 16; b = s.get('block_states')
			if not b or y + 16 <= LOW or y >= HIGH: continue
			pal = np.array([sort(p) for p in b['palette']], np.uint8)
			if 'data' in b:
				bits = max(4, int(len(pal) - 1).bit_length()); l = np.array(b['data'], np.int64).astype(np.uint64); per = 64 // bits; k = np.arange(4096); a = pal[((l[k // per] >> (k % per * bits).astype(np.uint64)) & np.uint64((1 << bits) - 1)).astype(int)].reshape(16, 16, 16)
			else: a = np.full((16, 16, 16), pal[0], np.uint8)
			i, j = max(LOW, y), min(HIGH, y + 16); v[i - LOW:j - LOW] = a[i - y:j - y]; seen |= bool(a.any())
		out.append((X, Z, v if seen else None))
	return out

def main():
	q = argparse.ArgumentParser(); q.add_argument('world', type=Path); q.add_argument('region', type=Path); q.add_argument('--box', type=int, nargs=4); q.add_argument('--png', type=Path); q = q.parse_args(); z = zipfile.ZipFile(q.world); m = json.loads(z.read('meta.json')); c = m['chunks']; x0, z0, x1, z1 = q.box or (c['x0'] * 16, c['z0'] * 16, (c['x0'] + c['w']) * 16, (c['z0'] + c['h']) * 16); w, h = x1 - x0, z1 - z0
	files = [f for f in glob.glob(str(q.region / 'r.*.mca')) if (lambda a, b: a * 512 < x1 and a * 512 + 512 > x0 and b * 512 < z1 and b * 512 + 512 > z0)(*map(int, os.path.basename(f).split('.')[1:3]))]; V = np.zeros((HIGH - LOW, h, w), np.uint8); empty = n = 0
	with Pool(5) as p:
		for r in p.imap_unordered(read, [(f, x0, z0, x1, z1) for f in files]):
			for X, Z, v in r:
				n += 1
				if v is None: empty += 1
				else: V[:, Z - z0:Z - z0 + 16, X - x0:X - x0 + 16] = v
	top = lambda on: np.where(on.any(0), HIGH - 1 - on[::-1].argmax(0), LOW - 1); ground = top(V == ROCK); wet = (V == SOURCE) | (V == FLOW) | (V == ICE); water = top(wet); sky = top((V != AIR))
	g = m['grid']; G = np.frombuffer(z.read('ground'), '<f4').reshape(g['h'], g['w']); zz, xx = np.mgrid[z0 + 5:z1:10, x0 + 5:x1:10]; want = G[(zz - g['z0']) // 10, (xx - g['x0']) // 10]; d = (ground[zz - z0, xx - x0] - want)[want > 64]; print(f'{n} chunks, {empty} empty; ground against the map, on land: middle {np.median(d):+.1f}, half within {np.quantile(abs(d), .5):.1f}, nine of ten within {np.quantile(abs(d), .9):.1f}, widest {abs(d).max():.0f}')
	over = water > ground                        # open water, and the sort of each river at its middle line
	for r in m['rivers']:
		P = np.array(r['points']); i, j = np.floor(P[:, 1]).astype(int) - z0, np.floor(P[:, 0]).astype(int) - x0; k = (i >= 0) & (j >= 0) & (i < h) & (j < w)
		if not k.any(): continue
		i, j, l = i[k], j[k], np.ceil(P[k, 2] - 1e-3).astype(int); at = np.array([wet[v - LOW, a, b] for v, a, b in zip(l, i, j)]); above = np.array([V[v - LOW + 1, a, b] == AIR for v, a, b in zip(l, i, j)]); print(f'{r["kind"]}, {len(l) * 10} long, water y {l.max()} to {l.min()}: water at its height at {at.mean():.0%} of its points, air above it at {above.mean():.0%}; open to the sky at {(sky[i, j] <= l + 1).mean():.0%}')
	for L in m['lakes']:
		e = np.frombuffer(z.read(L['file'] + '_edge'), '<f4').reshape(L['n'], L['n']); a, b = np.nonzero(e < -3); i, j = (a * L['step'] + 2 + L['z0'] - z0), (b * L['step'] + 2 + L['x0'] - x0); k = (i >= 0) & (j >= 0) & (i < h) & (j < w); i, j = i[k], j[k]
		if len(i): dep = L['level'] - ground[i, j]; print(f'lake y {L["level"]}: water at its height at {(water[i, j] == L["level"]).mean():.0%} of its points, depth {np.median(dep):.0f} in the middle case, {dep.max()} at most')
	a = V == AIR; s = wet[:, 1:-1, 1:-1]; side = a[:, :-2, 1:-1] | a[:, 2:, 1:-1] | a[:, 1:-1, :-2] | a[:, 1:-1, 2:]; under = np.zeros_like(s); under[1:] = a[:-1, 1:-1, 1:-1]
	onto = lambda dz, dx: water[1 + dz:h - 1 + dz, 1 + dx:w - 1 + dx]      # air beside water is fine where that neighbor has its own water a few blocks lower: a drop
	y = np.arange(LOW, HIGH)[:, None, None]; bad = np.zeros_like(s)
	for dz, dx in ((-1, 0), (1, 0), (0, -1), (0, 1)): n_ = a[:, 1 + dz:h - 1 + dz, 1 + dx:w - 1 + dx]; t = onto(dz, dx)[None]; bad |= s & n_ & ~((t < y) & (t >= y - 3))
	for name, lo, hi in (('at sea level and below', LOW, 62), ('above sea level', 63, HIGH - 1)):
		k = slice(lo - LOW, hi - LOW + 1); P = np.argwhere(bad[k] | (s & under)[k]); print(f'water {name}: {int(s[k].sum())} blocks, {len(P)} beside or over air' + (f', e.g. {[(int(p[2] + x0 + 1), int(p[0] + lo), int(p[1] + z0 + 1)) for p in P[:: max(1, len(P) // 5)][:5]]}' if len(P) else ''))
	if q.png:
		from PIL import Image
		t = np.maximum(ground, LOW).astype(float); t = np.where(over, water, t); gz, gx = np.gradient(t); sh = np.clip(1 - (gx + gz) * .18, .55, 1.35); col = np.stack([np.interp(t, (62, 75, 100, 140, 200), v) for v in ((150, 138, 176, 186, 236), (176, 168, 176, 170, 236), (110, 104, 120, 150, 238))], -1); green = (sky > ground + 1) & ~over; col[green] = col[green] * .55 + np.array((40, 96, 40)) * .45; col *= sh[..., None]; deep = np.clip((water - ground) / 12, 0, 1)[..., None]; blue = np.array((96, 166, 222)) * (1 - deep) + np.array((30, 74, 140)) * deep; f = (V == FLOW).any(0) & over; col = np.where(over[..., None], blue, col); col[f] = (236, 246, 252); col[ground < LOW] = (20, 20, 24); Image.fromarray(np.clip(col, 0, 255).astype(np.uint8)).save(q.png); print(q.png.name, (w, h))

if __name__ == '__main__': main()
