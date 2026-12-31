#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""
Maps of the clustered worlds from their saved layers, without the game (feature_writeup/plan_continents.md, 2.28).

  python3 tools/world_map.py 34 35 36 --style simple            16 soft colors, one per kind of biome
  python3 tools/world_map.py 35 --style full --show +wilderness +contours +peaks
  python3 tools/world_map.py 35 --keep jungle swamp             all other land and the sea gray, without relief
  python3 tools/world_map.py 35 --void Forest Plains/high taiga  only these gray
  python3 tools/world_map.py 35 --at 3000 9000 --size 4000      one section, larger
  python3 tools/world_map.py 35 --at 3000 9000 --size 4000 --step 4      its ground worked out anew, one point per 4 blocks

Without a seed: those pinned for grid previews (34, 35, 36, 39, 45) that have layers in seed_preview/layers. --trial takes the layers of the structure maps instead.

Overlays: relief contours peaks coast mountains rivers lakes ponds climate sky wilderness settled border. Climate lines are
for biome work and drawn only when asked for (+climate). --show takes
names (exactly these), or +name and -name (added to and taken from the usual ones); "none" shows no overlay.
Names for --void and --keep: a kind (map_kinds.csv; in the simple look: what has that color), a family, family/subgroup or biome (biome_groups.csv), "sea", "land".
--hatch NAME=PATTERN[,color][,gap][,width] draws lines over an area; NAME as for --void, or "wilderness", "settled", "founding", "sea".
Patterns: / \\ - | hatching, x + cross hatching, . dots, // \\\\ xx ++ twice as close: --hatch wilderness=x 'swamp=/,#ffffff'
With --void or --keep, ranges, water, climate and height lines are drawn only on the land that keeps its color.
Every overlay is a transparent picture of its own in tools/.world_map/ and is drawn again only when something it depends
on changed; --rebuild rivers (or "all") forces it, --split DIR writes them out one by one.
--step needs the noise programs of seed_preview/continents_src: their folder in tools/.world_map/source.txt. Heights only;
biomes, rivers and climate stay those of the saved layers, with smooth borders. Changes nothing in the pack.
"""
import argparse, csv, hashlib, json, os, subprocess, sys, tempfile, time
from multiprocessing import Pool
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
SEED = ROOT / 'feature_writeup/seed_preview'
CACHE = ROOT / 'tools/.world_map'
PINNED = (34, 35, 36, 39, 45)                    # seeds for grid previews (CNT-125); drawn as soon as they have saved layers
HX, HZ, CELL = 8000, 20000, 20                   # half the border, blocks per cell of the saved layers
rgb = lambda c: tuple(int(c[i:i + 2], 16) for i in (1, 3, 5))
table = lambda n, k: {r[k]: r for r in csv.DictReader(open(SEED / n, encoding='utf-8'))}
KINDS, COLORS, GROUPS = table('map_kinds.csv', 'kind'), table('map_colors.csv', 'biome'), table('biome_groups.csv', 'biome')
SEAS = ('frozen_ocean', 'cold_ocean', 'ocean', 'lukewarm_ocean', 'warm_ocean')      # by climate band
VOID, VOID_SEA, INK, INK2, CASE = (156, 156, 156), (184, 184, 184), (30, 30, 34), (96, 96, 102), (32, 36, 52)
MOUNTAIN, RIVER, POND, LAKE, WILD, TOWN = (176, 62, 52), (92, 172, 232), (168, 226, 250), (74, 142, 216), (20, 20, 22), (200, 40, 44)
BAND = ((62, 84, 214), (0, 140, 156), (240, 200, 60), (240, 124, 24)); BANDS = ('Frozen', 'Cold', 'Temperate', 'Warm', 'Hot')
OVER = ('relief', 'contours', 'coast', 'lakes', 'rivers', 'ponds', 'sky', 'mountains', 'climate', 'settled', 'wilderness', 'peaks', 'border')      # drawn in this order
USUAL = ('relief', 'coast', 'lakes', 'rivers', 'ponds', 'sky', 'mountains', 'border')      # climate lines only on request (CNT-123)
INSIDE = ('lakes', 'rivers', 'ponds', 'mountains', 'climate', 'contours', 'peaks')      # with --void or --keep only where the land has kept its color
font = lambda k, b=False: ImageFont.truetype('DejaVuSans-Bold.ttf' if b else 'DejaVuSans.ttf', k)

# ── arrays ───────────────────────────────────────────────────────────────────

def blur(a, k=1):
	a = a.astype(np.float32)
	for _ in range(k):
		for ax in (0, 1): p = np.pad(a, [(1, 1) if v == ax else (0, 0) for v in range(a.ndim)], 'edge'); t = lambda i, j: p[i:j or None] if ax == 0 else p[:, i:j or None]; a = (t(0, -2) + 2 * t(1, -1) + t(2, 0)) / 4
	return a

def grow(a, ok, steps=12):                       # cells that are not ok take the value of the nearest one that is
	a, ok = a.copy(), ok.copy()
	for _ in range(steps):
		if ok.all(): break
		for ax, s in ((0, 1), (0, -1), (1, 1), (1, -1)):
			q, v = np.roll(ok, s, ax), np.roll(a, s, ax); e = (0 if s > 0 else -1); q[(e, slice(None)) if ax == 0 else (slice(None), e)] = False; t = ~ok & q; a[t] = v[t]; ok = ok | t
	return a

STROKES = {'/': (45,), '\\': (-45,), '-': (0,), '|': (90,), 'x': (45, -45), '+': (0, 90), '//': (45,), '\\\\': (-45,), 'xx': (45, -45), '++': (0, 90), '.': ()}      # doubled = twice as close

def hatch(w, spec, o):                           # lines over an area: NAME=PATTERN[,color][,gap in pixels][,line width]
	name, _, q = spec.partition('='); q = (q or '/').split(','); f = w.f; u = w.unit; color = next((rgb(v) for v in q[1:] if v[:1] == '#'), (24, 24, 28)); n = [float(v) for v in q[1:] if v[:1] != '#']; gap = (n[0] if n else 11 * u) / (2 if len(q[0]) > 1 else 1); wd = n[1] if len(n) > 1 else 1.3 * u
	if name == 'founding': regions(w.no, w.trial); m = f.fit(blur(np.load(CACHE / f'regions_{w.no}{"t" * w.trial}.npz')['found'], 1))
	elif name in ('wilderness', 'settled'): a = regions(w.no, w.trial); m = f.fit(blur(a[name == 'settled'], 1), a[2] if name == 'settled' else CELL)
	elif name == 'sea': m = 1 - w.land()
	else: m = f.fit(blur(voided(w, o['style'], [name], [])[0] & ~w.sea, 1)) * (w.land() > .5)
	m = np.clip((m - .5) * max(2., 40 / f.bpp) + .5, 0, 1); z, x = np.mgrid[:f.h, :f.w].astype(np.float32); s = np.zeros((f.h, f.w), np.float32)
	for d in STROKES[q[0]]: t = np.deg2rad(d); k = (x * np.sin(t) + z * np.cos(t)) % gap; s = np.maximum(s, np.clip(wd / 2 + .5 - np.minimum(k, gap - k), 0, 1))
	if q[0] == '.': k = (z // gap) % 2 * gap / 2; s = np.clip(wd * 1.3 + .5 - np.hypot((x + k) % gap - gap / 2, z % gap - gap / 2), 0, 1)
	return m * s, color

class Frame:                                     # the part of the world a picture shows
	def __init__(f, box, bpp): f.x0, f.z0, x1, z1 = box; f.bpp = bpp; f.w, f.h = max(1, round((x1 - f.x0) / bpp)), max(1, round((z1 - f.z0) / bpp)); f.box = box; f.section = box != (-HX, -HZ, HX, HZ)
	def fit(f, a, step=CELL, x0=-HX, z0=-HZ, how=Image.BICUBIC):      # a layer of the world as pixels of the picture
		def one(a):
			m = 4; j0, i0 = int(np.floor((f.x0 - x0) / step)) - m, int(np.floor((f.z0 - z0) / step)) - m; j1, i1 = int(np.ceil((f.box[2] - x0) / step)) + m, int(np.ceil((f.box[3] - z0) / step)) + m
			c = np.pad(a[max(i0, 0):i1, max(j0, 0):j1], ((max(-i0, 0), max(i1 - a.shape[0], 0)), (max(-j0, 0), max(j1 - a.shape[1], 0))), 'edge'); x, z = (f.x0 - x0) / step - j0, (f.z0 - z0) / step - i0
			return np.asarray(Image.fromarray(c.astype(np.float32)).resize((f.w, f.h), how, box=(x, z, x + f.w * f.bpp / step, z + f.h * f.bpp / step)))
		return one(a) if a.ndim == 2 else np.stack([one(a[..., k]) for k in range(a.shape[2])], -1)
	def at(f, zx, q=1): return [((x - f.x0) / f.bpp * q, (z - f.z0) / f.bpp * q) for z, x in zx]

def line_of(a, level, width):                    # soft line where a smooth field crosses a level: how much of each pixel it covers
	gy, gx = np.gradient(a); return np.clip(width / 2 + .5 - np.abs(a - level) / np.maximum(np.hypot(gy, gx), 1e-5), 0, 1)

def ink(parts, f):                               # (cover 0..1, color) from bottom to top -> transparent picture
	A = np.zeros((f.h, f.w), np.float32); C = np.zeros((f.h, f.w, 3), np.float32)
	for a, c in parts: C = C * (1 - a[..., None]) + np.array(c, np.float32) * a[..., None]; A = A + a - A * a
	return Image.fromarray(np.dstack([np.clip(C / np.maximum(A, 1e-3)[..., None], 0, 255), A * 255]).astype(np.uint8))

def drawn(f, fn, q=2):                           # cover of something drawn with PIL, larger and scaled down for soft edges
	im = Image.new('L', (f.w * q, f.h * q)); fn(ImageDraw.Draw(im), q); return np.asarray(im.resize((f.w, f.h), Image.BOX), np.float32) / 255

# ── the world ────────────────────────────────────────────────────────────────

def layers(no, trial=False):                     # the pinned seeds; --trial and other seeds: those the structure maps work on
	p = SEED / f'layers/seed_{no}.npz'; q = SEED / f'structures_src/layers/seed_{no}.npz'; p = p if p.exists() and not trial else q
	if not p.exists(): sys.exit(f'no saved layers for seed {no}')
	return p

class World:
	def __init__(w, no, f, step=None, trial=False):
		w.no, w.f, w.trial = no, f, trial; z = np.load(layers(no, trial)); w.seed = int(z['seed'][0]); w.short = [str(v).split(':')[1] for v in z['names']]
		w.biome, w.y, w.sea, w.lake, w.sky, w.zone = z['biome'], z['height'].astype(np.float32), z['sea'], z['lake'], z['sky'], np.minimum(z['zone'], 4); w.rivers, w.ridges, w.ponds = z['rivers'], z['ridges'], z['ponds']
		w.fine = detail(no, w.seed, f, step, trial) if step else None
		w.unit = max(1., min(f.w, f.h) / 1150)                   # lines get wider on large pictures
	def height(w):                               # as pixels
		if w.fine: y, s, x0, z0 = w.fine; return w.f.fit(y, s, x0, z0)
		return w.f.fit(w.y)
	def land(w):                                 # cover of the land, 0..1
		if 'land_' not in w.__dict__:
			if w.fine: s = w.f.fit(blur(w.sea, 1)) > .02; w.land_ = np.where(s, np.clip((w.height() - 61.5) * 2, 0, 1), 1).astype(np.float32)
			else: w.land_ = np.clip((.5 - w.f.fit(blur(w.sea, 1))) * max(2., 40 / w.f.bpp) + .5, 0, 1)
		return w.land_
	def lines(w, a): return [a[a[:, 2] == i][:, :2] for i in np.unique(a[:, 2])]

def matches(names, w):                           # biomes a --void or --keep name stands for, and whether it takes the sea
	B = np.zeros(len(w.short), bool); sea = False; known = set(w.short); fams = {q for g in GROUPS.values() for q in (g['family'], g['family'] + '/' + g['subgroup'])}
	for n in names:
		if n == 'sea': sea = True; continue
		if n == 'land': B[:] = True; continue
		if n not in KINDS and n not in fams and n not in known: sys.exit(f'no kind, family or biome is called "{n}"; kinds: {", ".join(KINDS)}; families: {", ".join(sorted(fams))}')
		B |= np.array([n in (b, kind_of(b), GROUPS.get(b, {}).get('family'), GROUPS.get(b, {}).get('family', '') + '/' + GROUPS.get(b, {}).get('subgroup', '')) for b in w.short])
	return B, sea

kind_of = lambda b: COLORS.get(b, {}).get('kind') or ''

def painted(w):                                  # number in KINDS of every cell of the simple look
	if 'kinds_' not in w.__dict__:
		K = list(KINDS); a = np.array([K.index(kind_of(n)) if kind_of(n) in KINDS else 255 for n in w.short], np.uint8)[w.biome]; low = np.isin(a, [K.index(k) for k in ('forest', 'plains', 'cold')])
		for k, z in (('cold', 1), ('frozen', 0)): a[low & (w.zone == z)] = K.index(k)
		a = grow(a, ~w.sea & (a < 255), 40); a[a == 255] = K.index('plains'); w.kinds_ = a
	return w.kinds_

def voided(w, style, void, keep):                # cells turned gray, whether the sea is, whether the skylands are
	names = keep or void; b, sea = matches(names, w); m = b[w.biome]; K = list(KINDS); bands = [n for n in names if n in ('cold', 'frozen')]
	if style == 'simple':                        # a kind means what is painted in its color
		b2, _ = matches([n for n in names if n not in KINDS], w); m = b2[w.biome] | np.isin(painted(w), [K.index(n) for n in names if n in KINDS])
	elif bands: low = np.isin(np.array([kind_of(n) for n in w.short])[w.biome], ('forest', 'plains', 'cold')); m = m | low & np.isin(w.zone, [('frozen', 'cold').index(n) for n in bands])      # these two also mean the low land of their band
	air = any(n in ('special', 'land', 'Rare island', 'Rare island/all') or n.startswith('skylands') for n in names); return (~m, not sea, not air) if keep else (m, sea, air)

def paint(w, style, void, keep):
	"""Land and sea in flat colors, and which pixels were voided."""
	f = w.f; land = ~w.sea; ocean = np.array([n.endswith('ocean') or n.endswith('river') for n in w.short]); back = np.array([kind_of(n) == 'land behind' for n in w.short]); gone, sea_gone, _ = voided(w, style, void, keep)
	if style == 'simple':
		c = np.array([rgb(v['color']) for v in KINDS.values()], np.float32); a = painted(w)
		s0 = np.array([rgb(KINDS[k]['color']) for k in ('cold_ocean', 'cold_ocean', 'lukewarm_ocean', 'lukewarm_ocean', 'warm_ocean')], np.float32); s1 = s0 * (.80, .82, .86)
	else:
		c, a = np.unique(np.array([rgb(COLORS[n]['color']) for n in w.short], np.float32), axis=0, return_inverse=True); a = grow(a.reshape(-1)[w.biome].astype(np.uint8), land & ~ocean[w.biome], 12)
		s0 = np.array([rgb(COLORS[n]['color']) for n in SEAS], np.float32); s1 = np.array([rgb(COLORS['deep_' + n if n != 'warm_ocean' else 'deep_lukewarm_ocean']['color']) for n in SEAS], np.float32) * .74
	g = grow(gone, land & ~ocean[w.biome] & (~back[w.biome] if style == 'simple' else True), 40 if style == 'simple' else 12); c = np.vstack([c, VOID]).astype(np.float32); a = np.where(g, len(c) - 1, a)
	if f.bpp >= CELL * .55: L = np.clip(f.fit(c[a]), 0, 255); G = np.clip(f.fit(g), 0, 1)
	else:                                        # larger than the cells: smooth borders between the colors
		best = np.full((f.h, f.w), -9, np.float32); ix = np.zeros((f.h, f.w), np.int32); i, j = [np.clip(np.array(v) // CELL, 0, None).astype(int) for v in ((f.z0 + HZ, f.box[3] + HZ + CELL * 2), (f.x0 + HX, f.box[2] + HX + CELL * 2))]
		for k in np.unique(a[i[0]:i[1] + 1, j[0]:j[1] + 1]): m = f.fit(blur(a == k, 2)); t = m > best; ix[t] = k; best = np.maximum(best, m)
		L = c[ix]; G = (ix == len(c) - 1).astype(np.float32)
	t = np.clip((f.fit(blur(grow(np.where(w.sea, w.y, 60), w.sea, 6), 1)) * -1 + 58) / 45, 0, 1)[..., None]; q = blur(s0[w.zone], 3), blur(s1[w.zone], 3); W = f.fit(q[0]) * (1 - t) + f.fit(q[1]) * t
	if sea_gone: W = np.full_like(W, VOID_SEA)
	l = w.land()[..., None]; return np.clip(L * l + W * (1 - l), 0, 255).astype(np.uint8), (G * l[..., 0] * 255).astype(np.uint8)

def relief(w):                                   # light from the northwest: 128 = unchanged
	y = w.height() if w.fine else w.f.fit(blur(w.y, 0)); y = np.where(w.land() > .5, y, 62); gy, gx = np.gradient(y, w.f.bpp); s = np.clip(1 - (gx + gy) * .6, .64, 1.24) * (.94 + np.clip((y - 63) / 550, 0, .22)); return Image.fromarray(np.clip(np.where(w.land() > .5, s, 1) * 128, 0, 255).astype(np.uint8))

heights = lambda bpp: (25, 100) if bpp > 8 else (20, 100) if bpp > 5 else (10, 50) if bpp > 2.5 else (5, 25)      # blocks between the thin and the dark lines

def contours(w):
	n, big = heights(w.f.bpp); y = blur(w.height(), 2); gy, gx = np.gradient(y); g = np.hypot(gy, gx); parts = []
	for s, a, wd in ((n, .30, .8), (big, .62, 1.3)):
		q = y / s; d = np.abs(q - np.round(q)) * s / np.maximum(g, 1e-4); t = np.clip(wd * w.unit / 2 + .5 - d, 0, 1) * a * np.clip(2 - 3 * g / s, 0, 1) * (w.land() > .5) * (y > 63); parts.append((t.astype(np.float32), (52, 40, 30)))
	return ink(parts, w.f)

def peaks(w):
	f = w.f; y = np.where(w.land() > .5, w.height(), 0); span = 2300 if not f.section else min(f.w, f.h) * f.bpp / 5; r = int(span / f.bpp); y = y.copy(); im = Image.new('RGBA', (f.w, f.h)); d = ImageDraw.Draw(im); T = font(round(13 * w.unit)); u = w.unit; least = np.quantile(y[y > 62], .9) if (y > 62).any() else 999
	for _ in range(12):
		i, j = np.unravel_index(int(y.argmax()), y.shape); h = y[i, j]
		if h < max(90, least): break
		y[max(i - r, 0):i + r, max(j - r, 0):j + r] = 0; t = f'{h:.0f}'; tw = d.textlength(t, font=T); s = 1 if j + tw + 14 * u < f.w else -1; x = j + 7 * u if s > 0 else j - 7 * u - tw
		d.polygon((j - 5 * u, i + 4 * u, j + 5 * u, i + 4 * u, j, i - 5 * u), fill=INK, outline=(255, 255, 255)); d.text((x, i - 8 * u), t, font=T, fill=INK, stroke_width=round(2 * u), stroke_fill=(255, 255, 255))
	return im

def coast(w): return ink([(line_of(blur(w.land(), 1), .5, 1.0 * w.unit) * .75, (44, 52, 70))], w.f)

def mountains(w):
	L = w.lines(w.ridges); u = w.unit; go = lambda wd: drawn(w.f, lambda d, q: [d.line(w.f.at(v, q), fill=255, width=round(wd * u * q), joint='curve') for v in L if len(v) > 1]); return ink([(go(4.4) * .75, CASE), (go(2.6), MOUNTAIN)], w.f)

def rivers(w):
	f = w.f; u = w.unit; i = lambda v: (np.clip(((v[:, 0] + HZ) / CELL).astype(int), 0, w.y.shape[0] - 1), np.clip(((v[:, 1] + HX) / CELL).astype(int), 0, w.y.shape[1] - 1)); R = []
	for v in w.lines(w.rivers):
		if len(v) < 2: continue
		h = np.where(w.lake[i(v)], 0, w.y[i(v)]); h = np.convolve(np.pad(h, 12, 'edge'), np.ones(25) / 25, 'valid') if len(v) > 25 else h; R.append((v, h > 110, np.interp(np.linspace(0, 1, len(v)), (0, .12, 1), (46, 34, 24))))      # above y 110 a river runs underground: dashed
	def go(more):
		def fn(d, q):
			for v, under, wd in R:
				p = f.at(v, q)
				for k, (a, b) in enumerate(zip(p[:-1], p[1:])):
					if under[k] and k % 16 > 8: continue
					t = (max(wd[k] / f.bpp, 1.5 * u) + more) * q; d.line((*a, *b), fill=255, width=round(t))
					if t > 4: d.ellipse((b[0] - t / 2, b[1] - t / 2, b[0] + t / 2, b[1] + t / 2), fill=255)
		return drawn(f, fn)
	return ink([(go(1.5 * u) * .6, CASE), (go(0), RIVER)], f)

def lakes(w): a = w.f.fit(blur(w.lake, 1)); k = max(2., 40 / w.f.bpp); m = np.clip((a - .5) * k + .5, 0, 1); return ink([(np.maximum(line_of(a, .5, 2.6 * w.unit) * (a > .02) * .6, 0), CASE), (m, LAKE)], w.f)

def ponds(w):
	def go(more): return drawn(w.f, lambda d, q: [d.ellipse((x - r * 1.15, z - r * .85, x + r * 1.15, z + r * .85), fill=255) for x, z in w.f.at(w.ponds, q) for r in [(max(26 / w.f.bpp, 2.6 * w.unit) + more) * q]])
	return ink([(go(1. * w.unit) * .8, CASE), (go(0), POND)], w.f)

def climate(w):
	P = []
	for k in range(4): a = w.f.fit(blur(w.zone > k, 3)); P += [(line_of(a, .5, 4 * w.unit) * (abs(a - .5) < .45) * .7, CASE), (line_of(a, .5, 2 * w.unit) * (abs(a - .5) < .45), BAND[k])]
	return ink(P, w.f)

def sky(w, style='simple'):                      # floating islands above that cell
	P = []
	for k in np.unique(w.sky[w.sky > 0]): a = w.f.fit(blur(w.sky == k, 1)); P += [(np.clip((a - .5) * max(2., 40 / w.f.bpp) + .5, 0, 1), rgb(KINDS['special']['color'] if style == 'simple' else COLORS[w.short[k]]['color'])), (line_of(a, .5, 1.2 * w.unit) * (a > .05) * .8, CASE)]
	return ink(P, w.f)

def regions(no, trial):                                 # wilderness and settled regions of tools/structure_map.py, kept until their rules change
	src = [layers(no, trial), SEED / 'biome_groups.csv']; code = (ROOT / 'tools/structure_map.py').read_text(); key = stamp(src, code[code.index('def blur('):code.index('def place(')], json.dumps(json.loads((SEED / 'structure_map_rules.json').read_text())['regions'])); f = CACHE / f'regions_{no}{"t" * trial}.npz'
	if f.exists():
		z = np.load(f)
		if str(z['key']) == key: return z['wild'], z['town'], int(z['cell'])
	sys.path.insert(0, str(ROOT / 'tools')); import structure_map as M
	with tempfile.TemporaryDirectory() as d: (Path(d) / 'structures_src').mkdir(); (Path(d) / 'structures_src/layers').symlink_to(layers(no, trial).parent); M.SEED = Path(d); W = M.world(no)
	np.savez_compressed(f, key=key, wild=W['fine_wild'], town=W['fine_town'] > 0, own=W['fine_own'], num=W['fine_town'], found=W['found'], kind=np.array([0] + [list(M.TYPES).index(W['type'][n]) + 1 if n in W['type'] else 0 for n in range(1, W['fine_town'].max() + 1)], np.uint8)[W['fine_town']], cell=CELL); return W['fine_wild'], W['fine_town'] > 0, CELL

def outline(w, m, cell, color):                  # line around an area, white on its inner side
	a = w.f.fit(blur(m, 1), cell); near = (a > .03) & (a < .97); u = w.unit; gy, gx = np.gradient(a); d = (a - .5) / np.maximum(np.hypot(gy, gx), 1e-5); return ink([(np.clip(1.6 * u + .5 - abs(d - 2.2 * u), 0, 1) * near * .9, (255, 255, 255)), (np.clip(1.15 * u + .5 - abs(d), 0, 1) * near, color)], w.f)
def wilderness(w): a, _, c = regions(w.no, w.trial); return outline(w, a, CELL, WILD)
def settled(w): _, a, c = regions(w.no, w.trial); return outline(w, a, c, TOWN)
def border(w):                                   # cross at 0, 0 (the edge of the panel is the border)
	f = w.f; (x, y), = f.at([(0, 0)]); im = Image.new('RGBA', (f.w, f.h)); d = ImageDraw.Draw(im); k = 9 * w.unit
	for wd, c in ((5, (255, 255, 255)), (2, (200, 40, 44))): d.line((x - k, y, x + k, y), fill=c, width=round(wd * w.unit)); d.line((x, y - k, x, y + k), fill=c, width=round(wd * w.unit))
	return im

# ── finer ground ─────────────────────────────────────────────────────────────

def detail(no, seed, f, step, trial):
	"""Height of a section, one point per `step` blocks: the pack's noises again, joined to the saved heights."""
	x0, z0, x1, z1 = [int(np.floor(v / 100) * 100) if k < 2 else int(np.ceil(v / 100) * 100) for k, v in enumerate(f.box)]; g = CACHE / f'ground_{no}{"t" * trial}_{x0}_{z0}_{x1}_{z1}_{step}.npz'
	if not g.exists():
		src = CACHE / 'source.txt'; p = Path(src.read_text().strip()) if src.exists() else None
		if not p or not (p / 'detail.py').exists(): sys.exit('--step needs the programs of seed_preview/continents_src set up once; write their folder into tools/.world_map/source.txt, or leave --step out')
		subprocess.run([sys.executable, str(p / 'detail.py'), str(seed), *map(str, (x0, z0, x1, z1, step)), str(layers(no, trial)), str(g)], check=True, cwd=ROOT)
	z = np.load(g); return z['height'], step, x0, z0

