#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""
Topographic map of one section of a clustered world, for the river work (feature_writeup/plan_rivers.md).

  python3 tools/topo_map.py 34 --at -2000 -3400                      the evaluation area (4,000 x 4,000), bare ground
  python3 tools/topo_map.py 34 --at -2000 -3400 --water noise routes     rivers today and planned, with the ranges, side by side
  python3 tools/topo_map.py 34 --at -2200 -3000 --size 1000 --step 4 --look height cover lines        a small part in several looks

  python3 tools/topo_map.py 34 --at -2000 -3400 --water trial --rolls 1 2 3 --per 16      trial rivers of Creative Streams, valleys cut into the ground

--water: none (lakes only) | noise (where the ridge noise puts rivers: today's pack, its ground with the beds, and the line of
plain Minecraft's noise) | routes (the design of plan_continents.md section 7). Ranges are drawn with both.
Rivers, lakes, ponds and ranges are the overlays of tools/world_map.py, unchanged. The look is in seed_preview/topo_style.json;
--set contour=5 shade=.3 tries values. The ground needs the noise programs, as world_map.py --step does. Changes nothing in the pack.
"""
import argparse, hashlib, json, math, subprocess, sys
from multiprocessing import Pool
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw
sys.path.insert(0, str(Path(__file__).resolve().parent)); import world_map as W
STYLE = W.SEED / 'topo_style.json'
VANILLA = (150, 60, 170)
DENSE = 1.
UNBENT = 'dfeccb435'                             # the last commit with unbent layers of seeds 34 to 36
HIGH_LAKE, TUNNEL, OPEN, FLOW, ABOVE, FALL, CLIMB = (30, 84, 180), (126, 40, 140), (214, 60, 130), (20, 70, 170), (0, 140, 130), (240, 120, 20), (250, 180, 0)
POOL, STREAM, SPRING, LEVEL = (46, 158, 84), (14, 116, 52), (150, 196, 30), (52, 112, 205)

def look(name, extra):
	S = json.loads(STYLE.read_text()); o = S[name]; o = {**look(o['from'], ()), **o} if 'from' in o else dict(o)
	for v in extra: k, _, x = v.partition('='); o[k] = type(o[k])(json.loads(x)) if isinstance(o.get(k), (int, float)) and not isinstance(o.get(k), bool) else json.loads(x) if x in ('true', 'false') else x
	return o

def noise(w, box, step):                         # ridge noise of the section and what it cuts out of the ground
	x0, z0, x1, z1 = [int(v) for v in box]; p = W.CACHE / f'noise_{w.no}_{x0}_{z0}_{x1}_{z1}_{step}.npz'
	if not p.exists(): P = (W.CACHE / 'source.txt').read_text().strip(); subprocess.run([sys.executable, str(W.SEED / 'continents_src/noise_rivers.py'), P, str(w.seed), *map(str, (x0, z0, x1, z1, step)), str(p)], check=True, cwd=W.ROOT)
	z = np.load(p); return {k: w.f.fit(z[k], step, x0, z0) for k in z.files}

def trace(a, level=0.):                          # the line where a field crosses a level, as lists of (row, column)
	h, w = a.shape; s = a > level; at = {}
	def cut(i, j, k, l): u, v = a[i, j] - level, a[k, l] - level; t = u / (u - v); return i + (k - i) * t, j + (l - j) * t
	for i, j in np.argwhere((s[:-1, :-1] != s[1:, :-1]) | (s[:-1, :-1] != s[:-1, 1:]) | (s[:-1, :-1] != s[1:, 1:])):
		E = [e for e in ((i, j, i, j + 1), (i, j + 1, i + 1, j + 1), (i + 1, j, i + 1, j + 1), (i, j, i + 1, j)) if s[e[0], e[1]] != s[e[2], e[3]]]
		for e, g in (E[:2], E[2:]) if len(E) == 4 else (E,): at.setdefault(e, []).append(g); at.setdefault(g, []).append(e)
	L = []; done = set()
	for start in sorted(at, key=lambda e: len(at[e])):
		if start in done: continue
		p = [start]; done.add(start)
		while True:
			n = next((g for g in at[p[-1]] if g not in done), None)
			if n is None: break
			done.add(n); p.append(n)
		L.append(np.array([cut(*e) for e in p]))
	return [l for l in L if len(l) > 12]

def stroke(f, L, width, dash=None):              # cover of polylines in pixels; dash: (on, off) in pixels
	def fn(d, q):
		for l in L:
			r = np.r_[0, np.cumsum(np.hypot(*np.diff(l, axis=0).T))]
			for k in range(len(l) - 1):
				if dash and r[k] % sum(dash) > dash[0]: continue
				d.line((l[k][1] * q, l[k][0] * q, l[k + 1][1] * q, l[k + 1][0] * q), fill=255, width=max(1, round(width * q)))
	return W.drawn(f, fn)

def falling(f, u, flow, thin=5.5):                        # rivers that go down: inside, outline, and arrowheads pointing the way the water goes, one per DROP blocks of fall
	half = lambda e: max(e['half'] / f.bpp, thin * u); L = [(np.array([(b, a) for a, b in f.at(e['points'])]), e['water'], half(e)) for e in flow]; every = drop(f.bpp)
	def body(less):
		def fn(d, q):
			for l, _, r in L:
				r = (r - less) * q; P = [(x * q, z * q) for z, x in l]; d.line(P, fill=255, width=max(1, round(2 * r)), joint='curve'); [d.ellipse((x - r, z - r, x + r, z + r), fill=255) for x, z in P[1:-1]]
		return W.drawn(f, fn)
	def marks(d, q):
		for l, v, r in L:
			s = np.r_[0, np.cumsum(np.hypot(*np.diff(l, axis=0).T))]; fall = v[0] - v; last = -99.
			for n in np.arange(every / 2, fall[-1], every):
				k = float(np.interp(n, fall + np.arange(len(fall)) * 1e-7, s))
				if k - last < (3.2 if thin > 5 else 2.6) * u: continue      # closer than can be drawn
				last = k; a, b, c = [np.array([np.interp(t, s, l[:, m]) for m in (1, 0)]) for t in (k - thin * .55 * u, k + thin * .55 * u, k)]; g = (b - a) / max(np.hypot(*(b - a)), 1e-6); o = np.array([-g[1], g[0]]); w = (r - .6 * u); tip = c + g * w * .55; d.line([tuple((c - g * w * .45 + o * w) * q), tuple(tip * q), tuple((c - g * w * .45 - o * w) * q)], fill=255, width=max(1, round(1.5 * u * q)))
	whole = body(0); return whole, np.clip(whole - body(1.5 * u), 0, 1), W.drawn(f, marks)
def drop(bpp): return 1 if bpp < 3 else 2

def stairs(f, u, flow):                          # elevated rivers: the whole body, and their drops as parts that falling() can draw; a drop is drawn at least 12 pixels long
	half = lambda e: max(e['half'] / f.bpp, 4.5 * u); parts = []; L = []
	for e in flow:
		l = np.array(f.at(e['points'])); v = e['water']; L.append((l, half(e))); m = np.diff(v) != 0; k = np.flatnonzero(np.diff(np.r_[0, m.astype(int), 0])); s = np.r_[0, np.cumsum(np.hypot(*np.diff(l, axis=0).T))]
		for a, b in zip(k[::2], k[1::2]):
			c, r = (s[a] + s[b]) / 2, max((s[b] - s[a]) / 2, 6 * u); c = min(max(c, r), max(s[-1] - r, r)); t = np.linspace(max(c - r, 0), min(c + r, s[-1]), 9); p = np.stack([np.interp(t, s, e['points'][:, n]) for n in (0, 1)], 1); parts.append(dict(points=p, water=np.linspace(v[a], v[b], 9), half=e['half']))
	def fn(d, q):
		for l, r in L:
			r *= q; P = [(x * q, z * q) for x, z in l]; d.line(P, fill=255, width=max(1, round(2 * r)), joint='curve'); [d.ellipse((x - r, z - r, x + r, z + r), fill=255) for x, z in P]
	return W.drawn(f, fn), parts

def over(c, im): a = np.asarray(im, np.float32); k = a[..., 3:] / 255; return c * (1 - k) + a[..., :3] * k

def lines(y, land, o, u, bpp):                   # height lines -> cover of the thin and of the index lines
	gy, gx = np.gradient(y); g = np.maximum(np.hypot(gy, gx), 1e-4); R = []
	top = summits(y, land, o, bpp) if o.get('crowd') else None      # 0..1, where the lines are drawn dark
	for s, wd, a in ((o['contour'], o['contour_width'], o['contour_strength']), (o['index'], o['index_width'], o['index_strength'])):
		if top is not None: wd = wd / u      # these widths are pixels, whatever the size of the picture
		q = y / s; d = abs(q - np.round(q)) * s / g; fade = np.clip(2.2 - 4 * g / s, 0, 1) if s == o['contour'] else 1      # too steep: only the index lines stay
		c = np.clip(wd * u / 2 + .5 - d, 0, 1)
		if top is not None:
			if s == o['index']: c, a = np.clip(o['peak_width'] / 2 + .5 - abs(y / o['contour'] - np.round(y / o['contour'])) * o['contour'] / g, 0, 1) * top, 1      # no bold lines but these
			else: gap = s / g / (wd * u); t = np.clip((gap - 1.6) / 1.2, 0, 1); c = c * t + np.minimum(1 / gap, 1) * (1 - t)      # closer than the pixels: their share of ink
			fade = 1
		R.append(c * a * fade * land * (g > .004))
	return R

def summits(y, land, o, bpp):                    # the last blocks below every local peak that stands clear of its surroundings
	k = max(1, round(20 / bpp)); h, w = y.shape[0] // k, y.shape[1] // k; cells = lambda a: a[:h * k, :w * k].reshape(h, k, w, k); hi, lo = cells(np.where(land > .5, y, 0)).max((1, 3)), cells(np.where(land > .5, np.maximum(y, 63), 999)).min((1, 3)); n = round(o['peak_radius'] / (k * bpp))
	def reach(a, f):
		for ax in (0, 1): p = np.pad(a, [(n, n) if v == ax else (0, 0) for v in (0, 1)], 'edge'); a = f(np.lib.stride_tricks.sliding_window_view(p, 2 * n + 1, axis=ax), axis=-1)
		return a
	most = reach(hi, np.max); ok = most - reach(lo, np.min) >= o['peak_rise']; f = lambda a: np.asarray(Image.fromarray(a.astype(np.float32)).resize((y.shape[1], y.shape[0]), Image.BILINEAR))
	return np.clip((y - (f(most) - o['peak_blocks'])) / 2 + .5, 0, 1) * (f(ok) > .5)

def labels(im, y, land, o, u):                   # height numbers on the index lines, turned along them
	h, w = y.shape; gy, gx = np.gradient(y); g = np.hypot(gy, gx); s = o.get('label_every', o['index']); q = y / s; near = (abs(q - np.round(q)) * s < g * .6) & (land > .9) & (g > .03) & (g < (9 if o.get('crowd') else .9)); P = np.argwhere(near); np.random.default_rng(3).shuffle(P); T = W.font(round(o['label_size'] * u)); used = []; m = round(30 * u)
	for i, j in P:
		if min(i, j, h - i, w - j) < m or any(math.hypot(i - a, j - b) < o['label_gap'] * u for a, b in used): continue
		used.append((i, j)); t = str(int(round(q[i, j]) * s)); tw = T.getlength(t); k = Image.new('RGBA', (int(tw + 8 * u), round(o['label_size'] * 1.5 * u))); ImageDraw.Draw(k).text((4 * u, 1 * u), t, font=T, fill=W.rgb(o['contour_color']) + (255,), stroke_width=round(2.4 * u), stroke_fill=(250, 246, 232, 255))
		a = math.degrees(math.atan2(gx[i, j], gy[i, j])); a = (a + 90) % 180 - 90; k = k.rotate(a, expand=True, resample=Image.BICUBIC); im.paste(k, (int(j - k.width / 2), int(i - k.height / 2)), k)
	return im

def panel(w, water, o, box, step, mark, made=None):
	fine = w.fine
	if water == 'trial': w.fine, wet_, R_, under_, ponds, falls, _, climbs = made; high_, flow, pools, brooks = _['raised'], [e for e in _['flow'] if e['check']], _['pools'], _['brooks']; w.__dict__.pop('land_', None)
	f, u = w.f, w.unit; y = w.height().astype(np.float32); N = noise(w, box, step) if water == 'noise' else None; sea_land = w.land()
	if N: y = np.where(sea_land > .5, N['ground'], y)
	for _ in range(int(o['smooth'])): y = W.blur(y)
	land = np.asarray(sea_land, np.float32); wet = np.zeros_like(land)
	if N: low = np.clip((62.5 - y) * 1.5 + .5, 0, 1) * (land > .5); wet = low * (abs(N['ridge']) < .15); low = low - wet
	if o['tint'] == 'height': B = o['bands']; X = [v for v, _ in B]; C = np.array([W.rgb(c) for _, c in B], np.float32); c = np.stack([np.interp(y, X, C[:, k]) for k in range(3)], -1)
	elif o['tint'] == 'steep':                       # blocks up per block across
		gy, gx = np.gradient(y, f.bpp); q = W.blur(np.hypot(gy, gx), 2); X = [v for v, _ in o['steep']]; C = np.array([W.rgb(k) for _, k in o['steep']], np.float32); c = np.stack([np.interp(q, X, C[:, k]) for k in range(3)], -1)
	elif o['tint'] == 'cover':
		names = list(o['cover']); K = np.array([names.index(W.kind_of(b)) if W.kind_of(b) in names else names.index('other') for b in w.short])[w.biome]; K = W.grow(K, ~w.sea, 12); c = np.zeros((f.h, f.w, 3), np.float32); t = np.zeros((f.h, f.w, 1), np.float32)
		for k in np.unique(K): m = np.clip((f.fit(W.blur(K == k, 2)) - .5) * 6 + .5, .001, 1)[..., None]; c += m * np.array(W.rgb(o['cover'][names[k]]), np.float32); t += m
		c /= t
	else: c = np.full((f.h, f.w, 3), (250, 247, 238), np.float32)
	c = 250 + (c - 250) * o['tint_strength']; gy, gx = np.gradient(y, f.bpp); sx, sz = {'northwest': (1, 1), 'north': (0, 1.4), 'west': (1.4, 0)}[o['light_from']]; sh = 1 - np.clip((gx * sx + gy * sz) * .5, -.35, .55) * o['shade']; c = np.clip(c * sh[..., None], 0, 255)
	steep = np.clip((np.hypot(gy, gx) - o['cliff']) * 4, 0, 1); zz, xx = np.mgrid[:f.h, :f.w]; hatch = np.clip(1.1 * u - np.minimum((xx + zz) % (6 * u), 6 * u - (xx + zz) % (6 * u)) + .5, 0, 1); parts = [(steep * hatch * o['cliff_strength'] * land, W.rgb(o['cliff_color']))]
	parts += [(a, W.rgb(o['contour_color'])) for a in lines(y, land, o, u, f.bpp)]; c = over(c, W.ink(parts, f))
	if o['labels']: c = np.asarray(labels(Image.fromarray(c.astype(np.uint8)), y, land, o, u), np.float32)
	if o.get('sea'): sea = np.full((f.h, f.w, 3), W.rgb(o['sea']), np.float32)
	else: sea = np.stack([np.interp(w.height(), (10, 40, 62), v) for v in ((96, 126, 158), (150, 180, 206), (180, 206, 224))], -1).astype(np.float32).reshape(f.h, f.w, 3)
	c = c * land[..., None] + sea * (1 - land[..., None]); c = over(c, W.coast(w))
	if N:
		near = land; R = W.blur(N['ridge'], 2); L = trace(R); deep = lambda l: (lambda i, j: (abs(N['erosion'][i, j]) < .249) & (y[i, j] > 70) & (land[i, j] > .5))(l[:, 0].astype(int), l[:, 1].astype(int)); up, down = [], []
		for l in L:
			d = deep(l); e = np.flatnonzero(np.diff(np.r_[0, d.astype(int), 0])); ends = sorted({0, len(l), *e.tolist()})
			for a, b in zip(ends[:-1], ends[1:]):
				if b - a > 2: (down if d[a] else up).append(l[a:min(b + 1, len(l))])
		on = [(lambda i, j: land[i, j] > .5)(l[:, 0].astype(int).clip(0, f.h - 1), l[:, 1].astype(int).clip(0, f.w - 1)) for l in up]; up = [l[m] if m.mean() > .2 else l[:0] for l, m in zip(up, on)]; up = [l for l in up if len(l) > 3 and np.hypot(*np.diff(l, axis=0).T).max() < 6]
		dry = [l[(lambda i, j: near[i, j] > .97)(l[:, 0].astype(int).clip(0, f.h - 1), l[:, 1].astype(int).clip(0, f.w - 1))] for l in trace(W.blur(N['vanilla'], 2))]; dry = [k for l in dry if len(l) > 3 for k in np.split(l, np.flatnonzero(np.hypot(*np.diff(l, axis=0).T) > 6) + 1) if len(k) > 3]
		c = over(c, W.ink([(low, W.LAKE), (stroke(f, up, 4.5 * u) * .6, W.CASE), (stroke(f, up, 3 * u), W.RIVER), (np.clip(W.line_of(wet, .5, 2 * u), 0, 1) * (wet > .02) * .6, W.CASE), (wet, W.RIVER), (stroke(f, down, 5 * u, (22 * u, 13 * u)) * .6, W.CASE), (stroke(f, down, 3.4 * u, (22 * u, 13 * u)), W.RIVER), (stroke(f, dry, 1.7 * u, (7 * u, 6 * u)), VANILLA)], f))
	elif water == 'routes':
		for n in ('lakes', 'rivers', 'ponds'): c = over(c, W.layer(w, n, dict(step=step, rebuild=[], style='simple'))[0])
	elif water != 'trial': c = over(c, W.layer(w, 'lakes', dict(step=step, rebuild=[], style='simple'))[0])
	if water == 'trial':                             # c = ground, sea and coast so far
		def dots(more):
			def fn(d, q):
				for _, e in ponds: (x, z), = f.at([(e[:, 0].mean() * W.CELL + 10 - W.HZ, e[:, 1].mean() * W.CELL + 10 - W.HX)], q); r = (max(math.sqrt(len(e) / math.pi) * W.CELL / f.bpp, 4 * u) + more) * q; d.ellipse((x - r, z - r, x + r, z + r), fill=255)
			return W.drawn(f, fn)
		def drops(more):                             # a wedge at every waterfall
			def fn(d, q):
				for p, n, _ in falls: (x, z), = f.at([p[len(p) // 2]], q); r = (min(5 + n / 5, 10) * u + more) * q; d.polygon((x - r, z - r * .8, x + r, z - r * .8, x, z + r), fill=255)
			return W.drawn(f, fn)
		tunnels = []; px = lambda p: np.array([(z, x) for x, z in f.at(p)])
		for p, down, _, _ in R_: e = np.flatnonzero(np.diff(np.r_[0, down.astype(int), 0])); tunnels += [px(p[max(a - 1, 0):b + 1]) for a, b in zip(e[::2], e[1::2])]
		soft = {k: np.clip((f.fit(W.blur(v), step, w.fine[2], w.fine[3]) - .5) * (4 if k in ('blue', 'dark') else 3) + .5, 0, 1) for k, v in wet_.items()}; lake = np.maximum(np.maximum(soft['blue'], soft['dark']), np.maximum(soft['pool'], soft['spring'])); soft['river'] *= (1 - lake) * land; soft['pink'] *= (1 - lake) * land * (1 - soft['river']); soft['teal'] *= (1 - lake) * land * (1 - soft['river']); parts = []
		for k, col in (('river', W.RIVER), ('pink', OPEN), ('teal', ABOVE), ('blue', W.LAKE), ('dark', HIGH_LAKE), ('pool', POOL), ('spring', SPRING)): m = soft[k]; parts += [(W.line_of(m, .5, 2.2 * u) * (m > .02) * .6 * land, W.CASE), (m, col)]
		parts += [(a * lake * .55, (16, 40, 96)) for a in lines(y, land, {**o, 'crowd': False, 'contour_width': .9, 'index_strength': 0}, u, f.bpp)[:1]]      # the bed of the lakes
		c = over(c, W.ink(parts, f)); dry = (1 - lake) * (1 - soft['river']) * (1 - soft['pink']) * land; body, edge_, marks = falling(f, u, brooks, 3.2 if f.bpp < 3 else 2.8); still_, parts_ = stairs(f, u, flow); body_, edge2, marks2 = falling(f, u, parts_, 4.5); still_ = still_ * (1 - body_); c = over(c, W.ink([(body * .9 * dry, (252, 252, 250)), (edge_ * dry, STREAM), (marks * dry, STREAM), (W.line_of(still_, .5, 1.6 * u) * (still_ > .02) * .6 * dry, W.CASE), (still_ * dry, LEVEL), (body_ * .95 * dry, (252, 252, 250)), (edge2 * dry, FLOW), (marks2 * dry, FLOW)], f))
		c = over(c, W.mountains(w)); parts = []; parts += [(dots(1.2 * u) * .7, W.CASE), (dots(0), W.POND)]
		for L, col, wd in ((tunnels, TUNNEL, 4), ([px(p) for p, _ in under_ if len(p) > 1], TUNNEL, 4)): parts += [(stroke(f, L, (wd + 2) * u) * .8, (255, 255, 255)), (stroke(f, L, wd * u), col)]
		c = over(c, W.ink(parts + [(stroke(f, [px(p) for p in climbs], 9 * u), (255, 255, 255)), (stroke(f, [px(p) for p in climbs], 6 * u), CLIMB), (stroke(f, [px(p) for p, _, _ in falls], 6 * u), FALL), (drops(2 * u), (255, 255, 255)), (drops(0), FALL)], f)); w.fine = fine; w.__dict__.pop('land_', None)
	elif water != 'none': c = over(c, W.mountains(w))
	im = Image.fromarray(np.clip(c, 0, 255).astype(np.uint8)); d = ImageDraw.Draw(im, 'RGBA')
	if o['grid']:
		g = o['grid'] * (1 if f.w * f.bpp <= 2000 else 5)
		for v in range(math.ceil(f.x0 / g) * g, int(f.box[2]) + 1, g): x = (v - f.x0) / f.bpp; d.line((x, 0, x, f.h), fill=(40, 40, 60, int(255 * o['grid_strength'])), width=1)
		for v in range(math.ceil(f.z0 / g) * g, int(f.box[3]) + 1, g): z = (v - f.z0) / f.bpp; d.line((0, z, f.w, z), fill=(40, 40, 60, int(255 * o['grid_strength'])), width=1)
	t = np.where(land > .5, y, 0); whole = t.copy(); r = int(min(f.w, f.h) / 5); T = W.font(round(15 * u), True)
	for _ in range(int(o['peaks']) * 3):
		i, j = np.unravel_index(int(t.argmax()), t.shape); v = t[i, j]; t[max(i - r, 0):i + r, max(j - r, 0):j + r] = 0
		if v < 100: break
		if v < whole[max(i - r // 3, 0):i + r // 3, max(j - r // 3, 0):j + r // 3].max(): continue      # the flank of a higher one
		d.polygon((j - 5 * u, i + 4 * u, j + 5 * u, i + 4 * u, j, i - 5 * u), fill=W.INK); s = f'{v:.0f}'; tw = T.getlength(s); d.text((j + 8 * u if j + tw + 14 * u < f.w else j - 8 * u - tw, i - 9 * u), s, font=T, fill=W.INK, stroke_width=round(2.4 * u), stroke_fill=(255, 255, 255))
	if water == 'trial':
		for lv, wide, _, x, z, _ in pools if f.bpp < 3 else []:
			(a, b), = f.at([(z, x)])
			if 0 < a < f.w and 0 < b < f.h: t_ = W.font(round(12 * u), True); s = str(lv); tw = t_.getlength(s); r = wide / f.bpp * .5 + 7 * u; S_ = np.array([(p, q) for e in brooks + flow for p, q in f.at(e['points'])] or [(-999, -999)]); p, q = max([(a + r + tw / 2, b), (a - r - tw / 2, b), (a, b - r - 7 * u), (a, b + r + 7 * u)], key=lambda c: min(np.hypot(*(S_ - c).T).min(), 24 * u)); d.text((p - tw / 2, q - 7 * u), s, font=t_, fill=STREAM, stroke_width=round(1.8 * u), stroke_fill=(255, 255, 255))
		for e in flow if f.bpp < 3 else []:      # height of the level stretches
			k = np.flatnonzero(np.diff(np.r_[1, np.diff(e['water']) != 0, 1].astype(int)))
			for a, b in zip(k[::2], k[1::2]):
				if (b - a) * 10 / f.bpp < 90 * u: continue
				p = f.at(e['points'][[max((a + b) // 2 - 3, 0), (a + b) // 2, min((a + b) // 2 + 3, len(e['points']) - 1)]]); g = np.array(p[2]) - p[0]; g = g / max(np.hypot(*g), 1e-6); t_ = W.font(round(12 * u), True); s = str(int(e['water'][a])); tw = t_.getlength(s); x, z = p[1][0] - g[1] * 15 * u, p[1][1] + g[0] * 15 * u
				if 0 < x < f.w and 0 < z < f.h: d.text((x - tw / 2, z - 7 * u), s, font=t_, fill=FLOW, stroke_width=round(1.8 * u), stroke_fill=(255, 255, 255))
		for lv, wide, x, z in high_:
			(a, b), = f.at([(z, x)]); a, b = (a, b) if 0 < a < f.w and 0 < b < f.h else (-99, -99); s = str(lv); tw = T.getlength(s); a += 0 if wide / f.bpp > 2 * tw else wide / f.bpp * .6 + tw / 2 + 5 * u; d.text((a - tw / 2, b - 9 * u), s, font=T, fill=(255, 255, 255), stroke_width=round(1.6 * u), stroke_fill=HIGH_LAKE)
	if mark: (a, b), (e, g) = f.at([(mark[1] - mark[2] / 2, mark[0] - mark[2] / 2), (mark[1] + mark[2] / 2, mark[0] + mark[2] / 2)]); d.rectangle((a, b, e, g), outline=(255, 255, 255), width=round(6 * u)); d.rectangle((a + 1.5 * u, b + 1.5 * u, e - 1.5 * u, g - 1.5 * u), outline=(200, 30, 40), width=round(3 * u))
	return im

def unbent(no):                                  # the layers before structures_src/bend.py bends the finished map: rivers are placed first and bend with the land
	f = W.layers(no)
	if 'bent' not in np.load(f).files: return f
	p = W.CACHE / f'unbent_{no}.npz'
	if not p.exists(): p.write_bytes(subprocess.run(['git', 'show', f'{UNBENT}:{f.relative_to(W.ROOT)}'], check=True, cwd=W.ROOT, capture_output=True).stdout)
	return p

def lake_world(no, box, px, step, roll):           # the world with the lakes of this roll, made by continents_src/lake_basins.py and kept in tools/.world_map
	src = W.SEED / 'continents_src/lake_basins.py'; n = hashlib.md5(src.read_bytes() + unbent(no).read_bytes()).hexdigest()[:8]; a = W.CACHE / f'lakes_{no}_{roll}_{n}.npz'; b = [int(math.floor(v / 100) * 100) if k < 2 else int(math.ceil(v / 100) * 100) for k, v in enumerate(box)]; g = W.CACHE / f'lakeground_{no}_{roll}_{n}_{"_".join(map(str, b))}_{step}.npz'
	for f, arg in ((a, ['build', no, roll, unbent(no), a]), (g, ['ground', *b, step, a, g])):
		if not f.exists(): subprocess.run([sys.executable, str(src), *map(str, arg)], check=True, cwd=W.ROOT)
	old = W.layers; W.layers = lambda *_: a; w = W.World(no, W.Frame(box, px), None); W.layers = old; w.made = a; w.fine = (np.load(g)['height'].astype(np.float32), step, b[0], b[1]); return w

KIND = (0, 'lake', 'river', 'high lake', 'flowing river', 'pond', 'stream', 'source')
def trials(no, box, px, step, per, rolls, static=False, small=False):      # several rolls at the same time
	with Pool(min(3, len(rolls))) as p: return dict(zip(rolls, p.starmap(trial, [(no, box, px, step, per, r, static, small) for r in rolls])))

def trial(no, box, px, step, per, roll, static=False, small=False):      # one roll: its world, and the waters of continents_src/water_net.py with their beds cut into the ground
	sys.path.insert(0, str(W.SEED / 'continents_src')); w = lake_world(no, box, px, step, roll); import water_net; water_net.DENSE = DENSE; r = water_net.trial(w, box, per, roll, static, small); print(f'seed {no} roll {roll}:', {k: v for k, v in r[-2].items() if k not in ('flow', 'brooks')}, *[f'  lake y {e["level"]}, {e["wide"]:.0f} wide: ' + (f'check {e["check"]}, {e["length"]} long to a {e["end"]}, {e["dug"]} blocks dug, deepest cut {e["cut"]}, level share {e["flat"]}, longest {e["longest"]}, drops {e["drops"]}' if e['check'] else 'no river') for e in r[-2]['flow']], *[f'  stream {e["sort"]} {KIND[e["start"]]} {e["out_of"]} -> {KIND[e["end"]]} {e["into"]}: {e["length"]} long, fall {e["fall"]}, {e["dug"]} dug, cut {e["cut"]}, steepest {e["steep"]}, ratio {e["ratio"]}' for e in r[-2]['brooks']], sep='\n', flush=True); return w, r

def other(no, x, z, q, roll):                    # one panel of one seed
	h = q.size / 2; box = (x - h, z - h, x + h, z + h); w, made = trial(no, box, q.size / q.px, q.step, q.per, roll, q.static, q.ponds) if q.water == ['trial'] else (W.World(no, W.Frame(box, q.size / q.px), q.step), None); return f'Seed {no}', panel(w, q.water[0], look(q.look[0], q.set), box, q.step, None, made), box

def few(im):                                     # 256 colors for a small file; the 24 most common ones stay exactly as they are
	c = np.asarray(im).reshape(-1, 3).astype(np.uint32); n = np.bincount(c[:, 0] << 16 | c[:, 1] << 8 | c[:, 2], minlength=1 << 24); top = np.argsort(n)[::-1][:24]; keep = [int(v) >> s & 255 for v in top for s in (16, 8, 0)]
	p = Image.new('P', (1, 1)); p.putpalette(keep + im.quantize(232, method=1, dither=0).getpalette()[:696]); return im.quantize(palette=p, dither=0)

def legend(water, o, static=False, bpp=1, small=False):
	L = [(f'Height every {o["contour"]} blocks, ' + ('local peaks dark' if o.get('crowd') else f'dark every {o["index"]}'), W.rgb(o['contour_color']), 1), ('Sea level lake' if 'trial' in water else 'Lake', W.LAKE, 0)]
	if o['cliff_strength']: L.append(('Cliff', W.rgb(o['cliff_color']), 2))
	if o['tint'] == 'steep': L += [(t, W.rgb(o['steep'][k][1]), 0) for t, k in (('Flat', 0), ('1 up in 5', 2), ('2 in 5', 3), ('7 in 10', 4), ('Steeper than 1 in 1', 5))]
	if 'trial' in water: L += [('Sea level river in its valley', W.RIVER, 0), ('River under ground', TUNNEL, 3), ('Underground river without a roof', OPEN, 0), ('Lake above sea level, height of its water', HIGH_LAKE, 0), ('Elevated river, level' + (', height of its water' if bpp < 3 else ''), LEVEL, 0), ('Its drops, steep flowing water', FLOW, 5), ('Tunnel down into an underground river', CLIMB, 0)] + ([('Pond' + (', height of its water' if bpp < 3 else ''), POOL, 0), ('Source pond', SPRING, 0), (f'Stream flowing down, a mark every {drop(bpp)} blocks of fall'.replace('every 1 blocks', 'every block'), STREAM, 6)] if small else []) + [('Rivers above sea level, still and flowing', ABOVE, 0), ('Waterfall', FALL, 0), ('High pond', W.POND, 0)][:0 if static else None]
	elif set(water) - {'none'}: L.append(('River, dashed underground', W.RIVER, 3))
	if 'routes' in water: L.append(('Pond at the end of a river', W.POND, 0))
	if 'noise' in water: L += [("Line of plain Minecraft's noise", VANILLA, 4)]
	if o['tint'] == 'cover': L += [({'land behind': 'beach', 'cold': 'cold land'}.get(k, k).capitalize(), W.rgb(c), 0) for k, c in o['cover'].items()]
	return L + ([('Mountain range', W.MOUNTAIN, 3)] if set(water) - {'none'} else [])

TITLES = {'none': 'Ground', 'noise': 'Rivers by noise (the vanilla rule, as the pack generates today)', 'routes': 'Current design: routes, lakes, ponds', 'trial': 'Trial of Creative Streams'}
def main():
	a = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter); A = a.add_argument
	A('seed', type=int); A('--at', nargs=2, type=int, required=True, metavar=('X', 'Z')); A('--size', type=int, default=4000); A('--step', type=int, default=5, help='blocks; the noises change every 4'); A('--water', nargs='+', choices=tuple(TITLES), default=['none']); A('--look', nargs='+', default=['lines']); A('--set', nargs='+', default=[]); A('--px', type=int, default=1400, help='pixels per panel'); A('--mark', nargs=3, type=int, metavar=('X', 'Z', 'SIZE')); A('--title'); A('--out'); A('--rolls', nargs='+', type=int, default=[1], help='trial: one panel per roll'); A('--static', action='store_true', help='trial: only water at sea level'); A('--ponds', action='store_true', help='trial: ponds and streams too'); A('--also', nargs=3, type=int, action='append', default=[], metavar=('SEED', 'X', 'Z'), help='one more panel of another seed, same size'); A('--cols', type=int, default=3, help='panels per row, with --also'); A('--per', type=float, default=16, help='trial: square kilometers of land per river')
	A('--dense', type=float, default=1., help='trial: times as many lakes and rivers as usual'); q = a.parse_args(); global DENSE; DENSE = q.dense; W.CACHE.mkdir(exist_ok=True); h = q.size / 2; box = (q.at[0] - h, q.at[1] - h, q.at[0] + h, q.at[1] + h); f = W.Frame(box, q.size / q.px); w = None if q.also or q.water == ['trial'] else W.World(q.seed, f, q.step); P = []; B = []
	if q.also:                                       # several seeds, one roll each
		with Pool(3) as p: R = p.starmap(other, [(n, x, z, q, q.rolls[0]) for n, x, z in [(q.seed, *q.at)] + q.also], 1)
		P = [e[:2] for e in R]; B = [e[2] for e in R]; q.look = q.look[:1]
	for k in q.look if not q.also else []:
		o = look(k, q.set)
		if q.water == ['trial']: M = trials(q.seed, box, q.size / q.px, q.step, q.per, q.rolls, q.static, q.ponds); P += [(f'Roll {n}', panel(M[n][0], 'trial', o, box, q.step, q.mark, M[n][1])) for n in q.rolls]; continue
		for v in q.water: P.append((TITLES[v] if len(q.look) == 1 else f'Look: {k}', panel(w, v, o, box, q.step, q.mark)))
	u = q.px / 1150; g = round(64 * u); gap = round(34 * u); T = lambda s, b=False: W.font(round(s * u), b); cols = q.cols if q.also else len(P); gap = round(84 * u) if q.also else gap; down = f.h + round(96 * u); B = B or [box] * len(P); wd = 2 * g + min(len(P), cols) * f.w + (min(len(P), cols) - 1) * gap; X = g; rows = [[]]
	for t, c, k in legend(q.water, look(next((k for k in q.look if look(k, ())['tint'] == 'cover'), q.look[0]), q.set), q.static, q.size / q.px, q.ponds):
		n = T(17).getlength(t) + 62 * u
		if X + n > wd - g and rows[-1]: rows.append([]); X = g
		rows[-1].append((X, t, c, k)); X += n
	note = ([f'{q.size:,} x {q.size:,} blocks each. North at the top. Sea level 63.'] if q.also else [f'x {box[0]:,.0f} to {box[2]:,.0f}, z {box[1]:,.0f} to {box[3]:,.0f}. North at the top. Sea level 63.']) + [f'Rough ground, one point per {q.step} blocks: trees, overhangs and the last blocks of sharp peaks are missing.']; note = [' '.join(note)] if len(P) > 1 else note; y0 = round((92 + 20 * (len(note) - 1)) * u); top = round(y0 + len(rows) * 30 * u + 44 * u); out = Image.new('RGB', (wd, top + (len(P) - 1) // cols * down + f.h + round(46 * u)), (252, 252, 250)); d = ImageDraw.Draw(out); d.text((g, 14 * u), q.title or f'Topographic map, seed {q.seed}', font=T(32, True), fill=W.INK); [d.text((g, (58 + 20 * k) * u), t, font=T(15), fill=W.INK2) for k, t in enumerate(note)]
	for r, row in enumerate(rows):
		for x, t, c, k in row:
			y = y0 + r * 30 * u
			if k == 0: d.rounded_rectangle((x, y, x + 30 * u, y + 20 * u), 4 * u, fill=c, outline=(130, 130, 134))
			elif k == 2: d.rectangle((x, y, x + 30 * u, y + 20 * u), outline=(130, 130, 134)); [d.line((x + v * u, y + 20 * u, x + (v + 10) * u, y), fill=c, width=round(1.4 * u)) for v in range(0, 21, 5)]
			elif k == 5:
				d.rectangle((x, y + 4 * u, x + 30 * u, y + 16 * u), fill=(252, 252, 250), outline=c, width=round(1.5 * u)); [d.line((x + v * u, y + 5 * u, x + (v + 5) * u, y + 10 * u, x + v * u, y + 15 * u), fill=c, width=round(1.5 * u)) for v in (3, 13, 18, 22)]
			elif k == 6: d.rectangle((x, y + 6 * u, x + 30 * u, y + 14 * u), fill=(252, 252, 250), outline=c, width=round(1.3 * u)); [d.line((x + v * u, y + 7 * u, x + (v + 3.5) * u, y + 10 * u, x + v * u, y + 13 * u), fill=c, width=round(1.3 * u)) for v in (3, 13, 18, 22)]
			elif k == 4: [d.line((x + v * u, y + 10 * u, x + (v + 6) * u, y + 10 * u), fill=c, width=round(2.2 * u)) for v in range(0, 30, 10)]
			else: d.line((x, y + 10 * u, x + 30 * u, y + 10 * u), fill=W.CASE if k == 3 else c, width=round((7 if k == 3 else 2) * u)); d.line((x + u, y + 10 * u, x + 29 * u, y + 10 * u), fill=c, width=round((4 if k == 3 else 2) * u))
			d.text((x + 38 * u, y - u), t, font=T(17), fill=W.INK)
	e = next(s for s in (100, 200, 500, 1000, 2000) if q.size / s <= 10)
	for i, (t, im) in enumerate(P):
		x = g + i % cols * (f.w + gap); top += down * (i > 0 and i % cols == 0); box = B[i]; d.text((x, top - 34 * u), t, font=T(20, True), fill=W.INK); out.paste(im, (x, top)); d.rectangle((x - 2, top - 2, x + f.w + 1, top + f.h + 1), outline=W.INK, width=2)
		for v in range(math.ceil(box[0] / e) * e, int(box[2]) + 1, e): p = x + (v - box[0]) / f.bpp; s = f'{v:,}'; n = T(14).getlength(s); d.line((p, top + f.h, p, top + f.h + 6 * u), fill=W.INK2); d.text((min(max(p - n / 2, x), x + f.w - n), top + f.h + 9 * u), s, font=T(14), fill=W.INK2)
		if i == 0 or q.also:
			for v in range(math.ceil(box[1] / e) * e, int(box[3]) + 1, e): p = top + (v - box[1]) / f.bpp; s = f'{v:,}'; n = T(14).getlength(s); k = Image.new('RGB', (int(n) + 2, round(20 * u)), (252, 252, 250)); ImageDraw.Draw(k).text((0, 0), s, font=T(14), fill=W.INK2); k = k.rotate(90, expand=True); d.line((x - 6 * u, p, x, p), fill=W.INK2); out.paste(k, (round(x - 30 * u), round(min(max(p - k.height / 2, top), top + f.h - k.height))))
	p = Path(q.out) if q.out else W.CACHE / 'topo.png'; (few(out) if look(q.look[0], q.set).get('crowd') else out.point(lambda v: v & 252 if v < 252 else v)).save(p, compress_level=9); print(p, out.size, f'{p.stat().st_size / 1e6:.1f} MB')
if __name__ == '__main__': main()
