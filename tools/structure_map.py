#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""
Structure placement maps on the clustered worlds, without the game (feature_writeup/plan_structure_placement.md).

  python3 tools/structure_map.py regions 34 35 36     wilderness, settled and founding areas and the largest settlement metas, on the map of world_map.py;
                                                      one part of one world closer: regions 35 --at X Z --size BLOCKS
  python3 tools/structure_map.py streets 34 35 36     the towns closer, with the streets and houses they get on their ground (tools/structure_paths.py)
  python3 tools/structure_map.py footprints           real sizes of settlements, forts and camps -> structure_footprints.csv
                                                      --trial: with the larger mushroom islands; nothing placed yet
  python3 tools/structure_map.py outline 34 35 village_plains '!settlements'
                                                      small map, made on request: lines (no fill) around the biomes of each
                                                      name. A name is a structure or group (where it may spawn), a map kind
                                                      ("Cold", as painted), a family or family/subgroup of biome_groups.csv, or a biome;
                                                      several joined by + are one line; ! in front = the land outside it
  python3 tools/structure_map.py compare 34 [family]  today's settings beside structure_map_rules.json
  python3 tools/structure_map.py stats 34 35 36       counts before and after, kinds missing, kinds that needed a pin
  python3 tools/structure_map.py salts 34 [tries]     how many kinds the best of many random grids still misses