# ── pictures ─────────────────────────────────────────────────────────────────

stamp = lambda files, *more: hashlib.sha1(json.dumps([[str(f.name), f.stat().st_mtime_ns] for f in files] + [str(m) for m in more]).encode()).hexdigest()[:16]

def code_of(*names):                             # source text of these functions, so a change in one redraws only its own overlay
	import inspect; return [hashlib.sha1(inspect.getsource(globals()[n]).encode()).hexdigest()[:10] for n in names]

def layer(w, name, o):
	"""One overlay, from the cache when nothing it depends on has changed. -> picture, seconds (0 = kept)"""
	f = w.f; tag = f'{w.no}{"t" * w.trial}_{f.w}x{f.h}' + (f'_{f.x0:.0f}_{f.z0:.0f}_{f.bpp:g}' if f.section else ''); files = [layers(w.no, w.trial)]; more = [f.box, f.bpp, o['step']]
	fn = 'paint' if name == 'base' else name; more += code_of(fn, 'World', 'Frame', 'ink', 'drawn', 'line_of', 'blur')
	if name == 'base': files += [SEED / n for n in ('map_kinds.csv', 'map_colors.csv', 'biome_groups.csv')]; more += [o['style'], sorted(o['void']), sorted(o['keep']), *code_of('voided', 'matches', 'grow', 'painted')]; tag += '_' + o['style']
	if name == 'sky': files += [SEED / 'map_kinds.csv', SEED / 'map_colors.csv']; more.append(o['style']); tag += '_' + o['style']
	if name in ('wilderness', 'settled'): files += [SEED / 'structure_map_rules.json', ROOT / 'tools/structure_map.py', SEED / 'biome_groups.csv']; more += code_of('outline', 'regions')
	key = stamp(files, *more); p = CACHE / f'{tag}_{name}.png'; t = time.time()
	if p.exists() and name not in o['rebuild'] and 'all' not in o['rebuild']:
		im = Image.open(p)
		if im.info.get('key') == key: return im, 0
	from PIL.PngImagePlugin import PngInfo; i = PngInfo(); i.add_text('key', key)
	if name == 'base': c, g = paint(w, o['style'], o['void'], o['keep']); im = Image.fromarray(np.dstack([c, 255 - g]))      # alpha = what was not voided
	else: im = globals()[name](w, o['style']) if name == 'sky' else globals()[name](w)
	q = p.with_suffix(f'.{os.getpid()}.tmp'); im.save(q, 'PNG', pnginfo=i, compress_level=1); q.replace(p); return im, time.time() - t

