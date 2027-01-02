# SPDX-License-Identifier: GPL-3.0-only
"""One section of a clustered world as a file the game can build (Creative Preview, feature_writeup/plan_rivers.md section 8): the values that replace
the land, range and erosion noises, the biomes, and the lakes and rivers of one roll.

  python3 feature_writeup/seed_preview/continents_src/world_export.py 35 --roll 1 --box -2700 1100 -1500 2200 --name s35_r1_lake111 --out DIR
  python3 feature_writeup/seed_preview/continents_src/world_export.py 34 --roll 2 --land -3400 -3000 --name s34_r2 --out DIR      a whole continent and 256 blocks of sea

Writes DIR/<name>.zip: meta.json, and grids as little-endian numbers, rows from north to south. Needs the noise programs (tools/.world_map/source.txt).
A file made for a whole continent has an outline: the game generates nothing outside it.
"""
import argparse, json, math, os, sys, time, zipfile
from multiprocessing import Pool
from pathlib import Path
import numpy as np
from scipy import ndimage as ND
HERE = Path(__file__).resolve().parent; ROOT = HERE.parents[2]; sys.path[:0] = [str(ROOT / 'tools'), str(HERE)]
HIGHER = 4.3                                     # blocks the maps show the ground higher than the game builds it (measured in a save of the pack and in a preview world); added here so that the world is the one on the map
GRID, CELL, EDGE, SEA = 10, 20, 200, 256         # blocks per value of the noises, per biome; extra land of numbers around the section; sea kept around a continent

def fields(q):                                   # like ground_at of pangea.py, but returns what goes into the pack's formulas: land, ranges, erosion, and the height they give
	import lake_basins as B
	s, z0, x0, n, a, tag = q; G = B.programs(); K = G.K; a, nu, ne = a; w = n * GRID; cz, cx = z0 + w / 2, x0 + w / 2; x = lambda c: (c - w / 2 + np.arange(n) * GRID + GRID / 2 + G.WB / 2) / G.STEP - .5; i, j = x(cz), x(cx); I, J = np.floor(i).astype(int), np.floor(j).astype(int); u, v = (i - I)[:, None], (j - J)[None]
	at = lambda a: (a[I][:, J] * (1 - u) * (1 - v) + a[I + 1][:, J] * u * (1 - v) + a[I][:, J + 1] * (1 - u) * v + a[I + 1][:, J + 1] * u * v).astype(np.float32); g = f'{G.D}we{s}_{tag}'; where = f'{cx:.0f} {cz:.0f} {w} {n}'
	G.run([f"{g} {s} -10 1,1,2,2,1,1,0,0 {G.SET['D']['z']} 0 0 {where} raw"]); r = np.fromfile(g, '<f4').reshape(n, n) + at(a); os.remove(g)
	p = G.SET['D']['p']; t = G.level(p); U = np.array(G.Q_ALL); F = np.searchsorted(U, r) / len(U); lo = 1 - p; rk = np.where(r >= t, 1 - (1 - F) / p * .568, F / lo * .432); rk = np.where(F < .0053, F, rk); c = np.interp(rk, np.linspace(0, 1, len(U)), U).astype(np.float32)
	r = K.Ev(s, where, f'we{tag}a').fetch(['minecraft:ridge'])('tectonic:overworld/ridges'); r = np.where(r < 0, -1, 1) * np.maximum(abs(r), .22); ev = K.Ev(s, where, f'we{tag}b', given={'minecraft:overworld/continents': c.ravel(), 'tectonic:overworld/ridges': r.astype(np.float32)}).fetch([k for k in G.NAMES if k != 'minecraft:ridge']); u_ = at(nu).ravel()
	if u_.max() > 0: e_ = ev('tectonic:overworld/erosion'); ev.memo = {k: v for k, v in ev.memo.items() if k in G.NAMES}; ev.given['tectonic:overworld/erosion'] = G.B.more_ranges(e_, u_, at(ne).ravel())
	_, y = K.params(ev); f = lambda v: np.broadcast_to(np.ravel(v), n * n).reshape(n, n).astype(np.float32); return f(c), f(r), f(ev('tectonic:overworld/erosion')), f(y)

def blocks_to(m, step, most):                    # distance to the edge of a mask in blocks, negative inside
	import sea_rivers as S; k = math.ceil(most / step); p = np.pad(m, 1); return np.where(p, -S.away(~p, k) + .5, S.away(p, k) - .5)[1:-1, 1:-1].astype(np.float32) * step