Reads the saved layers of a seed (seed_preview/layers, else seed_preview/structures_src/layers), the pack's own structure files
through tools/structure_tuning_sim.js, each structure's biomes from the same files (metas: kubejs/exported/worldgen/structuregen.json)
and the trial rules in feature_writeup/seed_preview/structure_map_rules.json. Changes nothing in the pack.
Slots, weighted pick, frequency and meta share are the game's math. Not modeled: overlaps of ranked structures, earth
fill, surface checks, cave biomes (underground groups are left out), real village sizes.
"""
import csv, hashlib, heapq, json, math, subprocess, sys, tempfile, time
from collections import Counter, defaultdict
from multiprocessing import Pool
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
SEED = ROOT / 'feature_writeup/seed_preview'
WG = ROOT / 'kubejs/generation_scripts/worldgen'
CELL, FINE, HX, HZ = 80, 20, 8000, 20000        # region cell and layer cell in blocks; half sides of the border
RULES = json.loads((SEED / 'structure_map_rules.json').read_text())

# ── the game's random numbers ────────────────────────────────────────────────
M48, MUL, M64 = (1 << 48) - 1, 0x5DEECE66D, (1 << 64) - 1

class Rnd:                                       # java.util.Random as WorldgenRandom uses it
	def __init__(s, seed): s.s = (seed ^ MUL) & M48
	def bits(s, b):
		s.s = (s.s * MUL + 11) & M48; r = s.s >> (48 - b)
		return r - (1 << b) if b == 32 and r >> 31 else r
	def below(s, n):
		if n & (n - 1) == 0: return (n * s.bits(31)) >> 31
		while True:
			r = s.bits(31); m = r % n
			if r - m + n - 1 < (1 << 31): return m
	def long(s): return (s.bits(32) << 32) + s.bits(32)

def slots(seed, p):                              # RandomSpreadStructurePlacement: one chunk per cell
	sp, n, tri = p['spacing'], p['spacing'] - p['separation'], p.get('spread_type') == 'triangular'
	out = []
	for rx in range(-(HX // 16 // sp) - 2, HX // 16 // sp + 2):
		for rz in range(-(HZ // 16 // sp) - 2, HZ // 16 // sp + 2):
			r = Rnd(rx * 341873128712 + rz * 132897987541 + seed + p['salt'])
			f = (lambda: (r.below(n) + r.below(n)) // 2) if tri else (lambda: r.below(n))
			x = f(); out.append((rx * sp + x, rz * sp + f()))
	return out

def jhash(t):
	h = 0
	for c in t: h = (h * 31 + ord(c)) & 0xffffffff
	return h - (1 << 32) if h >> 31 else h

def mix(z):
	z &= M64; z = ((z ^ (z >> 30)) * 0xBF58476D1CE4E5B9) & M64; z = ((z ^ (z >> 27)) * 0x94D049BB133111EB) & M64
	return z ^ (z >> 31)

def roll(seed, x, z, h):                         # StructureFrequencies.roll
	a = mix(seed ^ 0x6A09E667F3BCC909); a = mix(a + x * 0x9E3779B97F4A7C15); a = mix(a + z * 0xC2B2AE3D27D4EB4F)
	return (mix(a + h * 0x165667B19E3779F9) >> 11) * 2.0 ** -53

legacy = lambda i: i.replace('creativeworldgen:', 'creativeengineering:')

# ── the pack's structure settings ────────────────────────────────────────────

def pack():
	sys.path.insert(0, str(ROOT / 'tools'))
	import gen_structure_groups as g
	P = g.Pack(); doc = json.loads(g.GROUPS.read_text())
	live = json.loads((ROOT / 'kubejs/exported/worldgen/structuregen.json').read_text())['structures']
	dump = lambda i: i in live and (i.startswith('creativeworldgen:meta/') or not P.pool_all.get(i))      # the pack files know an edit before the game has run; only the metas are read from the dump
	pools = {i: frozenset(live[i]['biomes']['resolved']) if dump(i) else P.pool_all.get(i, frozenset()) for i in P.all_ids}
	wet = {b for b in frozenset().union(*pools.values()) if b.endswith('ocean') or b.endswith('river')}; pools = {i: v if i in P.tag_members['water_ok'] else v - wet for i, v in pools.items()}      # biome_rules.water: not in the dump
	S = {}
	with tempfile.TemporaryDirectory() as t:
		subprocess.run(['node', str(ROOT / 'tools/structure_tuning_sim.js'), t + '/report.md', t], check=True, stdout=subprocess.DEVNULL)
		freq = json.loads(Path(t, 'frequencies.json').read_text()); factor = json.loads(Path(t, 'biome_frequency.json').read_text()); chance = json.loads(Path(t, 'rules_biome_chance.json').read_text())
		for n in doc['groups']:
			if n in RULES['left_out']: continue
			d = json.loads(Path(t, f'creativeworldgen/worldgen/structure_set/group/{n}.json').read_text())
			mem = [(s['structure'], s['weight']) for s in d['structures']]; ids = {i for i, _ in mem}; conv = defaultdict(list)
			for i in ids:
				a = P.meta.get(i, {}).get('anchor')
				if a: A, share = P.meta_entries(a if isinstance(a, list) else [a]), float(P.meta[i].get('share', 0))
				elif i in P.replaces: A, share = {P.replaces[i]}, P.converted[i]
				else: continue
				for k in A & ids: conv[k].append((i, share))
			C = {}
			for a, l in conv.items():
				at = 0; C[a] = []
				for i, sh in sorted(l): C[a].append((i, at, min(1, at + sh))); at = min(1, at + sh)
			S[n] = dict(p=d['placement'], mem=mem, conv=C, skip={i for l in conv.values() for i, _ in l}, freq=freq.get('creativeworldgen:group/' + n, {}))
	peace = doc['priority']['peaceful']
	return dict(sets=S, pools=pools, chance={i: [(k == 'default' or sorted(P.biome_entry(k)), v) for k, v in c.items()] for i, c in chance.items()}, harsh=g.resolve_biome_tag('creativeworldgen:harsh', P._raw, {}), harsh_groups=[k.split('group/')[1] for k in factor],
		hostile=[h for h in peace['hostile']], big=set(P.tag_members.get('priority/big_settlements', ())), tags=P.tag_members)

# ── layers and regions ───────────────────────────────────────────────────────

def blur(a, k):
	for ax in (0, 1):
		q = np.cumsum(np.pad(a, [(k + 1, k) if v == ax else (0, 0) for v in (0, 1)], 'edge'), ax)
		a = (np.take(q, range(2 * k + 1, q.shape[ax]), ax) - np.take(q, range(0, q.shape[ax] - 2 * k - 1), ax)) / (2 * k + 1)
	return a

def far(m, cap=60):                              # cells to the nearest marked cell (octagonal steps), up to cap
	d = np.where(m, 0, 1e6).astype(np.float32)
	for _ in range(cap):
		e = np.pad(d, 1, constant_values=1e6); s = np.minimum.reduce([e[:-2, 1:-1], e[2:, 1:-1], e[1:-1, :-2], e[1:-1, 2:]]) + 1
		t = np.minimum.reduce([e[:-2, :-2], e[:-2, 2:], e[2:, :-2], e[2:, 2:]]) + 1.414; n = np.minimum(d, np.minimum(s, t))
		if (n == d).all(): break
		d = n
	return np.minimum(d, cap)

def label(m):                                    # connected pieces
	L = np.zeros(m.shape, int); k = 0; H, W = m.shape
	for i, j in zip(*np.nonzero(m)):
		if L[i, j]: continue
		k += 1; L[i, j] = k; st = [(i, j)]
		while st:
			a, b = st.pop()
			for c, d in ((a + 1, b), (a - 1, b), (a, b + 1), (a, b - 1)):
				if 0 <= c < H and 0 <= d < W and m[c, d] and not L[c, d]: L[c, d] = k; st.append((c, d))
	return L

GROUPS_ = {r['biome']: (r['family'], r['subgroup']) for r in csv.DictReader(open(SEED / 'biome_groups.csv'))}

def terrain(no):                                 # the saved layers alone, enough for a map; the approved worlds first, as in tools/world_map.py
	p = SEED / f'layers/seed_{no}.npz'; z = np.load(p if p.exists() else SEED / f'structures_src/layers/seed_{no}.npz'); N = [str(v) for v in z['names']]
	w = dict(no=no, seed=int(z['seed'][0]), names=N, short=[n.split(':')[1] for n in N], biome=z['biome'], y=z['height'].astype(np.float32), sea=z['sea'], lake=z['lake'], sky=z['sky'], zone=z['zone'], rivers=z['rivers'], ridges=z['ridges'], ponds=z['ponds'])
	k = CELL // FINE; c = lambda a, f: f(a.reshape(a.shape[0] // k, k, a.shape[1] // k, k), axis=(1, 3))
	w['c_land'] = c(~w['sea'], np.mean) > .5; w['c_y'] = c(w['y'], np.mean); w['c_rough'] = c(w['y'], np.max) - c(w['y'], np.min)
	w['c_biome'] = w['biome'][k // 2::k, k // 2::k]; w['c_band'] = w['zone'][k // 2::k, k // 2::k]; w['c_lake'] = c(w['lake'], np.mean) > .3
	return w

def world(no):                                   # with distances and regions
	w = terrain(no); r = np.zeros(w['c_land'].shape, bool); i = ((w['rivers'][:, 0] + HZ) // CELL).astype(int); j = ((w['rivers'][:, 1] + HX) // CELL).astype(int); ok = (i >= 0) & (i < r.shape[0]) & (j >= 0) & (j < r.shape[1]); r[i[ok], j[ok]] = True; w['c_river'] = r
	w['coast'] = far(~w['c_land']) * CELL; w['shore'] = far(w['c_land']) * CELL    # blocks from land to the sea, and from the sea to land
	regions(w); return w

def spread(a, k, f):                             # f = np.maximum or np.minimum over a square of 2k + 1 cells
	for ax in (0, 1):
		q = np.pad(a, [(k, k) if v == ax else (0, 0) for v in (0, 1)], 'edge'); a = f.reduce([np.take(q, range(s, s + a.shape[ax]), ax) for s in range(2 * k + 1)])
	return a

def pieces(m):                                   # number and size in cells of the connected piece every cell lies in, row by row; fast on the fine cells
	runs = []; up = []; old = []
	def top(a):
		while up[a] != a: up[a] = up[up[a]]; a = up[a]
		return a
	for i, row in enumerate(m):
		e = np.flatnonzero(np.diff(np.r_[0, row.astype(np.int8), 0])); new = []; o = 0
		for a, b in zip(e[::2].tolist(), e[1::2].tolist()):
			n = len(up); up.append(n); runs.append((i, a, b)); new.append((a, b, n))
			while o < len(old) and old[o][1] <= a: o += 1
			q = o
			while q < len(old) and old[q][0] < b: x, y = top(old[q][2]), top(n); up[max(x, y)] = min(x, y); q += 1
		old = new
	L = np.zeros(m.shape, np.int32)
	for n, (i, a, b) in enumerate(runs): L[i, a:b] = top(n) + 1
	return L, np.bincount(L.ravel(), minlength=len(up) + 1)[L]

def wilderness(w, R):
	"""Land without settlements, on the layer cells (owner, STP-31, STP-36 and the mountain and coast rules): its biomes and all
	frozen land, everything above the snow line, whole mountain ranges down to their foot, fast changes of height, steep coasts.
	Flat patches stay open as holes. w['why']: what made a cell wild, for the statistics."""
	sea = w['sea']; land = ~sea; y = np.where(sea, 62, w['y']); km = (FINE / 1000) ** 2; sh = np.array(w['short']); B = w['biome']; z = np.minimum(w['zone'], 4); q = R['wild']
	named = land & (np.isin(sh, R['wild_biomes'])[B] | np.isin(z, R['wild_bands'])); basalt = land & np.isin(sh, q['basalt'])[B]
	rise = spread(y, 2, np.maximum) - spread(y, 2, np.minimum)                     # change of height within 100 blocks; the sea counts as its surface
	snow = land & (y >= np.array(q['snow_line_by_band'])[z]); steep = land & (rise >= q['steep'])
	# mountain ranges: from the ridge line down to the foot. crest: height of the nearest ridge; foot: lowest ground around it
	crest = np.zeros(y.shape, np.float32); i = ((w['ridges'][:, 0] + HZ) // FINE).astype(int).clip(0, y.shape[0] - 1); j = ((w['ridges'][:, 1] + HX) // FINE).astype(int).clip(0, y.shape[1] - 1); crest[i, j] = y[i, j]
	for _ in range(q['range_reach'] // FINE): g = spread(crest, 1, np.maximum); crest = np.where(crest > 0, crest, g)
	foot = blur(spread(y[::2, ::2], q['range_reach'] // FINE // 2, np.minimum), 6).repeat(2, 0).repeat(2, 1); mount = land & (crest > 0) & (y >= foot + q['range_foot'] * (crest - foot)) & (crest - foot >= 40)
	high = land & (y >= np.array(R['wild_height_by_band'])[z]); m = steep | mount | high; m = land & (blur(m.astype(float), 2) > .5)
	# coasts: the strip within 120 blocks of the sea is wild where the land behind it stands high, and open where it is shallow
	near = land & (spread(sea, 6, np.maximum)); cliff = near & (spread(np.where(land, y, 62), 3, np.maximum) - 62 >= q['steep_coast']) & (spread(rise, 2, np.maximum) >= q['steep']); cliff = near & (blur(cliff.astype(float), 2) > .5); m = np.where(near, cliff | m & (rise >= q['steep']), m)
	flat = blur((rise <= q['flat']).astype(float), 2) > .75; flat &= land; L, A = pieces(flat); flat &= A * km >= q['hole_km2']
	# frozen land is wilderness, except wide flat ground, which opens more easily near a mountain range (CNT-128)
	o = q['frozen']; cold = land & np.isin(z, R['wild_bands']); r = np.zeros((y.shape[0] // 4, y.shape[1] // 4), bool); r[(i // 4).clip(0, r.shape[0] - 1), (j // 4).clip(0, r.shape[1] - 1)] = True; close = np.clip(1 - far(r, o['range_blocks'] // CELL + 1) * CELL / o['range_blocks'], 0, 1).repeat(4, 0).repeat(4, 1)
	listed = land & np.isin(sh, R['wild_biomes'])[B]; plain = cold & ~(listed | snow | m & ~flat | basalt | w['lake']); even = blur((plain & (rise <= o['flat'])).astype(float), 5); opened = plain & (even + o['range_bonus'] * close >= o['share_flat']) & (even > .3); opened = plain & (blur(opened.astype(float), 3) > .5)
	L, A = pieces(opened); opened &= A * km >= o['least_km2']; w['opened'] = opened; named = named & ~opened; keep = named | snow; m = m & ~flat | keep; m &= land
	L, A = pieces(land & ~m); m |= land & ~m & (A * km < q['fill_km2']) & ~flat & ~opened              # small gaps that are not flat belong to it
	lake = w['lake'] & land; m |= lake                                              # lakes up to their shore (CNT-127)
	L, A = pieces(land & ~m); m |= land & ~m & (A * km < q['speck_km2'])
	L, A = pieces(m); m &= (A * km >= R['wild_least_km2']); w['fine_wild'] = m | basalt | spread(basalt, 1, np.maximum) & land
	w['why'] = {'biome or frozen': named, 'snow line': snow, 'mountain range': mount, 'steep': steep, 'steep coast': cliff, 'basalt': basalt, 'flat hole': flat & (blur(m.astype(float), 12) > .5) & ~m}

def regions(w):
	"""Wilderness first (0 settlements), then the land of the swamp and the mushroom villages, searched on its own (STP-70), then settled
	regions in the best of what is left. w['town']: number of the area, w['own']: 1 swamp, 2 mushroom, 0 every other settlement."""
	R = RULES['regions']; land = w['c_land']; sh = np.array(w['short']); b = w['c_biome']
	wilderness(w, R); k = CELL // FINE; isl = label(land); IA = np.bincount(isl.ravel()) * (CELL / 1000) ** 2; IA[0] = 0; w['small'] = land & (IA[isl] < R['small_island_km2'])
	w['wild'] = land & (w['fine_wild'].reshape(land.shape[0], k, land.shape[1], k).mean((1, 3)) >= .5) | w['small']; L, A = pieces(~w['sea']); tiny = ~w['sea'] & (A * (FINE / 1000) ** 2 < R['small_island_km2'])      # small islands up to their coast
	w['fine_wild'] |= spread(np.repeat(np.repeat(w['small'], k, 0), k, 1), k, np.maximum) & tiny; w['fine_wild'] |= w['sky'] > 0      # floating islands too (STP-65)
	w['ice'] = ~land & np.isin(sh, ['frozen_ocean', 'deep_frozen_ocean'])[b]
	fam = [GROUPS_.get(n, ('', '')) for n in sh]; op = np.array([R['open'].get('/'.join(f), R['open'].get(f[0], .3)) for f in fam])[b]
	flat = np.clip(1 - w['c_rough'] / 26, 0, 1);
	rng = np.random.default_rng(abs(w['seed']) % 2 ** 63); T = np.zeros(land.shape, int); C = []; block = np.zeros(land.shape, bool); own = np.zeros(land.shape, np.uint8)
	def add(where, free, near, s, km2, kind):
		nonlocal block
		c = np.where(where & free & ~block, near, -1); p = np.unravel_index(int(c.argmax()), c.shape)
		if c[p] <= 0: return False
		n = int(rng.uniform(*km2) / (CELL / 1000) ** 2); ok = free & ~block & (isl == isl[p]); cost = 1.35 - s; d = np.full(s.shape, 1e9); d[p] = 0
		for _ in range(70):                          # spreads along flat, open land first
			e = np.pad(d, 1, constant_values=1e9); m_ = np.minimum.reduce([e[:-2, 1:-1], e[2:, 1:-1], e[1:-1, :-2], e[1:-1, 2:]]) + cost; m2 = np.minimum.reduce([e[:-2, :-2], e[:-2, 2:], e[2:, :-2], e[2:, 2:]]) + 1.414 * cost; v = np.where(ok, np.minimum(d, np.minimum(m_, m2)), 1e9)
			if (v == d).all(): break
			d = v
		f = np.sort(d[d < 1e8]); lim = f[min(n, len(f)) - 1]; g = blur((d <= lim).astype(float), 1) > .45; g &= ok; k = len(C) + 1; T[g] = k; own[g] = kind; block |= far(g, R['apart'] // CELL + 2) * CELL < R['apart']; C.append((int(p[1] * CELL - HX), int(p[0] * CELL - HZ), round(float(g.sum()) * (CELL / 1000) ** 2, 1), int(min(w['c_band'][p], 4)))); return True
	for kind, q_ in enumerate(R['own'].values(), 1):  # swamp and mushroom villages: the flattest ground well inside their biome, one area per swamp or island
		m = land & np.isin(sh, q_['biomes'])[b]; P, A = pieces(m); m &= A * (CELL / 1000) ** 2 >= q_['least_km2']; deep = blur(m.astype(float), 3); s_ = np.where(m, .5 * flat + .5 * deep, 0); near_ = blur(s_, 3); tries = q_['most']
		while tries and (m & ~block).any():
			p = np.unravel_index(int(np.where(m & ~block, near_, -1).argmax()), m.shape); part = P == P[p]
			if not add(part, m, near_, s_, q_['km2'], kind): break
			m &= ~part; tries -= 1
	L, A = pieces(T > 0); T[A * (CELL / 1000) ** 2 < .12] = 0; own[T == 0] = 0      # no crumbs beside an area (STP-24)
	settle(w, R, T, own, C, op, isl, IA, rng)

def settle(w, R, T, own, C, op, isl, IA, rng):
	"""Settled areas (CNT-127), on the layer cells. Each starts at water: a river junction, a group of rivers, a river mouth, a lake or a
	shallow coast, and spreads while its cost lasts; distance, changes of height, wooded land and river crossings cost. First the few large
	ones where the land carries most, at a lower cost, then the moderate and the small ones by climate band. Obstacles stay out as holes.
	w['fine_town'], w['fine_own'] on 20-block cells; w['town'] on the region cells for the placement."""
	q = R['settled']; k = CELL // FINE; sea = w['sea']; land = ~sea; y = np.where(sea, 62, w['y']).astype(np.float32); z = np.minimum(w['zone'], 4); big = lambda a: np.repeat(np.repeat(a, k, 0), k, 1); km = (FINE / 1000) ** 2
	ok = land & ~w['fine_wild']; H, W_ = ok.shape; cut = lambda a, f: f(a.reshape(H // k, k, W_ // k, k), axis=(1, 3))
	rise = spread(y, 2, np.maximum) - spread(y, 2, np.minimum); bump = spread(y, 1, np.maximum) - spread(y, 1, np.minimum)
	# rivers above ground, by line: where two lines meet is a junction
	r = w['rivers']; i = ((r[:, 0] + HZ) // FINE).astype(int).clip(0, H - 1); j = ((r[:, 1] + HX) // FINE).astype(int).clip(0, W_ - 1); up = (y[i, j] <= 110) & ~w['lake'][i, j] & land[i, j]; i, j, n = i[up], j[up], r[up, 2] + 1
	hi = np.zeros((H, W_), np.float32); lo = np.full((H, W_), 1e6, np.float32); np.maximum.at(hi, (i, j), n); np.minimum.at(lo, (i, j), n); river = hi > 0; hi = spread(hi, 2, np.maximum); lo = spread(lo, 2, np.minimum); fork = river & (hi != lo)
	L, A = pieces(w['lake']); lake = w['lake'] & (A * km >= .02); sq = lambda m, d: spread(m, d // FINE, np.maximum); group = np.clip(blur(river.astype(float), 20) / q['group'], 0, 1)
	g = q['start']; V = np.maximum.reduce([g['junction'] * sq(fork, 100), g['mouth'] * (sq(river & sq(sea, 80), 140)), g['lake'] * sq(lake, 120), sq(river, 80) * (g['river'] + (g['group'] - g['river']) * group), g['coast'] * sq(sea, 120)])
	V = np.where(ok & (rise <= 20) & (big(op) > .1), V * (1 - rise / 60), 0)
	# cost of a block of way in a cell
	hang = blur(spread(rise, q['ahead'] // FINE, np.maximum), 1); F = 1 + (hang / q['rise']) ** 2 + q['closed'] * (1 - big(op)) + q['river'] / FINE * river; F = np.where(sq(sea, 120) & (rise <= 20), np.minimum(F, q['shore']), F); e = q['holes']; pond = np.zeros((H, W_), bool); a = w['ponds']; pond[((a[:, 0] + HZ) // FINE).astype(int).clip(0, H - 1), ((a[:, 1] + HX) // FINE).astype(int).clip(0, W_ - 1)] = True; pond &= land & ~w['lake']
	wide = lambda m, d: far(m, d // FINE + 1) * FINE <= d; L, A = pieces(bump >= e['bump']); knoll = (L > 0) & (A > q['pin_cells'])      # holes: wider than the obstacle itself (CNT-130)
	ring = wide(lake, e['lake']) | wide(pond, e['pond']); hole = wide(knoll, e['bump_wider']) | ring | spread(fork, 1, np.maximum) & sq(river, 20) | (blur(river.astype(float), 2) > .5)
	c_ok = cut(ok.astype(float), np.mean) >= .5; c_F = cut(np.where(ok, F, 8), np.mean); c_y = cut(y, np.mean); c_z = z[k // 2::k, k // 2::k]
	def grow(p, may, F, y, cell, most, reach, ease, bend):      # cheapest cells first; bend: distance from the start at which a block costs twice as much
		H, W_ = F.shape; cost = {p: 0.}; heap = [(0., p)]; done = []; seen = set(); y0 = float(y[p]); climb = q['climb'] * ease; lift = q['lift']; ease = cell * ease
		while heap and len(done) < most:
			d, a = heapq.heappop(heap)
			if a in seen: continue
			if d > reach: break
			seen.add(a); done.append(a); ya = float(y[a])
			for di, dj, l in ((1, 0, 1), (-1, 0, 1), (0, 1, 1), (0, -1, 1), (1, 1, 1.414), (1, -1, 1.414), (-1, 1, 1.414), (-1, -1, 1.414)):
				b = (a[0] + di, a[1] + dj)
				if b in seen or not (0 <= b[0] < H and 0 <= b[1] < W_) or not may[b]: continue
				yb = float(y[b]); e = d + l * ease * float(F[b]) * (1 + math.hypot(b[0] - p[0], b[1] - p[1]) * cell / bend + abs(yb - y0) / lift) + climb * abs(yb - ya)
				if e < cost.get(b, 1e18): cost[b] = e; heapq.heappush(heap, (e, b))
		return done
	# starts: the best cell of every region cell, the best ones first, 400 blocks apart
	v = cut(V, np.max); v = v * (1 + R['chance'] * rng.normal(size=v.shape)); taken = np.zeros(v.shape, bool); S = []
	for a in np.argsort(-v, axis=None):
		p = np.unravel_index(int(a), v.shape)
		if v[p] <= .15: break
		if taken[p] or not c_ok[p]: continue
		taken[max(p[0] - 5, 0):p[0] + 6, max(p[1] - 5, 0):p[1] + 6] = True; b = V[p[0] * k:p[0] * k + k, p[1] * k:p[1] * k + k]; m = np.unravel_index(int(b.argmax()), b.shape); S.append((p, (int(p[0] * k + m[0]), int(p[1] * k + m[1])), float(v[p]), int(c_z[p])))
	Q = q['sizes']; e = Q['large']; most = int(e['km2'][1] / (CELL / 1000) ** 2); room = [len(grow(p, c_ok, c_F, c_y, CELL, most, e['reach'], e['ease'], e['bend'])) * (CELL / 1000) ** 2 if b else 0 for p, _, _, b in S]      # what the land carries
	town = np.zeros((H, W_), np.int32); fown = np.zeros((H, W_), np.uint8); size = {}
	for n_ in np.unique(T[T > 0]): m = (blur((big(T) == n_).astype(float), 5) > .5) & land & ~w['lake']; town[m] = n_; fown[m] = own[T == n_][0]
	near = far(T > 0) * CELL; masses = set(); used = set(); failed = set(); land_b = np.bincount(z[land], minlength=5) * km
	def place_(n_, size_, bands, score):
		nonlocal near
		e = Q[size_]; got = 0; may = ok & (town == 0) & (big(near) >= e['apart'])
		for a in sorted((a for a in range(len(S)) if a not in used and S[a][3] in bands), key=lambda a: -score(a)):
			if got >= n_: break
			p, f, _, b = S[a]
			if near[p] < e['apart'] or score(a) <= 0: continue
			km2 = rng.uniform(*e['km2'])
			if (a, size_) in failed or not may[f]: continue
			D = np.array(grow(f, may, F, y, FINE, int(km2 / km), e['reach'], e['ease'], e['bend'])); c0 = np.maximum(D.min(0) // k - 1, 0) * k; box = tuple(slice(int(u), int((v // k + 2) * k)) for u, v in zip(c0, D.max(0)))      # only the part around the area
			g = np.zeros((H, W_), bool)[box]; g[tuple((D - c0).T)] = True; g = (blur(g.astype(float), 2) > .5) & may[box]; g &= ~hole[box]
			if g.any(): L, A = pieces(g); g &= A == (A * g).max(); L, A = pieces(~g); g |= ~g & (A <= q['pin_cells']) & may[box]      # no threads, one piece, no pinholes
			if g.sum() * km < e['least']: failed.add((a, size_)); continue
			used.add(a); C.append((int(f[1] * FINE - HX), int(f[0] * FINE - HZ), round(float(g.sum()) * km, 1), b)); town[box][g] = len(C); size[len(C)] = size_; near = np.minimum(near, far(cut(town == len(C), np.any)) * CELL); masses.add(int(isl[p])); met.add(kind(a)); got += 1
		return got
	family = [KIND_OF.get(GROUPS_.get(n, ('', ''))[0]) for n in w['short']]; kind = lambda a: 'cold' if S[a][3] == 1 else 'frozen' if S[a][3] == 0 else family[w['biome'][S[a][1]]]; met = set()      # a type the world has not got yet is preferred
	new = lambda a: q['new_type'] * (kind(a) is not None and kind(a) not in met) + q['new_land'] * (int(isl[S[a][0]]) not in masses and IA[isl[S[a][0]]] >= R['landmass_km2']); count = {}
	for _ in range(q['large']): place_(1, 'large', [b for b in range(5) if sum(size.get(n + 1) == 'large' and c[3] == b for n, c in enumerate(C)) < q['large_per_band']], lambda a: room[a] * q['large_by_band'][S[a][3]] * (.6 + .4 * S[a][2]) if room[a] >= Q['large']['least'] else 0)
	for s_ in ('moderate', 'small'):
		for b in range(5):
			for _ in range(int(q[s_ + '_per_100_km2'][b] * land_b[b] / 100 + .5)): place_(1, s_, [b], lambda a: S[a][2] * min(1, max(room[a], .3) / Q[s_]['km2'][1]) ** .5 + new(a))
	w['fine_town'] = town; w['fine_own'] = fown; w['size'] = size; plain = (town > 0) & (fown == 0); w['fine_wild'] &= ~plain; T[:] = 0; m = cut(town > 0, np.mean) >= .5; T[m] = cut(town, np.max)[m]; own[:] = np.where(m, cut(fown, np.max), 0)
	w['found'] = founding(town, fown, q['founding'], river, ring, sea); w['type'] = types(w, town, fown, z)
	w['wild'] &= (T == 0) | (own > 0); w['town'] = T; w['own'] = own; w['centers'] = C

def founding(town, own, q, river, shore, sea):
	"""Where a settlement or a meta structure may start (CNT-131, STP-38): inside the settled areas a strip along the rivers, around lakes and
	ponds and along the coast. It keeps off the edge of the area, except at the water. Where that is too little of an area its strips get
	wider, up to q['widest'] times. Swamp and mushroom areas without water take their middle."""
	cap = int(max(q['river'], q['shore'], q['coast']) * q['widest'] // FINE + 1); way = np.minimum.reduce([far(m, cap) * FINE / q[k] for m, k in ((river, 'river'), (shore, 'shore'), (sea, 'coast'))])      # 1 = edge of the plain strip
	near = lambda m, d: far(m, d // FINE + 1) * FINE <= d; on = town > 0; inner = on & (~near(~on & ~sea & ~shore & ~river, q['edge']) | near(sea, q['edge'] * 2)); all_ = np.bincount(town.ravel()); wide = np.ones(len(all_))
	for f in np.linspace(1, q['widest'], 7): part = np.bincount(town[inner & (way <= wide[town])], minlength=len(all_)); poor = part < q['least_share'] * all_; wide[poor] = f
	got = inner & (way <= wide[town]); part = np.bincount(town[got], minlength=len(all_)); poor = part < q['least_share'] * all_ * np.where(np.isin(np.arange(len(all_)), town[own > 0]), 1, .3); poor[0] = False; got |= poor[town] & on & ~near(~on, q['middle'])
	L, A = pieces(got); got &= A * (FINE / 1000) ** 2 >= q['speck_km2']; return got

TYPES = dict(temperate=(40, 200, 70), desert=(255, 214, 40), red_desert=(255, 128, 20), terracotta=(206, 44, 38), dry=(164, 92, 40), wet=(0, 152, 130), cold=(64, 122, 246), frozen=(138, 86, 236), swamp=(92, 104, 20), mushroom=(255, 74, 206))
KIND_OF = {'Sand': 'desert', 'Red sand': 'red_desert', 'Terracotta': 'terracotta', 'Savanna': 'dry', 'Jungle': 'wet', 'Forest': 'temperate', 'Plains': 'temperate'}
def types(w, town, own, z):                      # area number: its type, by most of its land (CNT-129); the founding area has the type of its settled area
	N = list(TYPES); vote = np.array([N.index(KIND_OF[f]) if f in KIND_OF else -1 for f in (GROUPS_.get(n, ('', ''))[0] for n in w['short'])]); out = {}
	for n in np.unique(town[town > 0]):
		m = town == n; k = int(own[m][0]); band = np.bincount(z[m], minlength=5).argmax(); v = vote[w['biome'][m]]; v = v[v >= 0]
		out[int(n)] = 'swamp' if k == 1 else 'mushroom' if k == 2 else 'frozen' if band == 0 else 'cold' if band == 1 else N[np.bincount(v).argmax()] if len(v) else ('temperate', 'dry', 'desert')[band - 2]
	return out

# ── placement ────────────────────────────────────────────────────────────────
at = lambda a, x, z: a[min(max((z + HZ) // CELL, 0), a.shape[0] - 1), min(max((x + HX) // CELL, 0), a.shape[1] - 1)]

def place(w, K, new, salt=None, only=None):
	"""Starts as (group, structure, anchor, x, z, biome, pinned). new: with the trial rules; salt: {group: other salt}."""
	N, seed, B = w['names'], w['seed'], w['biome']; T = RULES; out = []; ix = {n: i for i, n in enumerate(N)}; harsh = {ix[b] for b in K['harsh'] if b in ix}; placement = {}
	for n, S in K['sets'].items():
		p = dict(S['p']); p.update(T['grids'].get(n, {}) if new and n not in T['untouched'] else {}); p['salt'] = (salt or {}).get(n, p['salt']); placement[n] = p
	sl = {}
	def slot_of(n):
		if n not in sl: sl[n] = slots(seed, placement[n])
		return sl[n]
	every = new
	for n, S in K['sets'].items():
		if only and n not in only: continue
		new = every and n not in T['untouched']
		fit = {i: frozenset(ix[b] for b in K['pools'].get(i, ()) if b in ix) for i, _ in S['mem']}; can = set().union(*[f for i, f in fit.items() if i not in S['skip']]); ex = S['p'].get('exclusion_zone'); near = None
		if ex:
			c = ex['chunk_count']; o = ex['other_set'].split('group/')[1]; grid = slot_of(o)
			if new: grid = [(int(x) >> 4, int(z) >> 4) for g_, _, _, x, z, _, _ in out if g_ == o]      # real settlements instead of every slot of their grid
			near = {(x, z) for a, b in grid for x in range(a - c, a + c + 1) for z in range(b - c, b + c + 1)}
		h = {i: jhash(legacy(i)) for i, _ in S['mem']}; mh = {a: jhash('meta-share:' + legacy(a)) for a in S['conv']}; total = sum(v for _, v in S['mem']); thin = K['thin'].get(n, 1.) if new else 1.; flat = K['flat'] if new else {}
		for cx, cz in slot_of(n):
			x, z = cx * 16 + 8, cz * 16 + 8
			if abs(x) >= HX or abs(z) >= HZ or (new and min(HX - abs(x), HZ - abs(z)) < T['border_margin']): continue
			b = int(B[(z + HZ) // FINE, (x + HX) // FINE])
			if b not in can or (near and (cx, cz) in near): continue
			k = thin
			if new and n in T['zones']:
				q = T['zones'][n]; k *= q['settled'] if at(w['town'], x, z) else q['wild'] if at(w['wild'], x, z) else q['country']      # swamp and mushroom areas are both
			if k <= 0: continue
			r = Rnd(seed); a1, a2 = r.long(), r.long(); r = Rnd((cx * a1) ^ (cz * a2) ^ seed); left, tot = list(S['mem']), total; k *= (1. if b in harsh else .5) if n in K['harsh_groups'] else 1.
			while left and tot > 0:
				j = r.below(tot); i = 0
				for i, (_, v) in enumerate(left):
					j -= v
					if j < 0: break
				s, v = left.pop(i); tot -= v
				if s in S['skip'] or b not in fit[s]: continue
				if every and any(m in s and min(at(w['c_band'], x, z), 4) not in v for m, v in T['metas']['bands'].items()): continue      # climate band, trial only: the game has no such rule yet
				if s in K['chance'] and roll(seed, cx, cz, jhash(legacy(s)) ^ 0x2C1B3C6D) >= next((v for e, v in K['chance'][s] if e is True or N[b] in e), 1.): continue      # biome_chance: the slot goes to the next member
				f = S['freq'].get(s, 1.) if not new or s not in T['frequency'] else T['frequency'][s]
				if new and s in T['depth']:
					lo, hi = T['depth'][s]; e = at(w['shore'], x, z)
					if not lo <= e <= hi: f *= .25
				if roll(seed, cx, cz, h[s]) < min(1., f * flat.get(s, 1.)) * k:
					got = s
					if s in S['conv']:
						u = roll(seed, cx, cz, mh[s])
						for m, lo, hi in S['conv'][s]:
							if lo <= u < hi and b in fit[m]: got = m
					out.append((n, got, s, x, z, N[b], False))
				break
	return after(w, K, out, every, only)

def after(w, K, out, new, only):
	P = {g: np.array([(o[3], o[4]) for o in out if o[0] == g] or [(1e9, 1e9)]) for g in ('settlements', 'remote')}
	out = [o for o in out if not (o[0] in K['hostile'] and (np.abs(P['settlements'] - (o[3], o[4])).max(1).min() < 192 or np.abs(P['remote'] - (o[3], o[4])).max(1).min() < 64))]
	if not new: return out
	F = RULES['spawn_free']; out = [o for o in out if o[0] not in F['groups'] or math.hypot(o[3], o[4]) >= F['blocks']]      # STP-132
	G = RULES['same_kind_gap']; keep = []; seen = defaultdict(list)
	for o in sorted(out, key=lambda o: roll(w['seed'], o[3], o[4], 77)):      # a fixed random order, so it does not matter which chunk comes first
		g = G.get(o[0], 0)
		if g and any((o[3] - a) ** 2 + (o[4] - b) ** 2 < g * g for a, b in seen[o[2]]): continue
		seen[o[2]].append((o[3], o[4])); keep.append(o)
	if RULES['every_kind']: keep += pins(w, K, keep, only)
	return keep

def pins(w, K, out, only):
	"""One place for every kind that is still missing and has a biome on this map."""
	have = {(o[0], o[1]) for o in out} | {(o[0], o[2]) for o in out}; B = w['c_biome']; ix = {n: i for i, n in enumerate(w['names'])}; add = []; rng = np.random.default_rng(abs(w['seed']) % 2 ** 62); H, W_ = B.shape; yy, xx = np.mgrid[:H, :W_]; margin = np.minimum(HX - np.abs(xx * CELL - HX), HZ - np.abs(yy * CELL - HZ)) >= RULES['border_margin']
	for n, S in K['sets'].items():
		if n in RULES['untouched'] or only and n not in only: continue
		pts = [(o[3], o[4]) for o in out if o[0] == n]
		for i, _ in S['mem']:
			if (n, i) in have: continue
			p = [ix[b] for b in K['pools'].get(i, ()) if b in ix]; m = np.isin(B, p) & margin
			if n == 'settlements': m &= ~w['wild'] | (w['own'] > 0)
			if not m.any(): continue
			I = np.argwhere(m); I = I[rng.integers(0, len(I), 60)]; q = I[:, ::-1] * CELL + CELL // 2 - (HX, HZ)
			d = np.min([np.hypot(q[:, 0] - a, q[:, 1] - b) for a, b in pts], 0) if pts else np.zeros(len(q)); v = q[int(d.argmax())]; pts.append(tuple(v)); add.append((n, i, i, int(v[0]), int(v[1]), w['names'][B[(v[1] + HZ) // CELL, (v[0] + HX) // CELL]], True))
	return add

def _today(q): return [(o[0], o[2]) for o in place(q[0], q[1], False)]
def flatten(W, K):
	"""Chance factor per kind, so that a group keeps "thin" of its starts and the cut comes from its common kinds."""
	with Pool(min(4, len(W))) as Q: c = Counter(v for l in Q.map(_today, [(w, K) for w in W]) for v in l)
	out = {}; e = RULES['even_out']; K['today'] = Counter()
	for (g, _), v in c.items(): K['today'][g] += v
	for n, S in K['sets'].items():
		m = {i: v for (g, i), v in c.items() if g == n}
		if not m: continue
		goal = sum(m.values()); med = np.median(list(m.values())); want = {i: v * (med / v) ** e for i, v in m.items()}; top = {i: m[i] / max(S['freq'].get(i, 1.), 1e-6) for i in m}; k = 1.
		for _ in range(30): k *= goal / max(sum(min(k * want[i], top[i]) for i in m), 1e-6)      # nothing can be more common than its slots allow
		for i in m: out[i] = float(min(k * want[i], top[i]) / m[i])
	return out

def _trial(q): return Counter(o[0] for o in place(q[0], q[1], True) if not o[6])
def settle_thin(W, K, today):
	"""The gap, depth and border rules remove starts too: adjusts the chance until a group really keeps its "thin" share."""
	K['thin'] = dict(RULES['thin'])
	for _ in range(3):
		with Pool(min(4, len(W))) as Q: c = sum(Q.map(_trial, [(w, K) for w in W]), Counter())
		K['thin'] = {n: v * float(np.clip(RULES['thin'][n] * today[n] / max(c[n], 1), .3, 3)) if today[n] else v for n, v in K['thin'].items()}

# ── pictures ─────────────────────────────────────────────────────────────────
RED, YELLOW, WHITE, BLACK, INK, GRAY = '#ff0000', '#ffee00', '#ffffff', '#000000', '#191919', '#666666'     # markers: none of them is a map color
rgb = lambda c: [int(c[i:i + 2], 16) for i in (1, 3, 5)]
WATER = '#3a80cd'                                # rivers and lakes, which the previews do not draw
font = lambda k, b=False: ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf' % ('-Bold' if b else ''), k)

KINDS = {r['kind']: r for r in csv.DictReader(open(SEED / 'map_kinds.csv'))}       # colors and rules shared with the overworld previews: plan_continents.md 2.27
KIND = {r['biome']: r['map_kind'] for r in csv.DictReader(open(SEED / 'biome_groups.csv'))}

def paint(w):
	"""Kind of every layer cell, as a number in KINDS."""
	if 'paint' in w: return w['paint']
	K = list(KINDS); ix = K.index; back = 255; low = [ix('forest'), ix('plains'), ix('cold')]; z = w['zone']; sea = w['sea']
	a = np.array([back if KIND.get(n, 'land behind') == 'land behind' else ix(KIND[n]) for n in w['short']], np.uint8)[w['biome']]
	m = np.isin(a, low); a[m & (z == 1)] = ix('cold'); a[m & (z == 0)] = ix('frozen')
	a = np.where(sea, np.array([ix('cold_ocean')] * 2 + [ix('lukewarm_ocean')] * 2 + [ix('warm_ocean')], np.uint8)[np.minimum(z, 4)], a)
	for _ in range(200):                             # shores and river biomes take the nearest land behind them
		todo = (a == back) & ~sea
		if not todo.any(): break
		src = np.pad(np.where(sea, back, a), 1, constant_values=back); n = np.full(a.shape, back, np.uint8)
		for q in (src[:-2, 1:-1], src[2:, 1:-1], src[1:-1, :-2], src[1:-1, 2:]): n = np.where(n == back, q, n)
		if (n[todo] == back).all(): break
		a = np.where(todo, n, a)
	a[a == back] = ix('plains'); a[w['sky'] > 0] = ix('special'); w['paint'] = a.astype(np.uint8); return w['paint']

def colored(w, bpp):                             # flat: one color per kind, no shading
	a = fit(paint(w), bpp); c = np.array([rgb(v['color']) for v in KINDS.values()], np.uint8)[a]; c[fit(w['lake'].astype(np.uint8), bpp) > 0] = rgb(WATER); return c

def rivers(d, w, bpp, width):
	for i in np.unique(w['rivers'][:, 2]): d.line([((x + HX) / bpp, (z + HZ) / bpp) for z, x, _ in w['rivers'][w['rivers'][:, 2] == i]], fill=WATER, width=width)

def shown(w): return {k for i, k in enumerate(KINDS) if (paint(w) == i).any()}

def base(w, bpp):
	im = Image.fromarray(colored(w, bpp)); rivers(ImageDraw.Draw(im), w, bpp, 1); return im, shown(w)

def dots(im, L, bpp):                            # L: x, z, radius, color, shape
	d = ImageDraw.Draw(im)
	for x, z, r, c, s in sorted(L, key=lambda v: v[2]):
		X, Y = (x + HX) / bpp, (z + HZ) / bpp
		if r <= 1.5: d.rectangle((X - 1, Y - 1, X + 1, Y + 1), fill=c); continue
		for q, f in ((r + 1.5, 'white' if c in (RED, BLACK) else 'black'), (r, c)):
			if s == 'o': d.ellipse((X - q, Y - q, X + q, Y + q), fill=f)
			elif s == 's': d.rectangle((X - q, Y - q, X + q, Y + q), fill=f)
			else: d.polygon([(X, Y - q * 1.25), (X + q * 1.15, Y + q), (X - q * 1.15, Y + q)], fill=f)

def family(o, K, name):
	g, i = o[0], o[1]
	if name == 'settlements':
		return None if g != 'settlements' else (RED, 'o', 6, 'Fortified town') if i in K['big'] or 'town_' in i or 'fortified_' in i else (YELLOW, 'o', 3.6, 'Village')
	if name == 'aquatic':
		if g in ('boats', 'ocean_dungeons'): return RED, 't', 4, 'Ship, monument'
		if g == 'ocean_ruins': return (YELLOW, 's', 1, 'Wreck') if 'wreck' in i else (WHITE, 'o', 1, 'Sunken ruin')
	if name == 'land':
		if g in ('ruins', 'surface_dungeons', 'desert_temples', 'jungle_temples', 'entrance_dungeons', 'witch_huts'): return (BLACK, 'o', 2 if g == 'ruins' else 3, 'Ruin, dungeon')
		if g in ('pillager_settlements', 'vehicles'): return RED, 's', 3, 'Pillagers'
		if g == 'remote': return YELLOW, 't', 2.4, 'Lone house, camp'

def sheet(panels, title, sub, out, bpp):
	"""panels: (heading, world, starts, family)."""
	w0, h0, m, top = 2 * HX // bpp, 2 * HZ // bpp, 22, 150; im = Image.new('RGB', (max(len(panels) * (w0 + m) + m, 1300), top + h0 + 130), 'white'); D = ImageDraw.Draw(im); D.text((m, 12), title, font=font(27, True), fill=INK); D.text((m, 50), sub, font=font(16), fill=GRAY); K_ = set()
	for k, (head, w, L, fam, K) in enumerate(panels):
		X = m + k * (w0 + m); b, kinds = base(w, bpp); pts = []; cnt = Counter()
		for o in L:
			f = family(o, K, fam)
			if f: pts.append((o[3], o[4], f[2], f[0], f[1])); cnt[(f[3], f[0], f[1])] += 1
		dots(b, pts, bpp); im.paste(b, (X, top)); D.rectangle((X - 1, top - 1, X + w0, top + h0), outline='#9c9c9c'); D.text((X, 82), head, font=font(19, True), fill=INK); q = X; yy = 110; K_ |= kinds
		for (n, c, s), v in sorted(cnt.items(), key=lambda t: t[0]):
			t = f'{n} {v:,}'; wd = D.textlength(t, font=font(14)) + 28
			if q + wd > X + w0 + m and q > X: q = X; yy += 19
			D.ellipse((q, yy + 2, q + 12, yy + 14), fill=c, outline='#606060') if s == 'o' else D.rectangle((q, yy + 2, q + 12, yy + 14), fill=c, outline='#606060') if s == 's' else D.polygon([(q + 6, yy + 1), (q + 13, yy + 14), (q - 1, yy + 14)], fill=c, outline='#606060'); D.text((q + 17, yy), t, font=font(14), fill=INK); q += wd
	q, y = m, top + h0 + 14
	for a, c in [(v['label'], v['color']) for k, v in KINDS.items() if k in K_] + [('River, lake', WATER)]:
		wd = D.textlength(a, font=font(15)) + 38
		if q + wd > im.width - m: q = m; y += 27
		D.rectangle((q, y, q + 19, y + 18), fill=c, outline='#9c9c9c'); D.text((q + 25, y), a, font=font(15), fill=INK); q += wd
	im.quantize(255, dither=0).save(out, optimize=True); print(Path(out).relative_to(ROOT), im.size)

# ── topographic map: one color per class, contour lines, outlines without fill ──
LINES = ['#000000', '#ff0000', '#0000ff', '#ff00ff']            # outlines, in the order the names were given

def fit(a, bpp):                                 # layer or region cells to picture size
	return np.asarray(Image.fromarray(a).resize((2 * HX // bpp, 2 * HZ // bpp), Image.NEAREST if a.dtype == np.uint8 else Image.BOX if bpp >= FINE else Image.BILINEAR))

def edge(m, k):                                  # the k outermost pixels inside m
	i = m
	for _ in range(k): e = np.pad(i, 1, constant_values=True); i = i & e[:-2, 1:-1] & e[2:, 1:-1] & e[1:-1, :-2] & e[1:-1, 2:]
	return m & ~i

def topo(w, bpp, outlines, step=20, peaks=8):
	"""outlines: (mask, color). The line is colored with a white edge on its inner side, so the inside can be told."""
	a = colored(w, bpp).astype(np.float32); h = fit(blur(w['y'], 1).astype(np.float32), bpp); sea = fit(w['sea'].astype(np.uint8), bpp) > 0; lake = fit(w['lake'].astype(np.uint8), bpp) > 0
	v = np.floor((h - 63) / step); up = lambda q: (q != np.roll(q, 1, 0)) | (q != np.roll(q, 1, 1)); same = ~up(sea)
	line = up(v) & same & ~lake; index = up(np.floor(v / 5)) & same & ~lake & ~sea; a[line] *= .72; a[index] *= .45; a[up(sea)] = 25
	im = Image.fromarray(a.astype('uint8')); rivers(ImageDraw.Draw(im), w, bpp, 2 if bpp <= 24 else 1)
	a = np.array(im); k = 3 if bpp <= 24 else 2
	for m, color in outlines: q = fit(m.astype(np.uint8), bpp) > 0; a[edge(q, 2 * k - 1)] = 255; a[edge(q, k)] = rgb(color)
	im = Image.fromarray(a); d = ImageDraw.Draw(im); top = np.where(w['c_land'], w['c_y'], 0).copy(); f = font(12)
	for _ in range(peaks):                           # spot heights
		i, j = np.unravel_index(int(top.argmax()), top.shape)
		if top[i, j] < 120: break
		x, y = (j + .5) * CELL / bpp, (i + .5) * CELL / bpp; g = 2500 // CELL; top[max(i - g, 0):i + g, max(j - g, 0):j + g] = 0
		d.polygon([(x, y - 5), (x + 5, y + 4), (x - 5, y + 4)], fill='black', outline='white'); d.text((x + 7, y - 7), str(int(w['c_y'][i, j])), font=f, fill='black', stroke_width=2, stroke_fill='white')
	return im, shown(w)

def topo_sheet(panels, title, sub, out, bpp, legend):
	"""panels: (heading, line below it, world, outlines); legend: (name, line color)."""
	big = bpp <= 24; F = (26, 15, 18, 14) if big else (18, 12, 14, 12); w0, h0, m = 2 * HX // bpp, 2 * HZ // bpp, 20; wide = max(len(panels) * (w0 + m) + m, 900); lh = F[3] + 10
	def rows(d, y, draw):
		q = m
		for n, c, line in [(n, c, True) for n, c in legend] + [(v['label'], v['color'], False) for n, v in KINDS.items() if n in have] + [('River, lake', WATER, False), ('Contour every 20 blocks, dark every 100; triangle = peak height', '#404040', None)]:
			e = d.textlength(n, font=font(F[3])) + 44
			if q + e > wide - m and q > m: q = m; y += lh
			if draw:
				if line: d.rectangle((q, y, q + 20, y + 14), fill='white', outline=c, width=3)
				elif line is None: d.line((q, y + 5, q + 20, y + 5), fill='#a0a0a0'); d.line((q, y + 10, q + 20, y + 10), fill=c, width=2)
				else: d.rectangle((q, y, q + 20, y + 14), fill=c, outline='#808080')
				d.text((q + 26, y - 1), n, font=font(F[3]), fill=INK)
			q += e
		return y + lh
	P = [topo(w, bpp, o) for _, _, w, o in panels]; have = set().union(*(k for _, k in P)); D = ImageDraw.Draw(Image.new('RGB', (9, 9))); y1 = 22 + F[0] + F[1] + 8; y2 = rows(D, y1, False) + 6; top = y2 + F[2] + F[1] + 14
	im = Image.new('RGB', (wide, top + h0 + m), 'white'); D = ImageDraw.Draw(im); D.text((m, 8), title, font=font(F[0], True), fill=INK); D.text((m, 16 + F[0]), sub, font=font(F[1]), fill=GRAY); rows(D, y1, True)
	for k, ((head, note, _, _), (p, _)) in enumerate(zip(panels, P)): x = m + k * (w0 + m); D.text((x, y2), head, font=font(F[2], True), fill=INK); D.text((x, y2 + F[2] + 5), note, font=font(F[1]), fill=GRAY); im.paste(p, (x, top)); D.rectangle((x - 1, top - 1, x + w0, top + h0), outline='#808080')
	Path(out).parent.mkdir(exist_ok=True); im.quantize(255 if big else 64, dither=0).save(out, optimize=True); print(Path(out).relative_to(ROOT), im.size, f'{Path(out).stat().st_size // 1024} KB')

META_KINDS = dict(town=('Town with villages: town and 1 to 3 villages', (255, 255, 255)), fortified=('Fortified town with ruins or camps', (255, 236, 90)), siege=('Village under siege', (255, 70, 60)), fort=('Fort, its own footprint', (30, 30, 34)), castle=('Castle, its own footprint', (255, 150, 235)))
def metas(w, z_, K):
	"""Starts of the largest settlement metas (CNT-132, CNT-134), largest first: towns with villages in the biggest settled areas, fortified towns with
	ruins or camps, villages under siege (most of them remote), then castles and forts where their footprint fits, most in deep wilderness and on islands.
	A settlement takes the chunk with the most settled and founding land in its largest box; it starts between that chunk and the nearest water of the box.
	[(kind, meta, anchor, x, z of the start chunk's middle, chunks of the largest box, area number, share of the box on fit land, note, x, z of the best chunk)]"""
	R = RULES['metas']; num = z_['num']; wild = z_['wild']; land = ~w.sea; band = np.minimum(w.zone, 4); y = np.where(w.sea, 62, w.y).astype(np.float32); rise = spread(y, 2, np.maximum) - spread(y, 2, np.minimum); even = blur((rise <= 12).astype(float), 4); H, W_ = num.shape; km = (FINE / 1000) ** 2; found = z_['found']
	half = lambda n: n * 8 // FINE; kept = {}; ok_in = lambda i: kept[i] if i in kept else kept.setdefault(i, np.isin(np.array(w.short), [b.split(':')[1] for b in K['pools'].get(i, ())])[w.biome] & np.logical_and.reduce([np.isin(band, v) for k, v in R['bands'].items() if k in i] or [land])); out = []; block = np.zeros(num.shape, bool); area = {int(n): (num == n).sum() * km for n in np.unique(num[num > 0]) if z_['own'][num == n][0] == 0}
	rim = np.zeros(num.shape, bool); m = R['border_chunks'] * 16 // FINE; rim[m:-m, m:-m] = True; cell = lambda a: (((a[:, 0] + HZ) // FINE).astype(int).clip(0, H - 1), ((a[:, 1] + HX) // FINE).astype(int).clip(0, W_ - 1))
	r = np.zeros(num.shape, bool); r[cell(w.rivers)] = True; r &= w.y <= 110; r[cell(w.ponds)] = True; wet = r | w.lake | w.sea; dry = far(wet, 5) * FINE; mid = lambda v, o: int((v * FINE + FINE // 2 - o) // 16 * 16 + 8)      # rivers above y 110 run underground
	def close(p, apart, n): g = half(n) + apart // FINE; block[max(p[0] - g, 0):p[0] + g + 1, max(p[1] - g, 0):p[1] + g + 1] = True
	def settle_at(kind, meta, who, fits, share, more, n, need, apart, note=''):       # the chunk whose box holds the most of `share` (0..2 a cell), then the start; False when there is none
		h = half(n); f = fits & rim & ~block & (dry >= R['dry']); full = blur(share, h); s = np.where(rim & ~block & (spread(f, h // 2, np.maximum) > 0), full + more, -1)
		for _ in range(20):
			c = np.unravel_index(int(s.argmax()), s.shape)
			if s[c] < 0 or cover[c] < need: return False
			a = np.s_[max(c[0] - h, 0):c[0] + h + 1, max(c[1] - h, 0):c[1] + h + 1]; o = np.array([a[0].start, a[1].start]); W = np.argwhere(wet[a]) + o; F = np.argwhere(f[a]) + o; C = np.array(c, float); to = C
			if len(W) and not wet[c]: q = W[((W - C) ** 2).sum(1).argmin()]; to = C + R['to_water'] * (q - C)                  # between the middle and the nearest water
			cost = np.hypot(*(F - to).T) - (R['off_water'] * dry[F[:, 0], F[:, 1]] / FINE if wet[c] else 0) - 3 * even[F[:, 0], F[:, 1]]; cost[cover[F[:, 0], F[:, 1]] < need] += 1e3
			if len(F) and cost.min() < 500: break
			s[max(c[0] - 4, 0):c[0] + 5, max(c[1] - 4, 0):c[1] + 5] = -1
		else: return False
		p = tuple(F[cost.argmin()]); i = who if isinstance(who, str) else min((a for a in who if ok_in(a)[p]), key=lambda a: sum(o[2] == a for o in out if kind != 'siege'))
		out.append((kind, meta, i, mid(p[1], HX), mid(p[0], HZ), n, int(num[p]), round(float(cover[p]), 2), note, mid(c[1], HX), mid(c[0], HZ))); close(p, apart, n); return True
	def put(kind, meta, who, fits, score, n, need, apart, note=''):                  # a small one: the best cell of `fits` under its own footprint
		s = np.where(fits & rim & ~block, score, -1); p = np.unravel_index(int(s.argmax()), s.shape)
		if s[p] < 0 or cover[p] < need: return False
		i = who if isinstance(who, str) else min((a for a in who if ok_in(a)[p]), key=lambda a: sum(o[2] == a for o in out)); x, z = mid(p[1], HX), mid(p[0], HZ); out.append((kind, meta, i, x, z, n, int(num[p]), round(float(cover[p]), 2), note, x, z)); close(p, apart, n); return True
	towns = K['towns']; town_ok = np.logical_or.reduce([ok_in(i) for i in towns]); big = sorted(area, key=lambda a: -area[a])
	# 1. towns with villages, 2. fortified towns: area by area, the biggest first
	for kind, meta in (('town', 'town_villages'), ('fortified', 'fortified_ruins or fortified_camps')):
		q = R[kind]; h = half(q['chunks'])
		for a in big:
			if area[a] < q['least_km2'] or kind == 'fortified' and area[a] < R['town']['least_km2'] and any(o[6] == a for o in out): continue
			inside = num == a; cover = blur(inside.astype(float), h); share = inside * (1. + R['founding'] * found)
			for _ in range(int(min(q['most_per_area'], 1 + area[a] // q['km2_each']))):
				if settle_at(kind, meta, towns, inside & found & town_ok, share, .15 * even, q['chunks'], q['cover'], q['apart']): continue
				if kind == 'town' and area[a] >= 2 and not any(o[6] == a for o in out): settle_at(kind, meta, 'none', inside & found, share, .15 * even, q['chunks'], q['cover'], q['apart'], 'no town may stand on this land')      # shown, for the owner to decide (CNT-D39)
				break
	# 3. sieges: small villages, one in a settled area, the others in open country, each in another climate
	zz, xx = np.ogrid[:H, :W_]; calm = np.hypot(zz * FINE + FINE // 2 - HZ, xx * FINE + FINE // 2 - HX) >= RULES['spawn_free']['blocks']      # no pillagers near spawn (STP-132)
	q = R['siege']; small = K['small_villages']; weapon = np.logical_or.reduce([ok_in(i) for i in K['weapons']]); fit = np.logical_or.reduce([ok_in(i) for i in small]) & weapon & calm; used = {o[6] for o in out}; h = half(q['chunks'])
	cover = blur((num > 0).astype(float), h); settle_at('siege', 'village_siege_ring or village_siege_camp', small, fit & found & (z_['own'] == 0) & ~np.isin(num, list(used)), (num > 0) * (1. + R['founding'] * found), .15 * even, q['chunks'], q['cover_settled'], q['apart'])
	off = far(num > 0, q['from_settled'] // FINE + 1) * FINE >= q['from_settled']; country = land & ~wild & (num == 0) & ~w.lake & off; water = blur((r | w.lake | w.sea).astype(float), 8)
	open_ = (land & ~wild & (num == 0) & ~w.lake).astype(float); cover = blur(open_, h); n = 0
	for b in sorted(range(5), key=lambda b: -(country & fit & (band == b)).sum()):
		if n < q['remote'] and settle_at('siege', 'village_siege_ring or village_siege_camp', small, country & fit & (band == b), open_, .4 * even + .5 * np.minimum(water, .4), q['chunks'], q['cover_remote'], q['apart'], 'remote'): n += 1
	# 4. castles and forts alone: only as much ground as they cover; deep in the wilderness, on islands, a few in open country
	L, A = pieces(land); A = A * km; e = R['deep']; deep = wild & land & ~w.lake & (far(~wild, e['blocks'] // FINE + 1) * FINE >= e['blocks']) & (z_['kind'] == 0); high = np.clip((y - 62) / 120, 0, 1); ledge = land & ~w.lake & ~r
	def alone(kind, meta, who, chunks, where, count, q):
		nonlocal cover
		cover = blur((ledge & (rise <= q['rise'])).astype(float), max(half(chunks), 1)); near = far(~land | w.lake, 5) >= 2; score = {'deep': high + .3 * cover, 'island': .5 * high + .4 * cover + 1, 'remote': .4 * even + .3 * np.minimum(water, .4) + .3 * cover}[where]
		place_ = {'deep': deep, 'island': land & (A >= R['island_km2'][0]) & (A <= R['island_km2'][1]) & (z_['kind'] == 0) & off, 'remote': country}[where] & near; got = 0
		if kind == 'fort': place_ = place_ & away & ~(lived & (where == 'island'))
		for _ in range(count):
			left = [f for f in who if sum(o[2] == f for o in out) < q['same']]
			if not left or not put(kind, meta, left, place_ & np.logical_or.reduce([ok_in(i) for i in left]), score, chunks, q['cover'], q['apart'], {'deep': 'deep wilderness', 'island': 'island', 'remote': 'remote'}[where]): break
			got += 1
		return got
	q = R['castle']; C = 'eugene:red_roof_castle'; isle = land & (A >= q['island_km2'][0]) & (A <= q['island_km2'][1]) & (band == 2) & (z_['kind'] == 0); cover = blur(land.astype(float), half(4)); full = np.clip(45 * 42 / 1e6 / np.maximum(A, 1e-6), 0, 1)      # fullest island first, then its high ground (STP-69)
	for _ in range(q['small_islands']):
		if not put('castle', 'red_roof_castle', C, isle & ok_in(C), full + .6 * cover + .004 * (y - 62), 4, q['cover_island'], q['apart'], 'small island'): break
	for where in ('deep', 'island', 'remote'): alone('castle', 'red_roof_castle', [C], 4, where, q[where], q | {'same': 99})
	q = R['fort']; t_ = terrain(w.no); P = [(o[4], o[3]) for o in place(t_, K['today'], False, only=('settlements',)) + [(0, 0, 0, *o[3:5]) for o in out]]      # villages of today's grid, settlement metas, castles: forts keep away from them and off their islands (STP-129); far() is up to 9 % long
	i, j = cell(np.array(P, float)); i, j = i[land[i, j]], j[land[i, j]]; homes = np.zeros(num.shape, bool); homes[i, j] = True; o = int(q['from_villages'] * 1.09); away = calm & (far(homes, o // FINE + 2) * FINE >= o); lived = np.isin(L, np.unique(L[i, j]))
	for where in ('deep', 'island', 'remote'): alone('fort', 'pillager_stronghold_siege', ['takesapillage:bastille'], 8, where, q['bastille'][where], q); alone('fort', 'pillager_stronghold_siege', K['forts'], 4, where, q[where], q)
	return out

def region_ground(w, z_, o, wild, kept=True):    # the land: gray over the wilderness under the height lines, settled areas pale, founding areas in full color
	import world_map as M
	f = w.f; cell = FINE; layer = lambda n: M.layer(w, n, o)[0] if kept else M.paint(w, o['style'], [], [])[0] if n == 'base' else M.sky(w, o['style']) if n == 'sky' else getattr(M, n)(w); c = np.asarray(layer('base'), np.float32)[..., :3]
	for n in [v for n in M.OVER if n != 'settled' for v in (('settled', n) if n == 'lakes' else (n,))]:      # water over the settled color
		if n == 'settled':                           # pale: settled, full: founding, both in the color of the type
			line = lambda a: np.abs(a - .5) / np.maximum(np.hypot(*np.gradient(a)), 1e-5)
			for kind, color in enumerate(TYPES.values(), 1):
				if not (area := z_['kind'] == kind)[max(int(f.z0 + HZ) // cell - 3, 0):int(f.box[3] + HZ) // cell + 4, max(int(f.x0 + HX) // cell - 3, 0):int(f.box[2] + HX) // cell + 4].any(): continue
				a = f.fit(blur(area.astype(float), 1), cell); b = f.fit(blur((area & z_['found']).astype(float), 1), cell); color = np.array(color, np.float32); d = line(a); near = (a > .03) & (a < .97)
				k = (np.clip((a - .5) * 4 + .5, 0, 1) * .78)[..., None]; c = c * (1 - k) + (color * .34 + 255 * .66) * k; k = (np.clip((b - .5) * 4 + .5, 0, 1) * .8)[..., None]; c = c * (1 - k) + color * k
				k = (np.clip(.7 * w.unit + .5 - line(b), 0, 1) * ((b > .03) & (b < .97)) * .8)[..., None]; c = c * (1 - k) + color * .45 * k
				for wide, dye in ((2.4, np.array((24, 24, 28), np.float32)), (1.2, color)): k = (np.clip(wide * w.unit + .5 - d, 0, 1) * near)[..., None]; c = c * (1 - k) + dye * k
			continue
		if n not in o['show'] or n == 'sky' and not w.sky[max(int(f.z0 + HZ) // cell, 0):int(f.box[3] + HZ) // cell + 1, max(int(f.x0 + HX) // cell, 0):int(f.box[2] + HX) // cell + 1].any(): continue
		a = np.asarray(layer(n), np.float32)
		if n == 'relief':
			c = c * (1 + (a[..., None] / 128 - 1) * o['relief']); m = np.clip((f.fit(blur(wild.astype(float), 1), FINE) - .5) * 4 + .5, 0, 1) * np.maximum(w.land(), f.fit((np.load(M.layers(w.no, o['trial']))['sky'] > 0).astype(float), FINE) > .5); m = m[..., None] * RULES['regions']['gray']; c = c * (1 - m) + np.array(GRAY_OVER, np.float32) * (.75 + .25 * a[..., None] / 128) * m
		else: k = a[..., 3:] / 255; c = c * (1 - k) + a[..., :3] * k
	return c

def tops_of(w, z_, S, kinds):                    # number: the settlement or fort seen from above, streets built on this ground (tools/structure_paths.py), and what it has
	import random, structure_paths as P, structure_render as R; out = {}; T = list(TYPES)
	for k, (kind, _, i, x, z, n, *_) in enumerate(S, 1):
		if kind not in kinds or i == 'none': continue
		t = z_['kind'][(z + HZ) // FINE, (x + HX) // FINE]; style = T[t - 1] if t else 'temperate'; tint = {'dry': 'savanna', 'desert': 'desert', 'red_desert': 'desert', 'terracotta': 'badlands', 'wet': 'jungle', 'cold': 'snowy', 'frozen': 'snowy', 'swamp': 'swamp'}.get(style, 'forest')
		if kind in ('castle', 'fort'):
			b, _ = R.build(i, k); e = [[f(p[a] for p in b) for f in (min, max)] for a in (0, 2)]; b = {(q[0] - sum(e[0]) // 2, q[1], q[2] - sum(e[1]) // 2): v for q, v in b.items()}; out[k] = P.top(b, 48, tint), 48, {}; continue
		g = P.Ground(w, z_, x, z)
		try: b, c = P.build(i, g, RULES['paths'], kind, style, w.no * 100 + k)
		except TypeError: continue               # a pool the files do not have
		out[k] = P.top(b, g.reach, tint), g.reach, c
	return out

def built(im, f, w, S, tops):
	im = im.convert('RGBA')
	for k, (a, r, _) in tops.items():
		x, z = S[k - 1][3:5]; (x0, y0), (x1, y1) = f.at([(z - r, x - r), (z + r, x + r)])
		if x1 < 0 or y1 < 0 or x0 > f.w or y0 > f.h: continue
		n = max(1, round(x1 - x0)); a = a.convert('RGBa').resize((n, n), Image.BOX if n < a.width else Image.NEAREST).convert('RGBA'); p = Image.new('RGBA', im.size); p.paste(a, (round(x0), round(y0))); im = Image.alpha_composite(im, p)
	return im.convert('RGB')

def marked(c, f, w, S, tops):                    # boxes, starts and numbers
	import world_map as M
	im = Image.fromarray(np.clip(c, 0, 255).astype(np.uint8)); im = built(im, f, w, S, tops); q = 3; im = im.resize((im.width * q, im.height * q), Image.LANCZOS); D = ImageDraw.Draw(im); u = w.unit * q; pt = lambda x, z: f.at([(z, x)], q)[0]; face = M.font(round(15 * u), True)
	for no_, (kind, _, i, x, z, n, *_, x1, z1) in enumerate(S, 1):
		dye = META_KINDS[kind][1]; edge = (20, 20, 24) if sum(dye) > 200 else (255, 255, 255)
		for k, wd in ((n, 1.6),) + (((15, .8),) if kind == 'town' else ()):
			b = [*pt(x - k * 8, z - k * 8), *pt(x + k * 8, z + k * 8)]
			for grow, color in ((wd + 1.3, edge), (wd, dye)): e = grow * u / 2 + u * .4; D.rectangle([b[0] - e, b[1] - e, b[2] + e, b[3] + e], outline=color, width=max(1, round(grow * u))) if grow == wd else D.rectangle([b[0] - e - .2 * u, b[1] - e - .2 * u, b[2] + e + .2 * u, b[3] + e + .2 * u], outline=color, width=max(1, round(grow * u + .8 * u)))
		if f.bpp < 8 and (x1, z1) != (x, z):         # from the chunk with the most settled land to the start
			a, b = pt(x1, z1); e = 3 * u; D.line((a, b, *pt(x, z)), fill=edge, width=round(2.2 * u)); D.line((a, b, *pt(x, z)), fill=dye, width=round(.9 * u)); D.ellipse((a - e, b - e, a + e, b + e), outline=edge, width=round(1.6 * u))
		a, b = pt(x, z); D.ellipse([a - 3.2 * u, b - 3.2 * u, a + 3.2 * u, b + 3.2 * u], fill=dye, outline=edge, width=round(u)); a, b = pt(x + n * 8, z - n * 8); D.text((a + 5 * u, b - 7 * u), str(no_) + ('?' if i == 'none' else ''), font=face, fill=(255, 255, 255), stroke_width=round(2 * u), stroke_fill=(20, 20, 24))
	return np.asarray(im.resize((im.width // q, im.height // q), Image.LANCZOS))

def region_panel(q):                             # one seed on the base map of tools/world_map.py
	import world_map as M
	no, o, K = q; f = M.Frame(o['box'], o['bpp']); w = M.World(no, f, None, o['trial']); wild, town, cell = M.regions(no, o['trial']); z_ = dict(np.load(M.CACHE / f"regions_{no}{'t' * o['trial']}.npz"))
	c = region_ground(w, z_, o, wild); S = metas(w, z_, K); near = lambda q: f.x0 - 150 < q[3] < f.box[2] + 150 and f.z0 - 150 < q[4] < f.box[3] + 150; c = marked(c, f, w, S, tops_of(w, z_, [q if near(q) else (*q[:2], 'none', *q[3:]) for q in S], META_KINDS))
	l = ~w.sea; z = np.bincount(w.zone[l], minlength=5) / l.sum() * 100; q = (cell / 1000) ** 2; land = l.sum() * (FINE / 1000) ** 2; L, A = pieces(town); P = A.ravel()[np.unique(L, return_index=True)[1]][1:] * q
	return (no, w.seed, c, {}, l.mean() * 100, z, None), (land, wild.sum() * (FINE / 1000) ** 2 / land * 100, town.sum() * q / land * 100, sorted(P[P > .1].round(1)), S)

def metas_of(q):
	import world_map as M
	no, K = q; w = M.World(no, M.Frame((-HX, -HZ, HX, HZ), 40)); M.regions(no, False); z_ = dict(np.load(M.CACHE / f'regions_{no}.npz')); return no, metas(w, z_, K)
def closeup(q):                                  # one town with its streets on its ground
	import world_map as M
	no, k, s, o = q; x, z = s[3:5]; w = M.World(no, M.Frame((x - 152, z - 152, x + 152, z + 152), .5)); z_ = dict(np.load(M.CACHE / f'regions_{no}.npz')); S = [(*s[:3], 1e9, 1e9, *s[5:9], 1e9, 1e9)] * (k - 1) + [s]; T = tops_of(w, z_, [(*v[:2], 'none', *v[3:]) for v in S[:-1]] + [s], ('town', 'fortified'))
	return Image.fromarray(marked(region_ground(w, z_, o, z_['wild'], False), w.f, w, S, T)), k, s, T[k][2]

def street_sheets(nos):
	import world_map as M
	o = dict(style='simple', show=set(M.USUAL) - {'border', 'mountains'} | {'contours', 'wilderness'}, relief=.8, trial=False); K = meta_pools()
	with Pool(6) as Q: A = Q.map(metas_of, [(n, K) for n in nos], chunksize=1); J = [(n, k, s, o) for n, S in A for k, s in enumerate(S, 1) if s[0] in ('town', 'fortified') and s[2] != 'none']; B = Q.map(closeup, J, chunksize=1); R = [(n, [b for q, b in zip(J, B) if q[0] == n]) for n, _ in A]
	for no, L in R:
		n = 4; w, h = L[0][0].size; g = 26; W = g + n * (w + g); rows = -(-len(L) // n); im = Image.new('RGB', (W, 118 + rows * (h + 86)), (252, 252, 250)); d = ImageDraw.Draw(im); F = M.font
		d.text((g, 16), f'Seed {no}: streets and houses of the towns', font=F(36, True), fill=M.INK); d.text((g, 68), 'One block is two pixels, north at the top. Box: 15 x 15 chunks. Ring: chunk with the most settled land, line to the start. Brown over water: bridge. Color of the land as on the region map.', font=F(20), fill=M.INK2)
		for i, (p, k, s, c) in enumerate(L):
			x, y = g + i % n * (w + g), 118 + i // n * (h + 86); im.paste(p, (x, y)); d.rectangle((x - 1, y - 1, x + w, y + h), outline=M.INK); d.text((x, y + h + 6), f"{k}  {s[2].split(':')[1].replace('_', ' ').capitalize()}{' with villages' * (s[0] == 'town')}, {s[3]}, {s[4]}", font=F(19, True), fill=M.INK)
			d.text((x, y + h + 36), f"{c['streets']} blocks of street, {c['bridges']} of them bridge, {c['houses']} houses", font=F(20), fill=M.INK2)
		f = SEED / f'structure_streets_{no}.png'; im.point(lambda v: v & 252 if v < 252 else v).save(f, compress_level=6); print(f.relative_to(ROOT), im.size, f'{f.stat().st_size / 1e6:.1f} MB'); [print(no, k, s[0], s[2], c) for _, k, s, c in L]

GRAY_OVER = (158, 158, 160)
def meta_pools():                                # anchors of the largest settlements
	P = pack(); size = {r['structure']: int(r['reach']) for r in csv.DictReader(open(SEED / 'structure_footprints.csv'))}; T = P['tags']; V = [i for i in T['meta/villages'] if 'mushroom' not in i and 'swamp' not in i]; today = P | {'pools': dict(P['pools'])}
	sav = {n for v in P['pools'].values() for n in v if GROUPS_.get(n.split(':')[1], ('',))[0] == 'Savanna'}; q = RULES['savanna']; P['pools'].update({i: {*P['pools'].get(i, ())} | sav for i in q['in']} | {i: {*P['pools'].get(i, ())} - sav - {*v} for i, v in q['out'].items()})      # CNT-137, CNT-138, until the pack has them
	return dict(today=today, pools=P['pools'], towns=sorted(i for i in T['meta/fortified_towns'] if 'castle' not in i), small_villages=sorted((i for i in V if size.get(i, 80) <= RULES['metas']['siege']['reach']), key=lambda i: size.get(i, 80)), weapons=sorted(T['meta/siege_weapons']), forts=sorted(i for i in T['meta/pillager_strongholds'] if 'bastille' not in i and 'mushroom' not in i))

def region_sheet(nos, trial, box=(-HX, -HZ, HX, HZ), bpp=14):
	sys.path.insert(0, str(ROOT / 'tools')); import world_map as M
	M.CACHE.mkdir(exist_ok=True); o = dict(style='simple', show=set(M.USUAL) | {'contours', 'peaks', 'wilderness'}, void=[], keep=[], rebuild=[], hatch=[], step=None, relief=.8, split=None, trial=trial, bpp=bpp, box=box)
	K = meta_pools()
	with Pool(min(3, len(nos))) as Q: R = Q.map(region_panel, [(n, o, K) for n in nos], chunksize=1)
	legend = M.legend; M.legend = lambda o, found: [('Wilderness, outlined with a white edge inside', GRAY_OVER, 0) if v[0].startswith('Wilderness') else v for v in legend(o, found)] + [('Settled: ' + k.replace('_', ' '), v, 0) for k, v in TYPES.items()] + [('Pale: settled area, full color: founding area', (70, 70, 74), 0)] + [(f"{a}, largest box {RULES['metas'][k].get('chunks', 0)} x {RULES['metas'][k].get('chunks', 0)} chunks".replace(', largest box 0 x 0 chunks', ''), c, 1) for k, (a, c) in META_KINDS.items()]
	im = M.sheet([p for p, _ in R], o, 'Wilderness, settled and founding areas, largest settlements' if box == (-HX, -HZ, HX, HZ) else 'Settled areas, largest settlements', box); part = box != (-HX, -HZ, HX, HZ); f = SEED / (f'structure_metas_{nos[0]}.png' if part else f'structure_regions_{nos[0]}_{nos[-1]}.png'); im.point(lambda v: v & 252 if v < 252 else v).save(f, compress_level=6); print(f.relative_to(ROOT), im.size, f'{f.stat().st_size / 1e6:.1f} MB')
	if part: return
	rows = [(n, k, *r[:5], f'{r[5]} x {r[5]}', *r[6:]) for n, (*_, S) in zip(nos, [s for _, s in R]) for k, r in enumerate(S, 1)]
	with open(SEED / 'structure_meta_points.csv', 'w', newline='') as g: o_ = csv.writer(g, lineterminator='\n'); o_.writerow('seed number kind meta anchor x z box_chunks settled_area share_of_box_fit note best_x best_z'.split()); o_.writerows(rows)
	for r in rows: print(*r, sep=' | ')
	for n, (land, a, b, P, _) in zip(nos, [s for _, s in R]): print(f'seed {n}: land {land:.0f} km2, wilderness {a:.0f} %, settled {b:.0f} % in {len(P)} areas of {P[0]} to {P[-1]} km2')

def area_of(name, w, S):                         # the cells a name stands for
	got = np.zeros(w['biome'].shape, bool)
	for part in name.split('+'):
		p = part.strip(); q = p.lower(); hit = {i for i in S if i == p or i.split(':')[1] == p}; f = {n for n, g in GROUPS_.items() if q in (g[0].lower(), '/'.join(g).lower())}; k = [i for i, (n, v) in enumerate(KINDS.items()) if q in (n, v['label'].lower())]
		if not hit and k: got |= np.isin(paint(w), k); continue
		b = {b.split(':')[1] for i in hit for b in S[i]} if hit else f or {n for n in w['short'] if n == p.split(':')[-1]}
		if not b: sys.exit(f'{p}: no structure, group, map kind, family or biome of that name')
		got |= np.array([n in b for n in w['short']])[w['biome']]
	return got

def outline(nos, names):
	W = [terrain(n) for n in nos]
	plain = lambda n: n.lstrip('!'); known = {n for w in W for n in w['short']} | {n for k, v in KINDS.items() for n in (k, v['label'].lower())} | {k.lower() for g in GROUPS_.values() for k in (g[0], '/'.join(g))}; S = {}
	if any(p.strip().lower() not in known for n in names for p in plain(n).split('+')):   # only a structure or group needs the pack's files
		K = pack(); S = {i: set(v) for i, v in K['pools'].items()}
		for s in K['sets'].values():                  # a meta structure only replaces its anchors, so it stands where they can
			for i in s['skip']: S[i] = S[i] & set().union(*(S[a] for a, l in s['conv'].items() if a not in s['skip'] and any(m[0] == i for m in l)))
		for g, s in K['sets'].items(): S['group:' + g] = set().union(*(S.get(i, ()) for i, _ in s['mem']))
	out = []
	for w in W:
		L, note = [], []
		for n, c in zip(names, LINES):
			m = area_of(plain(n), w, S); ground = ~w['sea']
			if n[0] == '!': m = ground & ~m
			L.append((blur(m.astype(float), 1) > .5, c)); note.append(f'{m.sum() * (FINE / 1000) ** 2:.0f} km²')
		out.append((f"Seed {w['no']}", ', '.join(note), w, L))
	label_ = [('Land outside ' + plain(n) if n[0] == '!' else n, c) for n, c in zip(names, LINES)]
	topo_sheet(out, 'Outlines: ' + ', '.join(a for a, _ in label_), 'White edge = inner side of the line. By biome only: ground checks are not in it, patches under about 60 blocks are smoothed away.', SEED / 'on_request' / ('outline_' + '_'.join(''.join(k if k.isalnum() else '-' for k in n) for n in names)[:60] + '_' + '_'.join(map(str, nos)) + '.png'), 40, label_)

def footprint(i):                                # size in blocks of a jigsaw structure, put together 16 times on flat ground
	import random, structure_render as S
	j = S.data('worldgen/structure', i)
	if not j or 'start_pool' not in j: return None
	L = []
	try:
		for s in range(16): b = np.array([q[2] for q in S.assemble(i, random.Random(s))]); c = (b[0, [0, 2]] + b[0, [3, 5]]) / 2; L.append((*sorted((b[:, 3].max() - b[:, 0].min(), b[:, 5].max() - b[:, 2].min()), reverse=True), max(abs(b[:, [0, 2]] - c).max(), abs(b[:, [3, 5]] - c).max()), len(b)))
	except TypeError: return None                # vanilla's villages and outpost: their pools are code in 1.19.2, not files
	a = np.array(L); return i, j.get('max_distance_from_center'), *np.median(a[:, :2], 0).astype(int), *a[:, :2].max(0).astype(int), int(a[:, 2].max()), int(np.median(a[:, 3]))
def footprints():
	sys.path.insert(0, str(ROOT / 'tools')); K = pack(); T = K['tags']; ids = {i for g in ('settlements', 'pillager_settlements') for i, _ in K['sets'][g]['mem'] if 'meta/' not in i} | {i for k in ('siege_weapons', 'friendly_camps', 'peaceful_towers') for i in T.get('meta/' + k, ())}; f = SEED / 'structure_footprints.csv'
	with Pool(8) as Q: R = Q.map(footprint, sorted(ids), chunksize=1)
	with open(f, 'w', newline='') as g: o = csv.writer(g, lineterminator='\n'); o.writerow('structure max_distance median_x median_z largest_x largest_z reach pieces'.split()); o.writerows(r for r in R if r)
	print(f'{f.name}: {sum(r is not None for r in R)} measured; not measured: ' + ', '.join(i for i, r in zip(sorted(ids), R) if not r))

def _both(q): w, K = q; return place(w, K, False), place(w, K, True)
def load(nos):
	with Pool(min(4, len(nos))) as Q: W = Q.map(world, nos)
	K = pack(); M = [w for w in W if w['no'] in RULES['measured_on']] or W[:3]; key = hashlib.sha256(repr((json.dumps(RULES), K['chance'], [(n, sorted(s['p'].items(), key=str), s['mem'], sorted(s['conv'].items()), sorted(s['freq'].items())) for n, s in K['sets'].items()], sorted((i, sorted(v)) for i, v in K['pools'].items()))).encode() + b''.join(w['biome'].tobytes() + w['sea'].tobytes() for w in M) + Path(__file__).read_bytes()).hexdigest()[:16]
	kept = Path(tempfile.gettempdir()) / f'structure_map_{key}.json'        # the slow part, made again when a rule, a layer or a pack file changes
	if kept.exists(): K.update(json.loads(kept.read_text())); return W, K
	K['flat'] = flatten(M, K); settle_thin(M, K, K['today']); kept.write_text(json.dumps({k: K[k] for k in ('flat', 'thin', 'today')})); return W, K

def main():
	cmd, args = sys.argv[1], sys.argv[2:]; t = time.time(); nos = [int(a) for a in args[:args.index('--at') if '--at' in args else None] if a.isdigit()] if cmd != 'salts' else [int(args[0])]
	if cmd == 'outline':
		names = [a for a in args if not a.isdigit()]
		if not nos or not 1 <= len(names) <= len(LINES): sys.exit(f'outline <seeds> <1 to {len(LINES)} names>')
		outline(nos, names); print('%.1f s' % (time.time() - t)); return
	if cmd == 'streets': sys.path.insert(0, str(ROOT / 'tools')); street_sheets(nos); print('%.1f s' % (time.time() - t)); return
	if cmd == 'footprints': footprints(); print('%.1f s' % (time.time() - t)); return
	if cmd == 'regions': at_ = args.index('--at') if '--at' in args else None; nos = nos if at_ is None else nos[:1]; X, Z, N = (int(v) for v in (args[at_ + 1], args[at_ + 2], args[args.index('--size') + 1])) if at_ is not None else (0, 0, 0); region_sheet(nos, '--trial' in args, *(() if at_ is None else ((X - N // 2, Z - N // 2, X + N // 2, Z + N // 2), N / 1400))); print('%.1f s' % (time.time() - t)); return
	W, K = load(nos)
	if cmd == 'salts':
		tries = int(args[1]) if len(args) > 1 else 40; w = W[0]; RULES['every_kind'] = False
		for g in ('settlements', 'remote', 'pillager_settlements'):
			on = {i for i, _ in K['sets'][g]['mem'] if any(b in w['names'] and (w['biome'] == w['names'].index(b)).any() for b in K['pools'].get(i, ()))}; out = []
			for k in range(tries): o = place(w, K, True, {g: K['sets'][g]['p']['salt'] + 7919 * k} if k else None, only=('settlements', g)); got = {v for q in o if q[0] == g for v in (q[1], q[2])}; out.append(len(on - got))
			print(f"{g}: {len(on)} kinds possible; missing with today's grid {out[0]}, middle of {tries} grids {int(np.median(out))}, best {min(out)}, worst {max(out)}")
		return
	with Pool(min(4, len(W))) as Q: R = Q.map(_both, [(w, K) for w in W])
	if cmd == 'compare':
		for f in [a for a in args if not a.isdigit()] or ['aquatic', 'land']:
			sheet([(f"Seed {w['no']}, {h}", w, l, f, K) for w, r in zip(W, R) for h, l in zip(('today', 'trial rules'), r)], {'settlements': 'Settlements', 'aquatic': 'At sea', 'land': 'On land, without settlements'}[f] + ": today's settings and the trial rules", '16,000 x 40,000 blocks each, north at the top. Overlaps, ground checks and real sizes are not in it.', SEED / f'structure_compare_{f}.png', 32)
	for w, (a, b) in zip(W, R):
		q = CELL ** 2 / 1e6; land = w['c_land'].sum(); print(f"seed {w['no']}: land {land * q:.0f} km2, wilderness {w['wild'].sum() / land * 100:.0f} %, settled {(w['town'] > 0).sum() / land * 100:.0f} % in {len(w['centers'])} regions of {min(c[2] for c in w['centers'])} to {max(c[2] for c in w['centers'])} km2; pins {sum(o[6] for o in b)}: " + ', '.join(o[1].split(':')[1] for o in b if o[6]))
	if cmd == 'stats':
		for n in K['sets']: print(f'{n:22s} today {np.mean([sum(o[0] == n for o in a) for a, _ in R]):8.0f}   trial {np.mean([sum(o[0] == n for o in b) for _, b in R]):8.0f}')
	print('%.1f s' % (time.time() - t))

if __name__ == '__main__': main()