def panel(q):
	no, box, o = q; f = Frame(box, o['bpp']); w = World(no, f, o['step'], o['trial']); took = {}; b, took['base'] = layer(w, 'base', o); b = np.asarray(b); c = b[..., :3].astype(np.float32); left = b[..., 3:].astype(np.float32) / 255; dry = 1 if not voided(w, o['style'], o['void'], o['keep'])[1] else w.land()[..., None]
	marks = ink([hatch(w, h, o) for h in o['hatch']], f) if o['hatch'] else None
	for n in OVER:
		if n == 'coast' and marks: a = np.asarray(marks, np.float32); k = a[..., 3:] / 255 * .85; c = c * (1 - k) + a[..., :3] * k
		if n not in o['show'] or n == 'sky' and (o['void'] or o['keep']) and voided(w, o['style'], o['void'], o['keep'])[2]: continue
		im, took[n] = layer(w, n, o); a = np.asarray(im, np.float32)
		if n == 'relief': c = c * (1 + (a[..., None] / 128 - 1) * o['relief'] * left)
		else: k = a[..., 3:] / 255 * (left * dry if n in INSIDE and (o['void'] or o['keep']) else 1); c = c * (1 - k) + a[..., :3] * k
		if o['split']: im.save(Path(o['split']) / f'seed_{no}_{n}.png')
	l = ~w.sea; z = np.bincount(w.zone[l], minlength=5) / l.sum() * 100; hit = w.f.fit(w.biome, how=Image.NEAREST).astype(int)[w.land() > .5] if f.section else None
	if hit is not None and o['style'] == 'simple':          # kinds in view, the seas by their band
		v = f.fit(np.where(w.sea, np.array([2, 2, 1, 1, 0])[w.zone], painted(w)), how=Image.NEAREST).astype(int); return no, w.seed, np.clip(c, 0, 255).astype(np.uint8), took, l.mean() * 100, z, {list(KINDS)[k]: 1 for k in np.unique(v)}
	return no, w.seed, np.clip(c, 0, 255).astype(np.uint8), took, l.mean() * 100, z, None if hit is None else {w.short[k]: n / hit.size * 100 for k, n in enumerate(np.bincount(hit)) if n > hit.size * .004}