def main():
	q = argparse.ArgumentParser(); q.add_argument('no', type=int); q.add_argument('--roll', type=int, default=1); q.add_argument('--per', type=float, default=16); q.add_argument('--box', type=int, nargs=4, metavar=('X0', 'Z0', 'X1', 'Z1')); q.add_argument('--land', type=int, nargs=2, metavar=('X', 'Z'), help='the whole landmass at this place'); q.add_argument('--look', type=int, nargs=2, metavar=('X', 'Z'), help='where players arrive'); q.add_argument('--dense', type=float, default=1., help='times as many lakes and rivers as usual'); q.add_argument('--name', required=True); q.add_argument('--out', type=Path, required=True); q = q.parse_args(); began = time.time()
	import topo_map as T, sea_rivers as S, lake_basins as B, water_net as N, flows as FW; N.DENSE = q.dense
	W = T.W; flat = np.load(T.unbent(q.no)); sea = flat['sea']; out = q.out.resolve(); out.mkdir(parents=True, exist_ok=True)
	if q.land:                                   # chunks of the landmass and of the sea close to it
		L, _ = S.label(~sea); k = L[(q.land[1] + W.HZ) // CELL, (q.land[0] + W.HX) // CELL]; assert k, 'sea at this place'
		near = S.away(L == k, SEA // CELL + 2) * CELL <= SEA; P = np.argwhere(near); z, x = P[:, 0] * CELL - W.HZ, P[:, 1] * CELL - W.HX; on = set()
		for d in (0, CELL // 2, CELL - 1):
			for f in (0, CELL // 2, CELL - 1): on |= set(zip(((z + d) // 16).tolist(), ((x + f) // 16).tolist()))
		if q.box: bx0, bz0, bx1, bz1 = [v // 16 for v in q.box]; on = {(a, b) for a, b in on if bz0 <= a < bz1 and bx0 <= b < bx1}      # both: the part of the landmass inside the box
		on = np.array(sorted(on))
	else: x0, z0, x1, z1 = [v // 16 for v in q.box]; on = np.array([(z, x) for z in range(z0, z1) for x in range(x0, x1)])
	cz, cx = on.min(0); ch, cw = on.max(0) - (cz, cx) + 1; mask = np.zeros((ch, cw), np.uint8); mask[on[:, 0] - cz, on[:, 1] - cx] = 1; gaps = S.label(mask == 0)[0]; small = np.bincount(gaps.ravel())[1:] < 4; assert not small.any(), f'{small.sum()} holes in the outline'; box = (int(cx) * 16, int(cz) * 16, int(cx + cw) * 16, int(cz + ch) * 16)
	x0, z0 = [math.floor((v - EDGE) / 100) * 100 for v in box[:2]]; x1, z1 = [math.ceil((v + EDGE) / 100) * 100 for v in box[2:]]; big = (x0, z0, x1, z1); w = T.lake_world(q.no, big, 4, GRID, q.roll); got = []; old = N.flowing
	def keep(*a): r = old(*a); got.append((a[3], a[5], a[6])); return r
	N.flowing = keep; stats = N.trial(w, big, q.per, q.roll, True)[6]; N.flowing = old
	(R, P, high), flow = got[-1], stats['flow']; G = B.programs(); L = np.load(w.made); s = int(L['seed'][0]); a = B.shape(G, s); a = (a[0] + L['dip'], a[1], a[2]); h, wd = (z1 - z0) // GRID, (x1 - x0) // GRID; n = min(200, max(h, wd)); n += n % 2; T_ = [(i, j) for i in range(0, h, n) for j in range(0, wd, n)]; A = np.zeros((4, h + n, wd + n), np.float32)
	with Pool(min(4, len(T_))) as pool:
		for (i, j), v in zip(T_, pool.imap(fields, [(s, z0 + i * GRID, x0 + j * GRID, n, a, f'{os.getpid()}_{i}_{j}') for i, j in T_], 1)): A[:, i:i + n, j:j + n] = v
	land, ridges, erosion, plain = A[:, :h, :wd]; ground = w.fine[0][:h, :wd]; lift = ground - plain + HIGHER; files = {}; lakes = []; inside = lambda p, r: (p[:, 0] > z0 - r) & (p[:, 0] < z1 + r) & (p[:, 1] > x0 - r) & (p[:, 1] < x1 + r)
	zz, xx = z0 + (np.arange(h) + .5) * GRID, x0 + (np.arange(wd) + .5) * GRID
	def sample(a, step, z, x): i = np.clip(z / step - .5, 0, a.shape[0] - 1.001); j = np.clip(x / step - .5, 0, a.shape[1] - 1.001); I, J = i.astype(int), j.astype(int); u, v = (i - I)[:, None], (j - J)[None]; return a[I][:, J] * (1 - u) * (1 - v) + a[I + 1][:, J] * u * (1 - v) + a[I][:, J + 1] * (1 - u) * v + a[I + 1][:, J + 1] * u * v
	for k, (d, m, (zl, xl, lv)) in enumerate(high):      # a lake above sea level: its basin lowers the ground, its shore is kept exactly
		step = N.HL.STEP; size = len(d) * step
		if zl > z1 or xl > x1 or zl + size < z0 or xl + size < x0: continue
		I = np.flatnonzero((zz >= zl) & (zz < zl + size)); J = np.flatnonzero((xx >= xl) & (xx < xl + size)); at = np.ix_(I, J)
		if len(I) and len(J): e = sample(d, step, zz[I] - zl, xx[J] - xl); e = np.minimum(0, e + lv - 62) * np.clip(-e / 2, 0, 1); lift[at] += e
		edge = blocks_to(W.blur(m.astype(np.float32), 1) > .5, step, 40); gz, gx = zl + (np.arange(len(d)) + .5) * step, xl + (np.arange(len(d)) + .5) * step
		files[f'lake{k}_edge'] = edge; wide_ = 2 * math.sqrt(m.sum() * step * step / math.pi); name_ = str(w.short[FW.cell(w.biome, np.array([[zl + size / 2, xl + size / 2]]))[0]]); lakes.append(dict(depth=round(float(np.interp(wide_, (120, 500), FW.KN['lake_depth'])), 1), ice=bool(lv >= 120 and any(v in name_ for v in ('snow', 'frozen', 'ice', 'siberian', 'alpine', 'grove', 'wintry'))), wide=round(wide_), file=f'lake{k}', level=int(lv), x0=int(xl), z0=int(zl), n=len(d), step=step))
	rivers = []; rng = np.random.default_rng([q.no, q.roll, 83]);
	def add(kind, t, falls=False, **more):
		k = inside(t[:, [1, 0]], 250)
		for c in np.split(np.arange(len(t)), np.flatnonzero(np.diff(k.astype(int))) + 1):
			if len(c) > 1 and k[c[0]]: rivers.append(dict(kind=kind, falls=bool(falls and c[-1] == len(t) - 1), points=t[c].tolist(), **more))
	lines = [e[0] for e in R] + [e[0] for e in P if e[1] != 'open']; forks = [(z_, x_, False) for p in lines for z_, x_ in (p[0], p[-1])]
	for p, down, _, _ in R:                      # at sea level: open parts in a valley, the rest in a tunnel
		rate = float(np.exp(rng.uniform(*np.log(FW.KN['sea'])))); w_, d_, v_, s_ = FW.continental(rng, p, FW.lands(w, p), rate); w_, d_ = FW.mouths(w_, d_, 6, .35); e = np.flatnonzero(np.diff(down.astype(int))) + 1; b = [0, *e.tolist(), len(p)]
		for i, j in zip(b[:-1], b[1:]):
			t = slice(max(i - 1, 0), min(j + 1, len(p))); n_ = len(p[t])
			if n_ < 2: continue
			if down[i]: tw, td, th, tl, ts = FW.tunnel(rng, p[t], forks + [(*p[k], True) for k in (i, j - 1)]); add('tunnel', FW.table(p[t], 62., np.maximum(tw, 12), np.maximum(td, 4), 16, th, tl, ts), rate=round(rate))
			else: add('valley', FW.table(p[t], 62., w_[t], d_[t], v_[t], 0, 0, s_[t]), rate=round(rate))
	for p, kind in P:
		if len(p) < 2: continue
		out_ = [(*v, True) for v in (p[0], p[-1]) if sample_points(ground, v[None], x0, z0)[0] < 84]; tw, td, th, tl, ts = FW.tunnel(rng, p, forks + out_); rate = round(float((tw * td).mean()))
		if kind == 'open': fam = FW.lands(w, p); add('valley', FW.table(p, 62., tw, td, np.minimum(FW.valley(rng, fam, len(p)), 28), 0, 0, ts), rate=rate)
		else: add('tunnel', FW.table(p, 62., tw, td, 16, th, tl, ts), rate=rate)
	for e in flow:
		if e['check'] in (1, 2): w_, d_, v_, s_, secs = FW.elevated(rng, e, FW.lands(w, e['points'])); add('elevated', FW.table(e['points'], np.asarray(e['water'], float), w_, d_, v_, 0, 0, s_), falls=e.get('falls'), rate=round(float(e['rate'].mean())), sections=len(secs))      # draining into underground rivers waits for the in-game check
	cells = lambda v, lo: (v - lo) // CELL; bi = (cells(z0, -W.HZ), cells(z1, -W.HZ), cells(x0, -W.HX), cells(x1, -W.HX)); bio = flat['biome'][max(bi[0], 0):bi[1], max(bi[2], 0):bi[3]]; look = q.look or next(([r['points'][0][0], r['points'][0][1]] for r in rivers if r['kind'] == 'elevated'), [(box[0] + box[2]) // 2, (box[1] + box[3]) // 2])
	# land numbers the pack's formulas turn into walls, islets and dry holes
	up = ridges > 0; calm = np.clip(ND.distance_transform_edt(up) * GRID / 130, 0, 1); calm = (calm * calm * (3 - 2 * calm) * .8 * up).astype(np.float32)      # Tectonic's rugged land fades in where the ranges change their sign (RIV-149)
	dry = ground > 61.5; less = FW.islets(ground, GRID); lift = lift + less
	wet = ~dry.copy()
	for r_ in rivers:
		if r_['kind'] != 'tunnel': t = np.array(r_['points']); wet[np.clip(((t[:, 1] - z0) / GRID).astype(int), 0, h - 1), np.clip(((t[:, 0] - x0) / GRID).astype(int), 0, wd - 1)] = True
	plug = ((ND.distance_transform_edt(~wet) * GRID < 75) & (ground > 62.5)).astype(np.float32)
	cliff = np.array(['cliff' in str(v) or 'stony' in str(v) for v in flat['names']]); ocean = np.array(['ocean' in str(v) for v in flat['names']]); near_ = ND.distance_transform_edt(~cliff[bio], return_indices=True); bio = np.where(ocean[bio] & (near_[0] <= 1.5), bio[tuple(near_[1])], bio)      # cliffs go on a little way under the sea (RIV-148)
	files |= dict(calm=calm, plug=plug, continents=land, ridges=ridges, erosion=erosion, lift=lift, biomes=bio.astype(np.uint8), mask=mask, ground=ground)
	meta = dict(name=q.name, world=q.no, roll=q.roll, seed=str(s), grid=dict(x0=x0, z0=z0, w=wd, h=h, step=GRID), biomes=dict(x0=max(bi[2], 0) * CELL - W.HX, z0=max(bi[0], 0) * CELL - W.HZ, w=bio.shape[1], h=bio.shape[0], step=CELL, names=[str(v) for v in flat['names']]), chunks=dict(x0=int(cx), z0=int(cz), w=int(cw), h=int(ch)), look=[int(v) for v in look], lakes=lakes, rivers=rivers)
	with zipfile.ZipFile(out / f'{q.name}.zip', 'w', zipfile.ZIP_DEFLATED) as z:
		z.writestr('meta.json', json.dumps(meta))
		for k, v in files.items(): z.writestr(k, v.astype('<f4' if v.dtype.kind == 'f' else 'u1').tobytes())
	off = np.abs(lift - less - HIGHER); print(f'{q.name}: seed {s}, {int(mask.sum())} chunks, x {box[0]} to {box[2]}, z {box[1]} to {box[3]}, {len(lakes)} lakes above sea level {[v["level"] for v in lakes]}, rivers {[(r["kind"], len(r["points"]) * 10, r["rate"]) for r in rivers]}; ground against the formulas: median {np.median(off):.1f}, 99 % {np.quantile(off, .99):.1f}; {(out / (q.name + ".zip")).stat().st_size / 1e6:.1f} MB, {time.time() - began:.0f} s')

def sample_points(a, p, x0, z0): i = np.clip(((p[:, 0] - z0) / GRID).astype(int), 0, a.shape[0] - 1); j = np.clip(((p[:, 1] - x0) / GRID).astype(int), 0, a.shape[1] - 1); return a[i, j]

if __name__ == '__main__': main()