NAMED = (('Grass', 'plains'), ('Forest', 'forest'), ('Autumn forest', 'forested_highlands'), ('Shield', 'shield'), ('Jungle', 'jungle'), ('Savanna', 'savanna'), ('Swamp', 'swamp'), ('Sand', 'desert'), ('Red sand', 'red_oasis'), ('Terracotta', 'badlands'), ('Rock', 'rocky_mountains'), ('Snowy', 'snowy_plains'), ('Frozen', 'ice_spikes'), ('Blossom', 'sakura_grove'), ('Lavender, amethyst', 'amethyst_rainforest'), ('Basalt', 'basalt_cliffs'))
def legend(o, found):
	L = []; gone = set(o['void']) | set(o['keep']); some = bool(gone)
	if o['style'] == 'simple': L += [(v['label'], rgb(v['color']), 0) for k, v in KINDS.items() if (not found or k in found) and (k in o['keep'] if o['keep'] else k not in o['void']) and not (k.endswith('ocean') and ('sea' in o['void'] or o['keep'] and 'sea' not in o['keep']))]
	elif found:
		by = {}
		for n, _ in sorted(found.items(), key=lambda v: -v[1]):
			if n in COLORS and not n.endswith('ocean'): by.setdefault(COLORS[n]['color'], []).append(n.replace('_', ' '))
		L += [(', '.join(v[:3]) + (f' +{len(v) - 3}' if len(v) > 3 else ''), rgb(c), 0) for c, v in list(by.items())[:22]]
	else: L += [(t, rgb(COLORS[n]['color']), 0) for t, n in (('Sea', 'ocean'), ('Warm sea', 'warm_ocean'), ('Frozen sea', 'frozen_ocean')) + NAMED]
	if some: L.append(('Left out', VOID, 0))
	for h in o['hatch']: name, _, q = h.partition('='); L.append((name.replace('_', ' ').replace('/', ', ').capitalize(), h, 4))
	s = o['show']; n, big = heights(o['bpp'])
	return L + [v for k, v in (('mountains', ('Mountain range', MOUNTAIN, 1)), ('rivers', ('River, dashed underground', RIVER, 1)), ('lakes', ('Lake', LAKE, 0)), ('ponds', ('Pond at the end of a river', POND, 0)), ('wilderness', ('Wilderness, white edge inside', WILD, 1)), ('settled', ('Settled region', TOWN, 1)), ('contours', (f'Height every {n} blocks, dark every {big}', (92, 74, 58), 2)), ('peaks', ('Peak height', INK, 3))) if k in s] + ([(f'{BANDS[k]} | {BANDS[k + 1]}', c, 1) for k, c in enumerate(BAND)] if 'climate' in s else [])

def sheet(P, o, title, box):
	pw, ph = P[0][2].shape[1::-1]; u = max(.8, min(pw, ph) / 1150); g = round(58 * u); gap = round(26 * u); W = 2 * g + len(P) * pw + (len(P) - 1) * gap; T = lambda k, b=False: font(max(9, round(k * u)), b); m = ImageDraw.Draw(Image.new('RGB', (1, 1))); rows = [[]]; x = g
	for t, c, k in legend(o, P[0][6]):
		tw = m.textlength(t, font=T(19)) + 62 * u
		if x + tw > W - g and rows[-1]: rows.append([]); x = g
		rows[-1].append((x, t, c, k)); x += tw
	y0 = round(104 * u); top = round(y0 + len(rows) * 32 * u + 66 * u); out = Image.new('RGB', (W, top + ph + round(44 * u)), (252, 252, 250)); d = ImageDraw.Draw(out); d.text((g, 16 * u), title, font=T(36, True), fill=INK)
	x0, z0, x1, z1 = box; d.text((g, 64 * u), ('North at the top. ' if box != (-HX, -HZ, HX, HZ) else f'Border {2 * HX:,} x {2 * HZ:,} blocks, north at the top. ') + f'One pixel is {o["bpp"]:.3g} blocks' + (f', heights worked out every {o["step"]} blocks.' if o['step'] else '.'), font=T(19), fill=INK2)
	for r, row in enumerate(rows):
		for x, t, c, k in row:
			y = y0 + r * 32 * u
			if k == 0: d.rounded_rectangle((x, y, x + 30 * u, y + 21 * u), 4 * u, fill=c, outline=(130, 130, 134))
			elif k == 4:
				q = (c.partition('=')[2] or '/').split(','); co = next((rgb(v) for v in q[1:] if v[:1] == '#'), (24, 24, 28)); W_, H_ = round(34 * u), round(23 * u); zz, xx = np.mgrid[:H_, :W_].astype(np.float32); g_ = 9 * u / (1.6 if len(q[0]) > 1 else 1); s = np.zeros((H_, W_), np.float32)
				for a in STROKES[q[0]]: e = np.deg2rad(a); v = (xx * np.sin(e) + zz * np.cos(e)) % g_; s = np.maximum(s, np.clip(.6 * u + .5 - np.minimum(v, g_ - v), 0, 1))
				if q[0] == '.': s = np.clip(1.6 * u + .5 - np.hypot(xx % g_ - g_ / 2, zz % g_ - g_ / 2), 0, 1)
				out.paste(Image.fromarray(((1 - s[..., None]) * 236 + s[..., None] * np.array(co)).astype(np.uint8)), (round(x), round(y))); d.rectangle((x, y, x + W_ - 1, y + H_ - 1), outline=(130, 130, 134))
			elif k == 3: d.polygon((x + 7 * u, y + 18 * u, x + 23 * u, y + 18 * u, x + 15 * u, y + 3 * u), fill=c)
			else: d.line((x, y + 11 * u, x + 30 * u, y + 11 * u), fill=CASE if k == 1 else c, width=round((7 if k == 1 else 2) * u)); d.line((x + u, y + 11 * u, x + 29 * u, y + 11 * u), fill=c, width=round((4 if k == 1 else 2) * u))
			d.text((x + 38 * u, y - u), t, font=T(19), fill=INK)
	for i, (no, seed, a, took, land, z, found) in enumerate(P):
		x = g + i * (pw + gap); d.text((x, top - 58 * u), f'Seed {no}', font=T(27, True), fill=INK); q = f'{land:.0f} % land: ' + ', '.join(f'{n.lower()} {v:.0f}' for n, v in zip(BANDS, z)) if not found else f'x {x0:,.0f} to {x1:,.0f}, z {z0:,.0f} to {z1:,.0f}'; d.text((x, top - 25 * u), q, font=T(17), fill=INK2)
		out.paste(Image.fromarray(a), (x, top)); d.rectangle((x - 2, top - 2, x + pw + 1, top + ph + 1), outline=INK, width=2); st = next(s for s in (100, 200, 500, 1000, 2000, 5000, 10000) if (z1 - z0) / s <= 9); sx = next(s for s in (100, 200, 500, 1000, 2000, 4000, 8000) if (x1 - x0) / s <= 5)
		for v in range(int(np.ceil(x0 / sx)) * sx, int(x1) + 1, sx): p = x + (v - x0) / o['bpp']; t = f'{v:,}'; d.line((p, top + ph, p, top + ph + 6 * u), fill=INK2); d.text((min(max(p - d.textlength(t, font=T(16)) / 2, x), x + pw - d.textlength(t, font=T(16))), top + ph + 9 * u), t, font=T(16), fill=INK2)
		if i == 0:
			for v in range(int(np.ceil(z0 / st)) * st, int(z1) + 1, st): p = top + (v - z0) / o['bpp']; t = f'{v:,}'; l = Image.new('RGB', (int(d.textlength(t, font=T(16))) + 2, round(22 * u)), (252, 252, 250)); ImageDraw.Draw(l).text((0, 0), t, font=T(16), fill=INK2); l = l.rotate(90, expand=True); d.line((x - 7 * u, p, x, p), fill=INK2); out.paste(l, (round(x - 32 * u), round(min(max(p - l.height / 2, top), top + ph - l.height))))
	return out

def main():
	a = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter); A = a.add_argument
	A('seeds', nargs='*', type=int, help='none: the pinned seeds that have saved layers'); A('--style', choices=('simple', 'full'), default='simple'); A('--show', nargs='+', default=[]); A('--void', nargs='+', default=[]); A('--keep', nargs='+', default=[]); A('--rebuild', nargs='+', default=[]); A('--hatch', nargs='+', default=[], metavar='NAME=PATTERN', help='lines over an area, see above')
	A('--at', nargs=2, type=int, metavar=('X', 'Z')); A('--size', nargs='+', type=int, default=[4000], help='blocks: one number, or width and height'); A('--step', type=int); A('--bpp', type=float, help='blocks per pixel'); A('--relief', type=float, default=.8, help='strength of light and shade, 0 to 1'); A('--trial', action='store_true', help='the layers of the structure maps, trials included'); A('--title'); A('--out'); A('--split')
	argv = [('\0' + v if v[:1] == '-' and v[1:] in OVER else v) for v in sys.argv[1:]]; q = a.parse_args(argv); q.seeds = q.seeds or [n for n in PINNED if (SEED / f'layers/seed_{n}.npz').exists()]; t = time.time(); CACHE.mkdir(exist_ok=True); (CACHE / '.gitignore').write_text('*\n'); show = [v.lstrip('\0') for v in q.show]
	bad = [v for v in [s.lstrip('+-') for s in show] + q.rebuild if v not in OVER + ('none', 'all', 'base')]
	if bad: sys.exit(f'no overlay is called {", ".join(bad)}; there are: {", ".join(OVER)}')
	for v in q.hatch:
		if (v.partition('=')[2] or '/').split(',')[0] not in STROKES: sys.exit(f'--hatch {v}: the patterns are ' + '  '.join(STROKES))
	if q.void and q.keep: sys.exit('use --void or --keep, not both')
	if q.step and not q.at: sys.exit('--step is for a section: add --at X Z')
	S = set(USUAL) if not show or any(v[0] in '+-' for v in show) else set()
	for v in show: S = S - {v[1:]} if v[0] == '-' else S | {v.lstrip('+')}
	w, h = (q.size * 2)[:2]; box = (-HX, -HZ, HX, HZ) if not q.at else tuple(float(v) for v in (max(q.at[0] - w / 2, -HX), max(q.at[1] - h / 2, -HZ), min(q.at[0] + w / 2, HX), min(q.at[1] + h / 2, HZ)))
	o = dict(style=q.style, show=S, void=q.void, keep=q.keep, rebuild=q.rebuild, hatch=q.hatch, step=q.step, relief=q.relief, split=q.split, trial=q.trial, bpp=q.bpp or (14 if not q.at else max(1, round(w / 1400, 2))))
	if q.split: Path(q.split).mkdir(parents=True, exist_ok=True)
	J = [(n, box, o) for n in q.seeds]
	if len(J) > 1 and not q.step:
		with Pool(min(3, len(J))) as p: P = p.map(panel, J, chunksize=1)
	else: P = [panel(j) for j in J]
	im = sheet(P, o, q.title or ('Biomes, simple' if q.style == 'simple' else 'Biomes, full colors'), box); f = Path(q.out) if q.out else CACHE / 'map.png'; im.point(lambda v: v & 252 if v < 252 else v).save(f, compress_level=6)
	print(f, im.size, f'{f.stat().st_size / 1e6:.1f} MB, {time.time() - t:.1f} s; drawn anew:', ', '.join(sorted({f'{n} {s:.1f}' for p in P[:1] for n, s in p[3].items() if s})) or 'nothing')
if __name__ == '__main__': main()
